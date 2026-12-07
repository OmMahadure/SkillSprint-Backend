
package com.main.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.main.entity.AttemptAnswer;

public interface AttemptAnswerRepo
        extends JpaRepository<AttemptAnswer, Long> {

    Optional<AttemptAnswer> findByAttemptQuestionId(Long attemptQuestionId);
}
