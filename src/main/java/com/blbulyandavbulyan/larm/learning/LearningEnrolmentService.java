package com.blbulyandavbulyan.larm.learning;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.blbulyandavbulyan.larm.core.exception.ReferencedEntityNotFoundException;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import com.blbulyandavbulyan.larm.dao.entities.LearningEnrolment;
import com.blbulyandavbulyan.larm.dao.repository.DialogueSpeakerRepository;
import com.blbulyandavbulyan.larm.dao.repository.LearningCardRepository;
import com.blbulyandavbulyan.larm.dao.repository.LearningEnrolmentRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LearningEnrolmentService {

    private static final double INITIAL_EASE_FACTOR = 2.5;

    private final LearningEnrolmentRepository learningEnrolmentRepository;

    private final LearningEnrolmentStore learningEnrolmentStore;

    private final LearningCardRepository learningCardRepository;

    private final DialogueSpeakerRepository dialogueSpeakerRepository;

    private final LearnableContentResolverProvider learnableContentResolverProvider;

    private final Clock clock;

    /**
     * Enrols the learnable content, or re-enrols it, and makes sure every card of the chosen exercise types exists.
     *
     * <p>The chosen exercise types are the complete list of what the user wants to practise. Switching off the types which
     * are left out is not implemented, because there is only one type so far. It has to be added together with the second one.
     */
    @Transactional
    public EnrolmentResult enrol(UUID userId, UUID learnableContentId, LearnableContentType learnableContentType,
                                 Set<ExerciseType> exerciseTypes) {
        LearnableContentResolver resolver = learnableContentResolverProvider.forType(learnableContentType);
        if (!resolver.exists(learnableContentId)) {
            throw new ReferencedEntityNotFoundException(new LearnableContentNotFoundException(learnableContentId, learnableContentType));
        }
        Set<ExerciseType> supportedExerciseTypes = resolver.supportedExerciseTypes();
        if (!supportedExerciseTypes.containsAll(exerciseTypes)) {
            throw new UnsupportedExerciseTypesException(exerciseTypes, learnableContentType, supportedExerciseTypes);
        }
        Instant now = Instant.now(clock);
        Optional<LearningEnrolment> existing = learningEnrolmentStore.find(userId, learnableContentId, learnableContentType);
        LearningEnrolment enrolment = existing.orElseGet(() ->
                learningEnrolmentStore.create(userId, learnableContentId, learnableContentType, now));
        enrolment.setExcludedAt(null);
        createMissingCards(enrolment, exerciseTypes, resolver, now);
        return new EnrolmentResult(toResource(enrolment), existing.isEmpty());
    }

    @Transactional
    public void exclude(UUID userId, UUID learningEnrolmentId) {
        LearningEnrolment enrolment = findOwned(userId, learningEnrolmentId);
        if (!enrolment.isExcluded()) {
            enrolment.setExcludedAt(Instant.now(clock));
        }
    }

    @Transactional(readOnly = true)
    public LearningEnrolmentResource findActiveByContent(UUID userId, UUID learnableContentId, LearnableContentType learnableContentType) {
        return learningEnrolmentStore.find(userId, learnableContentId, learnableContentType)
                .filter(enrolment -> !enrolment.isExcluded())
                .map(this::toResource)
                .orElseThrow(() -> new ActiveLearningEnrolmentNotFoundException(learnableContentId, learnableContentType));
    }

    @Transactional(readOnly = true)
    public List<LearningCardResource> getCards(UUID userId, UUID learningEnrolmentId) {
        LearningEnrolment enrolment = findOwned(userId, learningEnrolmentId);
        return learningCardRepository.findByLearningEnrolmentIdOrderByExerciseTypeAscIdAsc(enrolment.getId()).stream()
                .map(LearningCardResource::from)
                .toList();
    }

    private LearningEnrolment findOwned(UUID userId, UUID learningEnrolmentId) {
        return learningEnrolmentRepository.findByIdAndUserId(learningEnrolmentId, userId)
                .orElseThrow(() -> new LearningEnrolmentNotFoundException(learningEnrolmentId));
    }

    private LearningEnrolmentResource toResource(LearningEnrolment enrolment) {
        return LearningEnrolmentResource.from(enrolment, learningCardRepository.findExerciseTypesByLearningEnrolmentId(enrolment.getId()));
    }

    /**
     * Cards are missing for a new enrolment, or when the user adds an exercise type to an existing one.
     * Cards which already exist are left untouched, because they hold the user's progress.
     */
    private void createMissingCards(LearningEnrolment enrolment, Set<ExerciseType> exerciseTypes, LearnableContentResolver resolver,
                                    Instant now) {
        Set<CardKey> existingKeys = learningCardRepository.findByLearningEnrolmentIdOrderByExerciseTypeAscIdAsc(enrolment.getId()).stream()
                .map(card -> new CardKey(card.getExerciseType(), card.getVariantId()))
                .collect(Collectors.toSet());
        List<UUID> variantIds = resolver.resolveVariantIds(enrolment.getLearnableContentId());
        List<@Nullable UUID> variants = variantIds.isEmpty() ? Collections.singletonList(null) : variantIds;

        List<LearningCard> missingCards = new ArrayList<>();
        for (ExerciseType exerciseType : exerciseTypes) {
            for (UUID variantId : variants) {
                if (!existingKeys.contains(new CardKey(exerciseType, variantId))) {
                    missingCards.add(newCard(enrolment, exerciseType, variantId, now));
                }
            }
        }
        learningCardRepository.saveAll(missingCards);
    }

    private LearningCard newCard(LearningEnrolment enrolment, ExerciseType exerciseType, @Nullable UUID variantId, Instant now) {
        final var cardBuilder = LearningCard.builder()
                .learningEnrolment(enrolment)
                .exerciseType(exerciseType)
                .nextReviewAt(now)
                .intervalDays(0)
                .easeFactor(INITIAL_EASE_FACTOR)
                .repetitionCount(0)
                .createdAt(now)
                .updatedAt(now);
        return switch (enrolment.getLearnableContentType()) {
            case DIALOGUE -> cardBuilder.speaker(variantId == null ? null : dialogueSpeakerRepository.getReferenceById(variantId)).build();
        };
    }

    private record CardKey(ExerciseType exerciseType, @Nullable UUID variantId) {
    }
}
