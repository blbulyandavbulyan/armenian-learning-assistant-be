package com.blbulyandavbulyan.larm.exercise;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import com.blbulyandavbulyan.larm.core.exception.ReferencedEntityNotFoundException;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseAttempt;
import com.blbulyandavbulyan.larm.dao.entities.ExerciseSession;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import com.blbulyandavbulyan.larm.dao.entities.LearningEnrolment;
import com.blbulyandavbulyan.larm.dao.repository.DialoguePhraseRepository;
import com.blbulyandavbulyan.larm.dao.repository.ExerciseAttemptRepository;
import com.blbulyandavbulyan.larm.dao.repository.ExerciseSessionRepository;
import com.blbulyandavbulyan.larm.exercise.evaluation.AnswerEvaluatorProvider;
import com.blbulyandavbulyan.larm.exercise.evaluation.Evaluation;
import com.blbulyandavbulyan.larm.exercise.srs.Sm2Algorithm;
import com.blbulyandavbulyan.larm.exercise.srs.Sm2Input;
import com.blbulyandavbulyan.larm.exercise.srs.Sm2Result;
import com.blbulyandavbulyan.larm.learning.ExpectedAnswer;
import com.blbulyandavbulyan.larm.learning.LearnableContentResolver;
import com.blbulyandavbulyan.larm.learning.LearnableContentResolverProvider;
import com.blbulyandavbulyan.larm.learning.LearningCardNotFoundException;
import com.blbulyandavbulyan.larm.learning.LearningCardService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Session lifecycle: start, attempts, recovery, completion (spec section 5).
 */
@Service
@RequiredArgsConstructor
public class ExerciseSessionService {

    static final int HINT_PENALTY = 1;

    private final LearningCardService learningCardService;

    private final ExerciseSessionRepository exerciseSessionRepository;

    private final ExerciseAttemptRepository exerciseAttemptRepository;
    private final DialoguePhraseRepository dialoguePhraseRepository;

    private final LearnableContentResolverProvider learnableContentResolverProvider;

    private final AnswerEvaluatorProvider answerEvaluatorProvider;

    private final Sm2Algorithm sm2Algorithm;

    private final ExerciseProperties exerciseProperties;

    private final Clock clock;

    /**
     * Starts a session for the card, or returns the open one; the card row lock serializes parallel starts.
     */
    @Transactional
    public SessionStartResult startSession(UUID userId, UUID learningCardId) {
        final LearningCard card = findReferencedCardForUpdate(userId, learningCardId);
        if (card.getLearningEnrolment().isExcluded()) {
            throw new LearningEnrolmentExcludedException(card.getLearningEnrolment().getId());
        }
        Optional<ExerciseSession> openSession = exerciseSessionRepository.findByLearningCardIdAndCompletedAtIsNull(card.getId());
        ExerciseSession session = openSession.orElseGet(() -> exerciseSessionRepository.save(ExerciseSession.builder()
                .learningCard(card)
                .userId(userId)
                .startedAt(Instant.now(clock))
                .build()));
        return new SessionStartResult(toResource(session, card), openSession.isEmpty());
    }

