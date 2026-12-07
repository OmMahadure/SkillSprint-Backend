package com.main.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.main.dto.AdminCandidateAssessmentResponse;
import com.main.dto.AdminCandidateResponse;
import com.main.entity.AssessmentAttempt;
import com.main.entity.AssessmentType;
import com.main.entity.Role;
import com.main.entity.User;
import com.main.repository.AssessmentAttemptRepo;
import com.main.repository.UserRepo;

@Service
public class AdminCandidateResultsService {

    private final UserRepo userRepo;
    private final AssessmentAttemptRepo attemptRepo;

    public AdminCandidateResultsService(UserRepo userRepo,
                                       AssessmentAttemptRepo attemptRepo) {
        this.userRepo = userRepo;
        this.attemptRepo = attemptRepo;
    }

    @Transactional(readOnly = true)
    public List<AdminCandidateResponse> getCandidates() {
        List<User> candidates = userRepo.findAllByRoleOrderByNameAsc(Role.USER);

        return candidates.stream()
                .map(user -> new AdminCandidateResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getCreatedAt(),
                        attemptRepo.countByUserId(user.getId())
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminCandidateAssessmentResponse> getCandidateAssessments(Long userId) {
        User candidate = userRepo.findByIdAndRole(userId, Role.USER)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Candidate not found"));

        List<AssessmentAttempt> attempts =
                attemptRepo.findByUserIdOrderByStartedAtDesc(candidate.getId());

        // Attempt number is counted separately for each test type/topic.
        Map<String, Integer> attemptCounts = new HashMap<>();
        List<AdminCandidateAssessmentResponse> response = new ArrayList<>();

        // Number attempts oldest-to-newest, then return newest first.
        List<AssessmentAttempt> chronological = new ArrayList<>(attempts);
        chronological.sort((a, b) -> a.getStartedAt().compareTo(b.getStartedAt()));

        Map<Long, Integer> attemptNumberById = new HashMap<>();
        for (AssessmentAttempt attempt : chronological) {
            String key = getAttemptGroupKey(attempt.getAssessmentType(),
                    attempt.getSelectedTopic());
            int number = attemptCounts.getOrDefault(key, 0) + 1;
            attemptCounts.put(key, number);
            attemptNumberById.put(attempt.getId(), number);
        }

        for (AssessmentAttempt attempt : attempts) {
            String topic = attempt.getSelectedTopic();
            String name = attempt.getAssessmentType() == AssessmentType.GENERAL_DSA
                    ? "General DSA"
                    : (topic == null || topic.isBlank() ? "Topic Assessment" : topic);

            response.add(new AdminCandidateAssessmentResponse(
                    attempt.getId(),
                    name,
                    attempt.getAssessmentType(),
                    topic,
                    attemptNumberById.getOrDefault(attempt.getId(), 1),
                    attempt.getStatus(),
                    attempt.getObtainedMarks(),
                    attempt.getTotalMarks(),
                    attempt.getStartedAt(),
                    attempt.getSubmittedAt()
            ));
        }

        return response;
    }

    private String getAttemptGroupKey(AssessmentType type, String topic) {
        return type.name() + "::" + (topic == null ? "" : topic.trim().toLowerCase());
    }
}
