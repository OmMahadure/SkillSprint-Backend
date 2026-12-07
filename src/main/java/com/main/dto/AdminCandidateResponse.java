package com.main.dto;

import java.time.LocalDateTime;

public record AdminCandidateResponse(
        Long userId,
        String name,
        String email,
        LocalDateTime registeredAt,
        long assessmentCount
) {}
