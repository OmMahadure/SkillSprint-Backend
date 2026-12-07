package com.main.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.main.dto.CodeEvaluationSubmissionRequest;
import com.main.dto.EvaluationResponse;
import com.main.service.EvaluationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/questions")
@CrossOrigin(origins ="http://localhost:5173")
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping("/{id}/evaluate")
    public ResponseEntity<EvaluationResponse> evaluateCode(
            @PathVariable Long id,
            @Valid @RequestBody CodeEvaluationSubmissionRequest request) {

        return ResponseEntity.ok(
            evaluationService.evaluate(id, request)
        );
    }
}