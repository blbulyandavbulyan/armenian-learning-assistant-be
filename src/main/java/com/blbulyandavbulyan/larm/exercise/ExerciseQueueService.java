package com.blbulyandavbulyan.larm.exercise;

import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.ExerciseType;
import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.dao.repository.LearningCardRepository;
import com.blbulyandavbulyan.larm.learning.StudyCalendar;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExerciseQueueService {

    private final LearningCardRepository learningCardRepository;

    private final StudyCalendar studyCalendar;

    @Transactional(readOnly = true)
    public Page<DueCardResource> getDueCards(UUID userId, @Nullable ExerciseType exerciseType,
                                             @Nullable LearnableContentType learnableContentType, Pageable pageable) {
        return learningCardRepository.findDueCards(userId, studyCalendar.today(), exerciseType, learnableContentType, pageable)
                .map(DueCardResource::from);
    }
}
