package com.example.securityy.securityy.dto;

import com.example.securityy.securityy.entity.EducationLevel;
import java.time.LocalDate;

public record GuardSummary(
        Long id,
        String firstName,
        String lastName,
        String fatherName,
        LocalDate birthDate,
        EducationLevel educationLevel,
        LocalDate acceptanceDate
) {
}
