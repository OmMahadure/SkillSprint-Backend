
package com.main.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.main.dto.AssessmentDetailsResponse;
import com.main.dto.AssessmentFinishResponse;
import com.main.dto.AssessmentHistoryResponse;
import com.main.dto.AssessmentStartResponse;
import com.main.dto.CodeEvaluationSubmissionRequest;
import com.main.dto.EvaluationResponse;
import com.main.entity.*;
import com.main.repository.*;

@Service
public class AssessmentService {

    private final AssessmentAttemptRepo attemptRepo;
    private final AttemptQuestionRepo attemptQuestionRepo;
    private final UserRepo userRepo;
    private final AssessmentQuestionSelectionService selectionService;
    private final EvaluationService evaluationService;
    private final AttemptAnswerRepo attemptAnswerRepo;

    public AssessmentService(
            AssessmentAttemptRepo attemptRepo,
            AttemptQuestionRepo attemptQuestionRepo,
            UserRepo userRepo,
            AssessmentQuestionSelectionService selectionService,EvaluationService evaluationService,AttemptAnswerRepo attemptAnswerRepo) {

        this.attemptRepo = attemptRepo;
        this.attemptQuestionRepo = attemptQuestionRepo;
        this.userRepo = userRepo;
        this.selectionService = selectionService;
        this.evaluationService=evaluationService;
        this.attemptAnswerRepo=attemptAnswerRepo;
    }
    
    

    @Transactional
    public AssessmentStartResponse startAssessment(
            AssessmentType assessmentType,
            String topic) {
    	System.out.println("Assessment start service called");

        // Validate assessment type
        if (assessmentType == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Assessment type is required"
            );
        }

        boolean topicBased =
                assessmentType == AssessmentType.TOPIC_BASED;

        // Validate topic
        if (topicBased && (topic == null || topic.isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Topic is required for a topic-based assessment"
            );
        }

        if (!topicBased) {
            topic = null;
        }

        // Identify the logged-in candidate
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // Select 10 published questions
        List<Question> selectedQuestions =
                selectionService.selectQuestions(topic, topicBased);

        // Create assessment attempt
        LocalDateTime startedAt = LocalDateTime.now();

        AssessmentAttempt attempt = new AssessmentAttempt();
        attempt.setUser(user);
        attempt.setAssessmentType(assessmentType);
        attempt.setSelectedTopic(topic);
        attempt.setStartedAt(startedAt);
        attempt.setExpiresAt(startedAt.plusMinutes(120));
        attempt.setStatus(AttemptStatus.IN_PROGRESS);
        attempt.setTotalMarks(40);
        attempt.setObtainedMarks(0);

        AssessmentAttempt savedAttempt =
                attemptRepo.save(attempt);

        // Save assigned questions in randomized order
        for (int i = 0; i < selectedQuestions.size(); i++) {

            Question question = selectedQuestions.get(i);

            AttemptQuestion attemptQuestion = new AttemptQuestion();

            attemptQuestion.setAttempt(savedAttempt);
            attemptQuestion.setQuestion(question);
            attemptQuestion.setQuestionOrder(i + 1);
            attemptQuestion.setDifficulty(question.getDifficulty());

            attemptQuestionRepo.save(attemptQuestion);
        }

        // Prepare response
        List<AssessmentStartResponse.AssignedQuestion> questions =
                selectedQuestions.stream()
                        .map(question -> {
                            int order = selectedQuestions.indexOf(question) + 1;

                            return new AssessmentStartResponse.AssignedQuestion(
                                    question.getId(),
                                    question.getTitle(),
                                    question.getDifficulty(),
                                    order
                            );
                        })
                        .toList();

        return new AssessmentStartResponse(
                savedAttempt.getId(),
                savedAttempt.getAssessmentType(),
                savedAttempt.getSelectedTopic(),
                savedAttempt.getStartedAt(),
                savedAttempt.getExpiresAt(),
                savedAttempt.getTotalMarks(),
                questions
        );
    }
    

@Transactional(readOnly = true)
public AssessmentDetailsResponse getAssessmentDetails(Long attemptId) {

    // Identify the logged-in candidate
    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

    String email = authentication.getName();

    User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            ));

    // Find attempt and verify ownership
    AssessmentAttempt attempt = attemptRepo
            .findByIdAndUserId(attemptId, user.getId())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Assessment attempt not found"
            ));

    // Retrieve questions in assigned order

