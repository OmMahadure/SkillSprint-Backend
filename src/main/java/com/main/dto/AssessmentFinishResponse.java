package com.main.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.main.entity.AssessmentType;
import com.main.entity.AttemptStatus;

public record AssessmentFinishResponse(
        Long attemptId,
        AttemptStatus status,
        Integer obtainedMarks,
        Integer totalMarks,
        LocalDateTime submittedAt,
        String candidateName,
        String candidateEmail,
        AssessmentType assessmentType,
        String topic,
        List<String> languagesUsed,
        Integer totalQuestions,
        Integer correctAnswers,
        Integer incorrectAnswers,
        Integer unansweredQuestions
) {}
