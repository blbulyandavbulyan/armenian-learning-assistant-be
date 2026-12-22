package com.blbulyandavbulyan.larm.api.learning;

import java.util.UUID;

import com.blbulyandavbulyan.larm.dao.entities.LearnableContentType;
import com.blbulyandavbulyan.larm.learning.EnrolmentResult;
import com.blbulyandavbulyan.larm.learning.LearningEnrolmentResource;
import com.blbulyandavbulyan.larm.learning.LearningEnrolmentService;
import com.blbulyandavbulyan.larm.security.DatabaseUserJwtAuthenticationToken;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Validated
class LearningEnrolmentsController implements LearningEnrolmentsApi {

    private final LearningEnrolmentService learningEnrolmentService;

    private final LearningResponseMapper mapper;

    @Override
    public ResponseEntity<LearningEnrolmentResponse> enrol(DatabaseUserJwtAuthenticationToken auth, CreateLearningEnrolmentRequest request) {
        EnrolmentResult result = learningEnrolmentService.enrol(auth.getUserId(), request.learnableContentId(),
                request.learnableContentType(), request.exerciseTypes());
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(mapper.toLearningEnrolmentResponse(result.enrolment()));
    }

    @Override
    public ResponseEntity<Void> exclude(DatabaseUserJwtAuthenticationToken auth, UUID learningEnrolmentId) {
        learningEnrolmentService.exclude(auth.getUserId(), learningEnrolmentId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public LearningEnrolmentResponse findByContent(DatabaseUserJwtAuthenticationToken auth, UUID learnableContentId,
                                              LearnableContentType learnableContentType) {
        LearningEnrolmentResource enrolmentResource = learningEnrolmentService.findActiveByContent(
                auth.getUserId(), learnableContentId, learnableContentType);
        return mapper.toLearningEnrolmentResponse(enrolmentResource);
    }

    @Override
    public LearningCardsResponse getCards(DatabaseUserJwtAuthenticationToken auth, UUID learningEnrolmentId) {
        return mapper.toLearningCardsResponse(learningEnrolmentService.getCards(auth.getUserId(), learningEnrolmentId));
    }
}
