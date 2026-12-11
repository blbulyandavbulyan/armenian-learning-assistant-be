package com.blbulyandavbulyan.larm.learning;

import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.LearningCard;
import com.blbulyandavbulyan.larm.dao.repository.LearningCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LearningCardService {
    private final LearningCardRepository learningCardRepository;

    public LearningCard findLearningCardForUpdate(UUID userId, UUID learningCardId) {
        return learningCardRepository.findByIdAndUserIdForUpdate(learningCardId, userId)
                .orElseThrow(() -> new LearningCardNotFoundException(learningCardId));
    }
}
