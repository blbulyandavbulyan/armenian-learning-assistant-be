package com.blbulyandavbulyan.larm.learning;

import com.blbulyandavbulyan.larm.dao.entities.ContentItemType;
import com.blbulyandavbulyan.larm.dialogue.DialogueContentItemResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Looks up the {@link ContentItemResolver} bean for a content type.
 */
@Component
@RequiredArgsConstructor
public class ContentItemResolverProvider {
    private final DialogueContentItemResolver dialogueContentItemResolver;

    public ContentItemResolver forType(ContentItemType contentItemType) {
        return switch (contentItemType) {
            case DIALOGUE -> dialogueContentItemResolver;
        };
    }
}
