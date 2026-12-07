
package com.main.dto;

import java.util.List;

public record EvaluationResponse(
    Long questionId,
    int totalTestCases,
    int passedTestCases,
    int totalMarks,
    int obtainedMarks,
    String verdict,
    List<TestCaseResultResponse> testResults
) {}
