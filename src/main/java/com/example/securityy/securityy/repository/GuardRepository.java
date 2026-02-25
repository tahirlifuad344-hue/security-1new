package com.example.securityy.securityy.repository;

import com.example.securityy.securityy.entity.Guard;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuardRepository extends JpaRepository<Guard, Long> {
    List<Guard> findAllByOrderByIdAsc();

    List<Guard> findBySupervisorEligibleTrueOrderByIdAsc();
}
