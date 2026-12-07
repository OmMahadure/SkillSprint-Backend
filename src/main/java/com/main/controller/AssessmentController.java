
package com.main.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.main.dto.AssessmentDetailsResponse;
import com.main.dto.AssessmentFinishResponse;
import com.main.dto.AssessmentHistoryResponse;
import com.main.dto.AssessmentStartRequest;
import com.main.dto.AssessmentStartResponse;
import com.main.service.AssessmentService;
import com.main.dto.CodeEvaluationSubmissionRequest;
import com.main.dto.EvaluationResponse;

@RestController
@RequestMapping("/api/assessments")
@CrossOrigin(origins = "http://localhost:5173")
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @PostMapping("/start")
    public ResponseEntity<AssessmentStartResponse> startAssessment(
            @RequestBody AssessmentStartRequest request) {

        AssessmentStartResponse response =
                assessmentService.startAssessment(
                        request.assessmentType(),
                        request.topic()
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }
    

@GetMapping("/{attemptId}")
public ResponseEntity<AssessmentDetailsResponse> getAssessmentDetails(
        @PathVariable Long attemptId) {

    AssessmentDetailsResponse response =
            assessmentService.getAssessmentDetails(attemptId);

    return ResponseEntity.ok(response);
}


@PostMapping("/{attemptId}/questions/{questionId}/run")
public ResponseEntity<EvaluationResponse> runQuestionCode(
        @PathVariable Long attemptId,
        @PathVariable Long questionId,
        @RequestBody CodeEvaluationSubmissionRequest request) {

    EvaluationResponse response =
            assessmentService.runAssessmentQuestion(
                    attemptId,
                    questionId,
                    request
            );

    return ResponseEntity.ok(response);
}


@PostMapping("/{attemptId}/questions/{questionId}/submit")
public ResponseEntity<EvaluationResponse> submitQuestion(
        @PathVariable Long attemptId,
        @PathVariable Long questionId,
        @RequestBody CodeEvaluationSubmissionRequest request) {

    EvaluationResponse response =
            assessmentService.submitAssessmentQuestion(
                    attemptId,
                    questionId,
                    request
            );

    return ResponseEntity.ok(response);
}


@PostMapping("/{attemptId}/finish")
public ResponseEntity<AssessmentFinishResponse> finishAssessment(
        @PathVariable Long attemptId) {

    AssessmentFinishResponse response =
            assessmentService.finishAssessment(attemptId);

    return ResponseEntity.ok(response);
}

@GetMapping("/{attemptId}/result")
public ResponseEntity<AssessmentFinishResponse> getAssessmentResult(
        @PathVariable Long attemptId) {

    AssessmentFinishResponse response =
            assessmentService.getAssessmentResult(attemptId);

    return ResponseEntity.ok(response);
}

@GetMapping("/history")
public ResponseEntity<AssessmentHistoryResponse> getAssessmentHistory() {

    AssessmentHistoryResponse response =
            assessmentService.getAssessmentHistory();

    return ResponseEntity.ok(response);
}


}
