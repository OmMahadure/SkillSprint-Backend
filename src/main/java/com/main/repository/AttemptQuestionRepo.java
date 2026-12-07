
package com.main.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.main.entity.AttemptQuestion;

public interface AttemptQuestionRepo
        extends JpaRepository<AttemptQuestion, Long> {

    List<AttemptQuestion> findByAttemptIdOrderByQuestionOrderAsc(Long attemptId);

    Optional<AttemptQuestion> findByAttemptIdAndQuestionId(
            Long attemptId, Long questionId);
}
