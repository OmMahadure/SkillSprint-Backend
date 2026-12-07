
package com.main.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "attempt_questions",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"attempt_id", "question_order"}
        ),
        @UniqueConstraint(
            columnNames = {"attempt_id", "question_id"}
        )
    }
)
public class AttemptQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Assessment attempt to which this question belongs
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private AssessmentAttempt attempt;

    // Actual question selected from the question bank
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // Position of the question in the assessment (1 to 10)
    @Column(name = "question_order", nullable = false)
    private Integer questionOrder;

    // Difficulty snapshot at the time of assessment creation
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Difficulty difficulty;

    public AttemptQuestion() {
    }

    public Long getId() {
        return id;
    }

    public AssessmentAttempt getAttempt() {
        return attempt;
    }

    public void setAttempt(AssessmentAttempt attempt) {
        this.attempt = attempt;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public Integer getQuestionOrder() {
        return questionOrder;
    }

    public void setQuestionOrder(Integer questionOrder) {
        this.questionOrder = questionOrder;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }
}
