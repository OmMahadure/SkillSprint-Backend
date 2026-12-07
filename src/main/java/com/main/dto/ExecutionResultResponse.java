package com.main.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.main.entity.ExecutionStatus;

public record ExecutionResultResponse(
    String token,
    ExecutionStatus status,
    String message,
    String stdout,
    String stderr,
    @JsonProperty("compile_output")
    String compileOutput,
    String time,
    Integer memory,
    boolean finished
) {}


