
package com.main.dto;

import com.main.entity.ExecutionStatus;

public record TestCaseResultResponse(
    int testCaseNumber,
    boolean sample,
    boolean passed,
    ExecutionStatus status,
    String message,
    String actualOutput,
    int marksAwarded,
    int maximumMarks
) {}
