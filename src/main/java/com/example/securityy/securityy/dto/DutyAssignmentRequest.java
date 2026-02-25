package com.example.securityy.securityy.dto;

import com.example.securityy.securityy.entity.DutyRole;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DutyAssignmentRequest {
    private LocalDate dutyDate;
    private DutyRole role;
    private Long guardId;
    private Long postId;
    private LocalDateTime createdAt;

    public LocalDate getDutyDate() {
        return dutyDate;
    }

    public void setDutyDate(LocalDate dutyDate) {
        this.dutyDate = dutyDate;
    }

    public DutyRole getRole() {
        return role;
    }

    public void setRole(DutyRole role) {
        this.role = role;
    }

    public Long getGuardId() {
        return guardId;
    }

    public void setGuardId(Long guardId) {
        this.guardId = guardId;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
