
package com.main.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "attempt_answers")
public class AttemptAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Question assigned to this candidate's assessment
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_question_id", nullable = false, unique = true)
    private AttemptQuestion attemptQuestion;

    // Programming language used by the candidate
    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private @NotNull ProgrammingLanguage language;

    // Latest evaluation verdict: ACCEPTED or FAILED
    @Column(nullable = false, length = 30)
    private String verdict;

    // Number of test cases passed
    @Column(nullable = false)
    private Integer passedTestCases = 0;

    // Total number of test cases evaluated
    @Column(nullable = false)
    private Integer totalTestCases = 0;

    // Marks obtained for this question
    @Column(nullable = false)
    private Integer obtainedMarks = 0;

    // Time of the latest evaluation
    @Column(nullable = false)
    private LocalDateTime evaluatedAt;

    public AttemptAnswer() {
    }

    public Long getId() {
        return id;
    }

    public AttemptQuestion getAttemptQuestion() {
        return attemptQuestion;
    }

    public void setAttemptQuestion(AttemptQuestion attemptQuestion) {
        this.attemptQuestion = attemptQuestion;
    }

    public @NotNull ProgrammingLanguage getLanguage() {
        return language;
    }

    public void setLanguage(@NotNull ProgrammingLanguage programmingLanguage) {
        this.language = programmingLanguage;
    }

    public String getVerdict() {
        return verdict;
    }

    public void setVerdict(String verdict) {
        this.verdict = verdict;
    }

    public Integer getPassedTestCases() {
        return passedTestCases;
    }

    public void setPassedTestCases(Integer passedTestCases) {
        this.passedTestCases = passedTestCases;
    }

    public Integer getTotalTestCases() {
        return totalTestCases;
    }

    public void setTotalTestCases(Integer totalTestCases) {
        this.totalTestCases = totalTestCases;
    }

    public Integer getObtainedMarks() {
        return obtainedMarks;
    }

    public void setObtainedMarks(Integer obtainedMarks) {
        this.obtainedMarks = obtainedMarks;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(LocalDateTime evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }
}
