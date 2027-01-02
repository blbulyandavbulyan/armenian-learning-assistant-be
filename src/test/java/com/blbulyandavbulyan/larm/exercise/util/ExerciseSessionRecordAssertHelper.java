package com.blbulyandavbulyan.larm.exercise.util;

import java.util.UUID;

import com.blbulyandavbulyan.larm.exercise.dao.TestExerciseSessionRepository;
import com.blbulyandavbulyan.larm.exercise.dao.projections.ExerciseSessionRecord;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.OptionalAssert;
import org.springframework.boot.test.context.TestComponent;

@TestComponent
@RequiredArgsConstructor
public class ExerciseSessionRecordAssertHelper {

    private final TestExerciseSessionRepository testExerciseSessionRepository;

    /**
     * The session together with its card and all its attempts.
     */
    public OptionalAssert<ExerciseSessionRecord> assertThatExerciseSessionWithId(UUID sessionId) {
        return Assertions.assertThat(testExerciseSessionRepository.findByIdEagerly(sessionId).map(ExerciseSessionRecord::new));
    }

    public void assertThatStoredSessionIsEqualTo(ExerciseSessionRecord expected) {
        assertThatExerciseSessionWithId(expected.id())
                .get()
                .usingRecursiveComparison()
                .ignoringCollectionOrder()
                .isEqualTo(expected);
    }
}
