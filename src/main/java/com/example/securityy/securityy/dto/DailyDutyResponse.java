package com.example.securityy.securityy.dto;

import java.time.LocalDate;
import java.util.List;

public record DailyDutyResponse(
        LocalDate dutyDate,
        String shiftStart,
        String shiftEnd,
        GuardSummary supervisor,
        List<PostAssignment> posts
) {
}
