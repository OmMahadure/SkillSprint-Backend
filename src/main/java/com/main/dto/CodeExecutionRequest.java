package com.main.dto;

import com.main.entity.ProgrammingLanguage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CodeExecutionRequest(
    @NotBlank 
    String sourceCode,
    @NotNull 
    ProgrammingLanguage language,
    String stdin
) {}