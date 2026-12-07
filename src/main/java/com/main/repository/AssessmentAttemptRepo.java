
package com.main.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.main.entity.AssessmentAttempt;
import com.main.entity.AttemptStatus;

public interface AssessmentAttemptRepo extends JpaRepository<AssessmentAttempt, Long> {

	Optional<AssessmentAttempt> findByIdAndUserId(Long id, Long userId);

	List<AssessmentAttempt> findByUserIdOrderByStartedAtDesc(Long userId);

	long countByUserId(Long userId);

	List<AssessmentAttempt> findByStatusAndExpiresAtBefore(AttemptStatus status, LocalDateTime time);
}
