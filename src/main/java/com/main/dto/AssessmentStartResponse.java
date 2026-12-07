
package com.main.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.main.entity.AssessmentType;
import com.main.entity.Difficulty;

public record AssessmentStartResponse(
    Long attemptId,
    AssessmentType assessmentType,
    String selectedTopic,
    LocalDateTime startedAt,
    LocalDateTime expiresAt,
    Integer totalMarks,
    List<AssignedQuestion> questions
) {

    public record AssignedQuestion(
        Long questionId,
        String title,
        Difficulty difficulty,
        Integer questionOrder
    ) {
    }
}