List<AssessmentDetailsResponse.AssignedQuestion> questions =
        attemptQuestionRepo
                .findByAttemptIdOrderByQuestionOrderAsc(attemptId)
                .stream()
                .map(item -> {

                    Question question = item.getQuestion();

                    List<AssessmentDetailsResponse.SampleTestCase> sampleCases =
                            question.getTestCases()
                                    .stream()
                                    .filter(TestCase::isSample)
                                    .map(testCase ->
                                            new AssessmentDetailsResponse.SampleTestCase(
                                                    testCase.getInputData(),
                                                    testCase.getExpectedOutput()
                                            )
                                    )
                                    .toList();

                    return new AssessmentDetailsResponse.AssignedQuestion(
                            question.getId(),
                            question.getTitle(),
                            question.getDescription(),
                            item.getDifficulty(),
                            item.getQuestionOrder(),
                            sampleCases
                    );
                })
                .toList();


    return new AssessmentDetailsResponse(
            attempt.getId(),
            attempt.getAssessmentType(),
            attempt.getSelectedTopic(),
            attempt.getStartedAt(),
            attempt.getExpiresAt(),
            attempt.getStatus(),
            attempt.getTotalMarks(),
            attempt.getObtainedMarks(),
            questions
    );
}


public EvaluationResponse runAssessmentQuestion(
        Long attemptId,
        Long questionId,
        CodeEvaluationSubmissionRequest request) {

    // Identify the logged-in candidate
    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

    String email = authentication.getName();

    User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found"));

    // Verify assessment ownership
    AssessmentAttempt attempt = attemptRepo
            .findByIdAndUserId(attemptId, user.getId())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Assessment not found"));

    // Verify assessment status
    if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "This assessment is no longer active");
    }

    // Verify server-side expiry time
    if (LocalDateTime.now().isAfter(attempt.getExpiresAt())) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Assessment time has expired");
    }

    // Verify that the question belongs to this assessment
    attemptQuestionRepo
            .findByAttemptIdAndQuestionId(attemptId, questionId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Question does not belong to this assessment"));

    // Execute code using the existing Judge0 evaluation service
    return evaluationService.evaluate(questionId, request, false);
}


@Transactional
public EvaluationResponse submitAssessmentQuestion(
        Long attemptId,
        Long questionId,
        CodeEvaluationSubmissionRequest request) {

    // Validate request
    if (request == null || request.sourceCode() == null
            || request.sourceCode().isBlank()
            || request.language() == null
            ) {

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Source code and programming language are required"
        );
    }

    // Identify logged-in candidate
    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

    String email = authentication.getName();

    User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found"));

    // Verify assessment ownership
    AssessmentAttempt attempt = attemptRepo
            .findByIdAndUserId(attemptId, user.getId())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Assessment not found"));

    // Check assessment status
    if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Assessment is no longer active");
    }

    // Check assessment expiry
    if (!LocalDateTime.now().isBefore(attempt.getExpiresAt())) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Assessment time has expired");
    }

    // Verify question belongs to this assessment
    AttemptQuestion attemptQuestion = attemptQuestionRepo
            .findByAttemptIdAndQuestionId(attemptId, questionId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Question does not belong to this assessment"));

    // Evaluate code using existing Judge0 service
    EvaluationResponse evaluation =
            evaluationService.evaluate(questionId, request, false);

    // Find existing answer or create a new one
    AttemptAnswer answer = attemptAnswerRepo
            .findByAttemptQuestionId(attemptQuestion.getId())
            .orElseGet(AttemptAnswer::new);

    answer.setAttemptQuestion(attemptQuestion);
    answer.setLanguage(request.language());
    answer.setVerdict(evaluation.verdict());
    answer.setPassedTestCases(evaluation.passedTestCases());
    answer.setTotalTestCases(evaluation.totalTestCases());
    answer.setObtainedMarks(evaluation.obtainedMarks());
    answer.setEvaluatedAt(LocalDateTime.now());

    // Save latest evaluation result
    attemptAnswerRepo.save(answer);

    return evaluation;
}


@Transactional
public AssessmentFinishResponse finishAssessment(Long attemptId) {

    // Get logged-in user
    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

    String email = authentication.getName();

    User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found"));

    // Verify assessment ownership
    AssessmentAttempt attempt = attemptRepo
            .findByIdAndUserId(attemptId, user.getId())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Assessment not found"));

    // Return existing result if already finished
    if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
        return buildAssessmentResult(attempt, user);
    }

    // Calculate marks from submitted answers
    int obtainedMarks = 0;

    List<AttemptQuestion> questions =
            attemptQuestionRepo
                    .findByAttemptIdOrderByQuestionOrderAsc(attemptId);

    for (AttemptQuestion question : questions) {

        AttemptAnswer answer = attemptAnswerRepo
                .findByAttemptQuestionId(question.getId())
                .orElse(null);

        if (answer != null && answer.getObtainedMarks() != null) {
            obtainedMarks += answer.getObtainedMarks();
        }
    }

    // Save final assessment result
    LocalDateTime now = LocalDateTime.now();

    attempt.setObtainedMarks(obtainedMarks);
    attempt.setSubmittedAt(now);

    if (!now.isBefore(attempt.getExpiresAt())) {
        attempt.setStatus(AttemptStatus.TIME_EXPIRED);
    } else {
        attempt.setStatus(AttemptStatus.COMPLETED);
    }

    attemptRepo.save(attempt);

    return buildAssessmentResult(attempt, user);
}


