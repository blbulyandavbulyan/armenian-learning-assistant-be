package com.blbulyandavbulyan.larm.learning;

/**
 * Enrolment outcome; {@code created} is false when the enrolment already existed (re-enrolment).
 */
public record EnrolmentResult(LearningEnrolmentResource enrolment, boolean created) {
}
