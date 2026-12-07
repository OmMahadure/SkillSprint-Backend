package com.main.dto;

import java.time.LocalDateTime;

import com.main.entity.AssessmentType;
import com.main.entity.AttemptStatus;

public record AdminCandidateAssessmentResponse(
        Long attemptId,
        String assessmentName,
        AssessmentType testType,
        String selectedTopic,
        int attemptNumber,
        AttemptStatus status,
        Integer obtainedMarks,
        Integer totalMarks,
        LocalDateTime startedAt,
        LocalDateTime submittedAt
) {}
