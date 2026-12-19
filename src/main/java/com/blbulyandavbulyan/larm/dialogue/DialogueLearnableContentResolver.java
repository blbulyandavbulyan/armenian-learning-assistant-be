package com.blbulyandavbulyan.larm.dialogue;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import com.blbulyandavbulyan.larm.dao.repository.DialoguePhraseRepository;
import com.blbulyandavbulyan.larm.dao.repository.DialogueRepository;
import com.blbulyandavbulyan.larm.dao.repository.DialogueSpeakerRepository;
import com.blbulyandavbulyan.larm.learning.ExpectedAnswer;
import com.blbulyandavbulyan.larm.learning.LearnableContentResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Dialogues for exercises: the user plays one speaker, sub-items are the lines (dialogue phrases) of that speaker.
 */
@Component
@RequiredArgsConstructor
public class DialogueLearnableContentResolver implements LearnableContentResolver {

    private final DialogueRepository dialogueRepository;

    private final DialogueSpeakerRepository dialogueSpeakerRepository;

    private final DialoguePhraseRepository dialoguePhraseRepository;

    @Override
    public Set<ExerciseType> supportedExerciseTypes() {
        return EnumSet.of(ExerciseType.TYPING);
    }

    @Override
    public boolean exists(UUID learnableContentId) {
        return dialogueRepository.existsById(learnableContentId);
    }

    @Override
    public List<UUID> resolveSpeakerIds(UUID learnableContentId) {
        return dialogueSpeakerRepository.findIdsByDialogueId(learnableContentId);
    }

    @Override
    public List<UUID> resolveSubItemIds(LearningCard card) {
        return dialoguePhraseRepository.findIdsByDialogueIdAndSpeakerId(
                card.getLearningEnrolment().getLearnableContentId(), card.getSpeakerId());
    }

    @Override
    public Optional<ExpectedAnswer> resolveExpectedAnswer(UUID learnableContentId, UUID contentSubItemId) {
        return dialoguePhraseRepository.findPhraseText(learnableContentId, contentSubItemId)
                .map(view -> new ExpectedAnswer(view.getText()));
    }
}
