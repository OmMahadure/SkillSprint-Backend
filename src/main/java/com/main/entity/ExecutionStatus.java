
package com.main.entity;

public enum ExecutionStatus {

    IN_QUEUE,
    PROCESSING,
    ACCEPTED,
    WRONG_ANSWER,
    TIME_LIMIT_EXCEEDED,
    COMPILATION_ERROR,
    RUNTIME_ERROR,
    INTERNAL_ERROR,
    EXEC_FORMAT_ERROR,
    UNKNOWN;

    public static ExecutionStatus statusFromJudge0(int statusId) {

        return switch (statusId) {
            case 1 -> IN_QUEUE;//Waiting for execution
            case 2 -> PROCESSING;//Code is executing
            case 3 -> ACCEPTED;//Successfully executed
            case 4 -> WRONG_ANSWER;//Output does not match expected output
            case 5 -> TIME_LIMIT_EXCEEDED;//Execution took too long
            case 6 -> COMPILATION_ERROR;//Code failed to compile
            case 7, 8, 9, 10, 11, 12 -> RUNTIME_ERROR;//Program crashed or exited unsuccessfully
            case 13 -> INTERNAL_ERROR;//Judge0 encountered an internal issue
            case 14 -> EXEC_FORMAT_ERROR;//Executable format is invalid
            default -> UNKNOWN;
        };
    }
}
