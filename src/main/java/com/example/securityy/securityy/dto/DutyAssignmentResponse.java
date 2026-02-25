package com.example.securityy.securityy.dto;

import com.example.securityy.securityy.entity.DutyRole;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DutyAssignmentResponse {
    private final Long id;
    private final LocalDate dutyDate;
    private final DutyRole role;
    private final Long guardId;
    private final Long postId;
    private final LocalDateTime createdAt;

    public DutyAssignmentResponse(Long id, LocalDate dutyDate, DutyRole role,
                                  Long guardId, Long postId, LocalDateTime createdAt) {
        this.id = id;
        this.dutyDate = dutyDate;
        this.role = role;
        this.guardId = guardId;
        this.postId = postId;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getDutyDate() {
        return dutyDate;
    }

    public DutyRole getRole() {
        return role;
    }

    public Long getGuardId() {
        return guardId;
    }

    public Long getPostId() {
        return postId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