private AssessmentFinishResponse buildAssessmentResult(
        AssessmentAttempt attempt,
        User user) {

    List<AttemptQuestion> questions =
            attemptQuestionRepo.findByAttemptIdOrderByQuestionOrderAsc(
                    attempt.getId());

    int correctAnswers = 0;
    int incorrectAnswers = 0;
    int unansweredQuestions = 0;

    List<String> languagesUsed = new java.util.ArrayList<>();

    for (AttemptQuestion question : questions) {
        AttemptAnswer answer = attemptAnswerRepo
                .findByAttemptQuestionId(question.getId())
                .orElse(null);

        if (answer == null) {
            unansweredQuestions++;
            continue;
        }

        if ("ACCEPTED".equalsIgnoreCase(answer.getVerdict())) {
            correctAnswers++;
        } else {
            incorrectAnswers++;
        }

        if (answer.getLanguage() != null) {
            String language = answer.getLanguage().name();
            if (!languagesUsed.contains(language)) {
                languagesUsed.add(language);
            }
        }
    }

    return new AssessmentFinishResponse(
            attempt.getId(),
            attempt.getStatus(),
            attempt.getObtainedMarks(),
            attempt.getTotalMarks(),
            attempt.getSubmittedAt(),
            user.getName(),
            user.getEmail(),
            attempt.getAssessmentType(),
            attempt.getSelectedTopic(),
            languagesUsed,
            questions.size(),
            correctAnswers,
            incorrectAnswers,
            unansweredQuestions
    );
}

public AssessmentFinishResponse getAssessmentResult(Long attemptId) {

    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

    String email = authentication.getName();

    User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found"));

    AssessmentAttempt attempt = attemptRepo
            .findByIdAndUserId(attemptId, user.getId())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Assessment not found"));

    if (attempt.getStatus() == AttemptStatus.IN_PROGRESS) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Assessment is not completed yet");
    }

    return buildAssessmentResult(attempt, user);
}


@Transactional(readOnly = true)
public AssessmentHistoryResponse getAssessmentHistory() {

    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

    String email = authentication.getName();

    User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found"));

    List<AssessmentHistoryResponse.AssessmentSummary> assessments =
            attemptRepo.findByUserIdOrderByStartedAtDesc(user.getId())
                    .stream()
                    .map(attempt ->
                            new AssessmentHistoryResponse.AssessmentSummary(
                                    attempt.getId(),
                                    attempt.getAssessmentType(),
                                    attempt.getSelectedTopic(),
                                    attempt.getStatus(),
                                    attempt.getStartedAt(),
                                    attempt.getSubmittedAt(),
                                    attempt.getObtainedMarks(),
                                    attempt.getTotalMarks()
                            )
                    )
                    .toList();

    return new AssessmentHistoryResponse(assessments);
}

@Scheduled(fixedRate = 60000)
@Transactional
public void expireAssessments() {

    LocalDateTime now = LocalDateTime.now();

    List<AssessmentAttempt> expiredAttempts =
            attemptRepo.findByStatusAndExpiresAtBefore(
                    AttemptStatus.IN_PROGRESS, now);

    for (AssessmentAttempt attempt : expiredAttempts) {

        int obtainedMarks = 0;

        List<AttemptQuestion> questions =
                attemptQuestionRepo
                        .findByAttemptIdOrderByQuestionOrderAsc(
                                attempt.getId());

        for (AttemptQuestion question : questions) {

            AttemptAnswer answer = attemptAnswerRepo
                    .findByAttemptQuestionId(question.getId())
                    .orElse(null);

            if (answer != null && answer.getObtainedMarks() != null) {
                obtainedMarks += answer.getObtainedMarks();
            }
        }

        attempt.setObtainedMarks(obtainedMarks);
        attempt.setStatus(AttemptStatus.TIME_EXPIRED);
        attempt.setSubmittedAt(now);

        attemptRepo.save(attempt);
    }
}

}
