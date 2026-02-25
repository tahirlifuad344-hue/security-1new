package com.example.securityy.securityy.dto;

import java.util.List;

public record PostAssignment(
        Long postId,
        String postName,
        int requiredCount,
        List<GuardSummary> guards
) {
}
