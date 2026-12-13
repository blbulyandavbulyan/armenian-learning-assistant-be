package com.blbulyandavbulyan.larm.learning;

import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.dialogue.DialogueLearnableContentResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Looks up the {@link LearnableContentResolver} bean for a content type.
 */
@Component
@RequiredArgsConstructor
public class LearnableContentResolverProvider {
    private final DialogueLearnableContentResolver dialogueLearnableContentResolver;

    public LearnableContentResolver forType(LearnableContentType learnableContentType) {
        return switch (learnableContentType) {
            case DIALOGUE -> dialogueLearnableContentResolver;
        };
    }
}
