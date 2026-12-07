package com.main.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Judge0SubmissionResponse(
    String token,
    String stdout,
    String stderr,

    @JsonProperty("compile_output")
    String compileOutput,

    Judge0Status status,
    String time,
    Integer memory,
    
    @JsonProperty("exit_code")
    Integer exitCode,

    @JsonProperty("exit_signal")
    Integer exitSignal,

    String message
) {
    public record Judge0Status(
        Integer id,
        String description
    ) {}
}