package com.example.securityy.securityy.repository;

import com.example.securityy.securityy.entity.DutyAssignment;
import com.example.securityy.securityy.entity.DutyRole;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DutyAssignmentRepository extends JpaRepository<DutyAssignment, Long> {
    List<DutyAssignment> findByDutyDate(LocalDate dutyDate);

    Optional<DutyAssignment> findTopByGuardIdOrderByDutyDateDesc(Long guardId);

    Optional<DutyAssignment> findTopByGuardIdAndRoleOrderByDutyDateDesc(Long guardId, DutyRole role);
}
