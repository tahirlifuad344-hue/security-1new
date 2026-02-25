package com.example.securityy.securityy.controller;

import com.example.securityy.securityy.dto.ApiError;
import com.example.securityy.securityy.entity.Guard;
import com.example.securityy.securityy.repository.GuardRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/guards")
public class GuardController {
    private final GuardRepository guardRepository;

    public GuardController(GuardRepository guardRepository) {
        this.guardRepository = guardRepository;
    }

    @GetMapping
    public List<Guard> getAll() {
        return guardRepository.findAllByOrderByIdAsc();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return guardRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body(new ApiError("Guard tapilmadi.")));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Guard guard) {
        if (!isValid(guard)) {
            return ResponseEntity.badRequest().body(new ApiError("Melumatlar tamam deyil."));
        }
        return ResponseEntity.ok(guardRepository.save(guard));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Guard updated) {
        Optional<Guard> existingOpt = guardRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.status(404).body(new ApiError("Guard tapilmadi."));
        }
        if (!isValid(updated)) {
            return ResponseEntity.badRequest().body(new ApiError("Melumatlar tamam deyil."));
        }
        Guard existing = existingOpt.get();
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setFatherName(updated.getFatherName());
        existing.setBirthDate(updated.getBirthDate());
        existing.setEducationLevel(updated.getEducationLevel());
        existing.setAcceptanceDate(updated.getAcceptanceDate());
        existing.setSupervisorEligible(updated.isSupervisorEligible());
        return ResponseEntity.ok(guardRepository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!guardRepository.existsById(id)) {
            return ResponseEntity.status(404).body(new ApiError("Guard tapilmadi."));
        }
        guardRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isValid(Guard guard) {
        return guard != null
                && guard.getFirstName() != null
                && guard.getLastName() != null
                && guard.getFatherName() != null
                && guard.getBirthDate() != null
                && guard.getEducationLevel() != null
                && guard.getAcceptanceDate() != null;
    }
}
