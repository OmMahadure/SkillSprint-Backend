
package com.main.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.main.entity.AssessmentType;
import com.main.entity.AttemptStatus;
import com.main.entity.Difficulty;

public record AssessmentDetailsResponse(
    Long attemptId,
    AssessmentType assessmentType,
    String selectedTopic,
    LocalDateTime startedAt,
    LocalDateTime expiresAt,
    AttemptStatus status,
    Integer totalMarks,
    Integer obtainedMarks,
    List<AssignedQuestion> questions
) {

    public record AssignedQuestion(
        Long questionId,
        String title,
        String description,
        Difficulty difficulty,
        Integer questionOrder,
        List<SampleTestCase> testCases
    ) {
    }

    public record SampleTestCase(
        String inputData,
        String expectedOutput
    ) {
    }
}
