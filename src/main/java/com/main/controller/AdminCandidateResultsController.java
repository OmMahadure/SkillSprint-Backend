package com.main.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.main.dto.AdminCandidateAssessmentResponse;
import com.main.dto.AdminCandidateResponse;
import com.main.service.AdminCandidateResultsService;

@RestController
@RequestMapping("/api/admin/candidates")
public class AdminCandidateResultsController {

    private final AdminCandidateResultsService adminResultsService;

    public AdminCandidateResultsController(
            AdminCandidateResultsService adminResultsService) {
        this.adminResultsService = adminResultsService;
    }

    @GetMapping
    public List<AdminCandidateResponse> getCandidates() {
        return adminResultsService.getCandidates();
    }

    @GetMapping("/{userId}/assessments")
    public List<AdminCandidateAssessmentResponse> getCandidateAssessments(
            @PathVariable Long userId) {
        return adminResultsService.getCandidateAssessments(userId);
    }
}
