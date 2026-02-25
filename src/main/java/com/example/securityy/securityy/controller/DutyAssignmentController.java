package com.example.securityy.securityy.controller;

import com.example.securityy.securityy.dto.ApiError;
import com.example.securityy.securityy.dto.DutyAssignmentRequest;
import com.example.securityy.securityy.dto.DutyAssignmentResponse;
import com.example.securityy.securityy.entity.DutyAssignment;
import com.example.securityy.securityy.entity.Guard;
import com.example.securityy.securityy.entity.Post;
import com.example.securityy.securityy.repository.DutyAssignmentRepository;
import com.example.securityy.securityy.repository.GuardRepository;
import com.example.securityy.securityy.repository.PostRepository;
import java.time.LocalDateTime;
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
@RequestMapping("/api/duty-assignments")
public class DutyAssignmentController {
    private final DutyAssignmentRepository dutyAssignmentRepository;
    private final GuardRepository guardRepository;
    private final PostRepository postRepository;

    public DutyAssignmentController(DutyAssignmentRepository dutyAssignmentRepository,
                                    GuardRepository guardRepository,
                                    PostRepository postRepository) {
        this.dutyAssignmentRepository = dutyAssignmentRepository;
        this.guardRepository = guardRepository;
        this.postRepository = postRepository;
    }

    @GetMapping
    public List<DutyAssignmentResponse> getAll() {
        return dutyAssignmentRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return dutyAssignmentRepository.findById(id)
                .<ResponseEntity<?>>map(entity -> ResponseEntity.ok(toResponse(entity)))
                .orElseGet(() -> ResponseEntity.status(404).body(new ApiError("Duty assignment tapilmadi.")));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody DutyAssignmentRequest request) {
        if (!isValidRequest(request)) {
            return ResponseEntity.badRequest().body(new ApiError("Melumatlar tamam deyil."));
        }

        Optional<Guard> guardOpt = guardRepository.findById(request.getGuardId());
        if (guardOpt.isEmpty()) {
            return ResponseEntity.status(404).body(new ApiError("Guard tapilmadi."));
        }

        Post post = null;
        if (request.getPostId() != null) {
            Optional<Post> postOpt = postRepository.findById(request.getPostId());
            if (postOpt.isEmpty()) {
                return ResponseEntity.status(404).body(new ApiError("Post tapilmadi."));
            }
            post = postOpt.get();
        }

        LocalDateTime createdAt = request.getCreatedAt() != null ? request.getCreatedAt() : LocalDateTime.now();
        DutyAssignment created = new DutyAssignment(
                request.getDutyDate(),
                request.getRole(),
                guardOpt.get(),
                post,
                createdAt
        );
        return ResponseEntity.ok(toResponse(dutyAssignmentRepository.save(created)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @RequestBody DutyAssignmentRequest request) {
        Optional<DutyAssignment> existingOpt = dutyAssignmentRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.status(404).body(new ApiError("Duty assignment tapilmadi."));
        }

        DutyAssignment existing = existingOpt.get();

        if (request.getDutyDate() == null || request.getRole() == null || request.getGuardId() == null) {
            return ResponseEntity.badRequest().body(new ApiError("Melumatlar tamam deyil."));
        }

        Optional<Guard> guardOpt = guardRepository.findById(request.getGuardId());
        if (guardOpt.isEmpty()) {
            return ResponseEntity.status(404).body(new ApiError("Guard tapilmadi."));
        }

        Post post = null;
        if (request.getPostId() != null) {
            Optional<Post> postOpt = postRepository.findById(request.getPostId());
            if (postOpt.isEmpty()) {
                return ResponseEntity.status(404).body(new ApiError("Post tapilmadi."));
            }
            post = postOpt.get();
        }

        existing.setDutyDate(request.getDutyDate());
        existing.setRole(request.getRole());
        existing.setGuard(guardOpt.get());
        existing.setPost(post);
        if (request.getCreatedAt() != null) {
            existing.setCreatedAt(request.getCreatedAt());
        }

        return ResponseEntity.ok(toResponse(dutyAssignmentRepository.save(existing)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!dutyAssignmentRepository.existsById(id)) {
            return ResponseEntity.status(404).body(new ApiError("Duty assignment tapilmadi."));
        }
        dutyAssignmentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isValidRequest(DutyAssignmentRequest request) {
        return request.getDutyDate() != null && request.getRole() != null && request.getGuardId() != null;
    }

    private DutyAssignmentResponse toResponse(DutyAssignment entity) {
        Long postId = entity.getPost() != null ? entity.getPost().getId() : null;
        return new DutyAssignmentResponse(
                entity.getId(),
                entity.getDutyDate(),
                entity.getRole(),
                entity.getGuard().getId(),
                postId,
                entity.getCreatedAt()
        );
    }
}
