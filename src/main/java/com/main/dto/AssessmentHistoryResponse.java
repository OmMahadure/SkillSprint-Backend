package com.main.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.main.entity.AssessmentType;
import com.main.entity.AttemptStatus;

public record AssessmentHistoryResponse(
        List<AssessmentSummary> assessments
) {
    public record AssessmentSummary(
            Long attemptId,
            AssessmentType assessmentType,
            String selectedTopic,
            AttemptStatus status,
            LocalDateTime startedAt,
            LocalDateTime submittedAt,
            Integer obtainedMarks,
            Integer totalMarks
    ) {}
}