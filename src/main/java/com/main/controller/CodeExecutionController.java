package com.main.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.main.dto.*;
import com.main.service.Judge0Service;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/code")
@CrossOrigin(origins ="http://localhost:5173")
public class CodeExecutionController {

    private final Judge0Service judge0Service;

    public CodeExecutionController(Judge0Service judge0Service) {
        this.judge0Service = judge0Service;
    }

    @PostMapping("/execute")
    public ResponseEntity<Judge0SubmissionResponse> executeCode(
            @Valid @RequestBody CodeExecutionRequest request) {

        return ResponseEntity.ok(
            judge0Service.submitCode(request)
        );
    }

    @GetMapping("/result/{token}")
    public ResponseEntity<ExecutionResultResponse> getResult(
            @PathVariable String token) {

        return ResponseEntity.ok(
            judge0Service.getResult(token)
        );
    }
}