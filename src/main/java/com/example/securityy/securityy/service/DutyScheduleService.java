package com.example.securityy.securityy.service;

import com.example.securityy.securityy.dto.DailyDutyResponse;
import com.example.securityy.securityy.dto.GuardSummary;
import com.example.securityy.securityy.dto.PostAssignment;
import com.example.securityy.securityy.entity.DutyAssignment;
import com.example.securityy.securityy.entity.DutyRole;
import com.example.securityy.securityy.entity.Guard;
import com.example.securityy.securityy.entity.Post;
import com.example.securityy.securityy.repository.DutyAssignmentRepository;
import com.example.securityy.securityy.repository.GuardRepository;
import com.example.securityy.securityy.repository.PostRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DutyScheduleService {
    private static final String SHIFT_START = "18:00";
    private static final String SHIFT_END = "18:00 (next day)";

    private final GuardRepository guardRepository;
    private final PostRepository postRepository;
    private final DutyAssignmentRepository dutyAssignmentRepository;

    public DutyScheduleService(GuardRepository guardRepository,
                               PostRepository postRepository,
                               DutyAssignmentRepository dutyAssignmentRepository) {
        this.guardRepository = guardRepository;
        this.postRepository = postRepository;
        this.dutyAssignmentRepository = dutyAssignmentRepository;
    }

    @Transactional
    public DailyDutyResponse getOrCreateDailySchedule(LocalDate dutyDate) {
        List<DutyAssignment> existing = dutyAssignmentRepository.findByDutyDate(dutyDate);
        if (!existing.isEmpty()) {
            return toResponse(dutyDate, existing);
        }

        List<Post> posts = postRepository.findAllByOrderByIdAsc();
        if (posts.isEmpty()) {
            throw new IllegalStateException("Postlar tapilmadi. Evvelce postlari elave edin.");
        }

        int requiredGuards = posts.stream().mapToInt(Post::getRequiredCount).sum();
        List<Guard> allGuards = guardRepository.findAllByOrderByIdAsc();
        if (allGuards.size() < requiredGuards + 1) {
            throw new IllegalStateException("Novbe ucun kifayet qeder muhafizeci yoxdur.");
        }

        Guard supervisor = pickFairSupervisor(guardRepository.findBySupervisorEligibleTrueOrderByIdAsc());
        if (supervisor == null) {
            throw new IllegalStateException("Nezaretci ucun uygun muhafizeci yoxdur.");
        }

        List<Guard> availableGuards = new ArrayList<>(allGuards);
        availableGuards.removeIf(guard -> Objects.equals(guard.getId(), supervisor.getId()));
        availableGuards.sort(Comparator
                .comparing((Guard guard) -> lastAssignmentDate(guard.getId()).orElse(null), Comparator.nullsFirst(LocalDate::compareTo))
                .thenComparing(Guard::getId));

        List<DutyAssignment> created = new ArrayList<>();
        created.add(new DutyAssignment(dutyDate, DutyRole.SUPERVISOR, supervisor, null, LocalDateTime.now()));

        int cursor = 0;
        for (Post post : posts) {
            for (int i = 0; i < post.getRequiredCount(); i++) {
                if (cursor >= availableGuards.size()) {
                    throw new IllegalStateException("Postlara novbe ucun kifayet qeder muhafizeci yoxdur.");
                }
                Guard guard = availableGuards.get(cursor++);
                created.add(new DutyAssignment(dutyDate, DutyRole.GUARD, guard, post, LocalDateTime.now()));
            }
        }

        dutyAssignmentRepository.saveAll(created);
        return toResponse(dutyDate, created);
    }

    private Guard pickFairSupervisor(List<Guard> eligible) {
        if (eligible.isEmpty()) {
            return null;
        }
        eligible.sort(Comparator
                .comparing((Guard guard) -> lastSupervisorDate(guard.getId()).orElse(null), Comparator.nullsFirst(LocalDate::compareTo))
                .thenComparing(Guard::getId));
        return eligible.get(0);
    }

    private Optional<LocalDate> lastAssignmentDate(Long guardId) {
        return dutyAssignmentRepository.findTopByGuardIdOrderByDutyDateDesc(guardId)
                .map(DutyAssignment::getDutyDate);
    }

    private Optional<LocalDate> lastSupervisorDate(Long guardId) {
        return dutyAssignmentRepository.findTopByGuardIdAndRoleOrderByDutyDateDesc(guardId, DutyRole.SUPERVISOR)
                .map(DutyAssignment::getDutyDate);
    }

    private DailyDutyResponse toResponse(LocalDate dutyDate, List<DutyAssignment> assignments) {
        GuardSummary supervisor = null;
        Map<Long, PostAssignmentBuilder> posts = new HashMap<>();

        for (DutyAssignment assignment : assignments) {
            if (assignment.getRole() == DutyRole.SUPERVISOR) {
                supervisor = toSummary(assignment.getGuard());
                continue;
            }
            Post post = assignment.getPost();
            PostAssignmentBuilder builder = posts.computeIfAbsent(post.getId(), key ->
                    new PostAssignmentBuilder(post.getId(), post.getName(), post.getRequiredCount()));
            builder.guards.add(toSummary(assignment.getGuard()));
        }

        List<PostAssignment> postAssignments = posts.values().stream()
                .sorted(Comparator.comparing(PostAssignmentBuilder::postId))
                .map(PostAssignmentBuilder::build)
                .toList();

        return new DailyDutyResponse(dutyDate, SHIFT_START, SHIFT_END, supervisor, postAssignments);
    }

    private GuardSummary toSummary(Guard guard) {
        return new GuardSummary(
                guard.getId(),
                guard.getFirstName(),
                guard.getLastName(),
                guard.getFatherName(),
                guard.getBirthDate(),
                guard.getEducationLevel(),
                guard.getAcceptanceDate()
        );
    }

    private static class PostAssignmentBuilder {
        private final Long postId;
        private final String postName;
        private final int requiredCount;
        private final List<GuardSummary> guards = new ArrayList<>();

        private PostAssignmentBuilder(Long postId, String postName, int requiredCount) {
            this.postId = postId;
            this.postName = postName;
            this.requiredCount = requiredCount;
        }

        private Long postId() {
            return postId;
        }

        private PostAssignment build() {
            return new PostAssignment(postId, postName, requiredCount, guards);
        }
    }
}
