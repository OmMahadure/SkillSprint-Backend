
package com.main.dto;

import com.main.entity.AssessmentType;

public record AssessmentStartRequest(
    AssessmentType assessmentType,
    String topic
) {
}