    @Transactional(readOnly = true)
    public SessionStatusResource getSession(UUID userId, UUID sessionId) {
        ExerciseSession session = exerciseSessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ExerciseSessionNotFoundException(sessionId));
        SessionResource resource = toResource(session, session.getLearningCard());
        Map<UUID, List<AttemptResource>> attemptsBySubItem = session.getAttempts().stream()
                .collect(Collectors.groupingBy(ExerciseAttempt::getContentSubItemId, LinkedHashMap::new,
                        Collectors.mapping(AttemptResource::from, Collectors.toUnmodifiableList())));
        List<SubItemAttemptsResource> attempted = resource.subItemIds().stream()
                .filter(attemptsBySubItem::containsKey)
                .map(subItemId -> new SubItemAttemptsResource(subItemId, attemptsBySubItem.get(subItemId)))
                .toList();
        List<UUID> pending = resource.subItemIds().stream()
                .filter(subItemId -> !attemptsBySubItem.containsKey(subItemId))
                .toList();
        return new SessionStatusResource(resource, attempted, pending);
    }

    /**
     * Grades one answer. A sub-item takes answers until it is answered correctly or its attempts are used up; the session row
     * lock makes sure that parallel requests can't exceed the limit.
     */
    @Transactional
    public AttemptResultResource submitAttempt(UUID userId, UUID sessionId, AttemptCommand command) {
        ExerciseSession session = lockOpenSession(userId, sessionId);
        LearningCard card = session.getLearningCard();
        LearningEnrolment enrolment = card.getLearningEnrolment();
        LearnableContentResolver resolver = learnableContentResolverProvider.forType(enrolment.getLearnableContentType());
        if (!resolver.resolveSubItemIds(card).contains(command.contentSubItemId())) {
            throw new SubItemNotInSessionException(command.contentSubItemId(), sessionId);
        }
        ExpectedAnswer expected = resolver.resolveExpectedAnswer(enrolment.getLearnableContentId(), command.contentSubItemId())
                .orElseThrow(() -> new SubItemNotInSessionException(command.contentSubItemId(), sessionId));
        List<ExerciseAttempt> previousAttempts = switch (enrolment.getLearnableContentType()) {
            case DIALOGUE -> exerciseAttemptRepository.findBySessionIdAndDialoguePhraseId(sessionId, command.contentSubItemId());
        };
        checkCanBeAnswered(sessionId, command.contentSubItemId(), previousAttempts);

        Evaluation evaluation = answerEvaluatorProvider.forType(card.getExerciseType()).evaluate(expected, command.answer());
        int quality = command.usedHint() ? Math.max(0, evaluation.rawQuality() - HINT_PENALTY) : evaluation.rawQuality();
        final var newAttemptBuilder = ExerciseAttempt.builder()
                .session(session)
                .answerType(command.answer().type())
                .answerText(answerText(command.answer()))
                .usedHint(command.usedHint())
                .rawQuality(evaluation.rawQuality())
                .quality(quality)
                .correct(evaluation.correct())
                .evaluatedAt(Instant.now(clock));
        ExerciseAttempt attempt = exerciseAttemptRepository.save(switch (enrolment.getLearnableContentType()) {
            case DIALOGUE -> newAttemptBuilder.dialoguePhrase(dialoguePhraseRepository.getReferenceById(command.contentSubItemId())).build();
        });
        return AttemptResultResource.builder()
                .attemptId(attempt.getId())
                .contentSubItemId(command.contentSubItemId())
                .usedHint(command.usedHint())
                .quality(quality)
                .correct(evaluation.correct())
                .attemptNumber(previousAttempts.size() + 1)
                .maxAttempts(exerciseProperties.maxAttemptsPerSubItem())
                .build();
    }

    private void checkCanBeAnswered(UUID sessionId, UUID subItemId, List<ExerciseAttempt> previousAttempts) {
        if (previousAttempts.stream().anyMatch(ExerciseAttempt::getCorrect)) {
            throw new SubItemAlreadyAnsweredException(subItemId, sessionId);
        }
        int maxAttempts = exerciseProperties.maxAttemptsPerSubItem();
        if (previousAttempts.size() >= maxAttempts) {
            throw new AttemptLimitReachedException(subItemId, sessionId, maxAttempts);
        }
    }

    /**
     * Seals the session and applies SM-2 to its card.
     */
    @Transactional
    public CompletionResource completeSession(UUID userId, UUID sessionId) {
        ExerciseSession session = lockOpenSession(userId, sessionId);
        LearningCard card = session.getLearningCard();
        List<UUID> subItemIds = resolveSubItemIds(card);
        if (subItemIds.isEmpty()) {
            throw new NothingToAnswerException(sessionId);
        }
        Map<UUID, List<Integer>> qualitiesBySubItem = session.getAttempts().stream()
                .collect(Collectors.groupingBy(ExerciseAttempt::getContentSubItemId,
                        Collectors.mapping(ExerciseAttempt::getQuality, Collectors.toUnmodifiableList())));
        List<UUID> pending = subItemIds.stream().filter(subItemId -> !qualitiesBySubItem.containsKey(subItemId)).toList();
        if (!pending.isEmpty()) {
            throw new PendingSubItemsException(sessionId, pending);
        }

        Sm2Result result = sm2Algorithm.apply(Sm2Input.builder()
                .repetitionCount(card.getRepetitionCount())
                .intervalDays(card.getIntervalDays())
                .easeFactor(card.getEaseFactor())
                .qualitiesPerSubItem(subItemIds.stream().map(qualitiesBySubItem::get).toList())
                .build());
        Instant now = Instant.now(clock);
        Instant nextReviewAt = now.plus(result.intervalDays(), ChronoUnit.DAYS);
        CompletionResource completion = CompletionResource.builder()
                .sessionId(session.getId())
                .completedAt(now)
                .aggregateScore(result.aggregateScore())
                .previousIntervalDays(card.getIntervalDays())
                .nextIntervalDays(result.intervalDays())
                .nextReviewAt(nextReviewAt)
                .easeFactor(result.easeFactor())
                .build();
        applyResult(session, card, result, now);
        return completion;
    }

    private static void applyResult(ExerciseSession session, LearningCard card, Sm2Result result, Instant now) {
        card.setRepetitionCount(result.repetitionCount());
        card.setIntervalDays(result.intervalDays());
        card.setEaseFactor(result.easeFactor());
        card.setNextReviewAt(now.plus(result.intervalDays(), ChronoUnit.DAYS));
        card.setUpdatedAt(now);
        session.setCompletedAt(now);
        session.setAggregateScore(result.aggregateScore());
    }

    private ExerciseSession lockOpenSession(UUID userId, UUID sessionId) {
        ExerciseSession session = exerciseSessionRepository.findByIdAndUserIdForUpdate(sessionId, userId)
                .orElseThrow(() -> new ExerciseSessionNotFoundException(sessionId));
        if (session.isCompleted()) {
            throw new ExerciseSessionCompletedException(sessionId);
        }
        return session;
    }

    private List<UUID> resolveSubItemIds(LearningCard card) {
        return learnableContentResolverProvider.forType(card.getLearningEnrolment().getLearnableContentType())
                .resolveSubItemIds(card);
    }

    private SessionResource toResource(ExerciseSession session, LearningCard card) {
        LearningEnrolment enrolment = card.getLearningEnrolment();
        return SessionResource.builder()
                .sessionId(session.getId())
                .learningCardId(card.getId())
                .learningEnrolmentId(enrolment.getId())
                .learnableContentId(enrolment.getLearnableContentId())
                .learnableContentType(enrolment.getLearnableContentType())
                .exerciseType(card.getExerciseType())
                .speakerId(card.getSpeakerId())
                .subItemIds(resolveSubItemIds(card))
                .maxAttempts(exerciseProperties.maxAttemptsPerSubItem())
                .startedAt(session.getStartedAt())
                .completedAt(session.getCompletedAt())
                .build();
    }

    private static @Nullable String answerText(Answer answer) {
        return switch (answer) {
            case TextAnswer(var text) -> text;
        };
    }

    /**
     * The card is referenced by the request, not the resource it targets, so a missing card is invalid input.
     */
    private LearningCard findReferencedCardForUpdate(UUID userId, UUID learningCardId) {
        try {
            return learningCardService.findLearningCardForUpdate(userId, learningCardId);
        } catch (LearningCardNotFoundException e) {
            throw new ReferencedEntityNotFoundException(e);
        }
    }
}
