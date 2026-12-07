
package com.main.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.main.dto.*;
import com.main.entity.*;
import com.main.repository.QuestionRepo;
import com.main.repository.TestCaseRepo;
import com.main.repository.SubmissionRepo;
import com.main.repository.UserRepo;

@Service
public class EvaluationService {

	private final QuestionRepo questionRepository;
	private final TestCaseRepo testCaseRepository;
	private final Judge0Service judge0Service;
	private final SubmissionRepo submissionRepository;
	private final UserRepo userRepository;

	public EvaluationService(QuestionRepo questionRepository, TestCaseRepo testCaseRepository,
			Judge0Service judge0Service, SubmissionRepo submissionRepository, UserRepo userRepository) {

		this.questionRepository = questionRepository;
		this.testCaseRepository = testCaseRepository;
		this.judge0Service = judge0Service;
		this.submissionRepository = submissionRepository;
		this.userRepository = userRepository;
	}

	public EvaluationResponse evaluate(Long questionId, CodeEvaluationSubmissionRequest request) {
	    return evaluate(questionId, request, true);
	}

	public EvaluationResponse evaluate(Long questionId, CodeEvaluationSubmissionRequest request, boolean saveSubmission) {

		// 1. Get authenticated user
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || !authentication.isAuthenticated()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not authenticated");
		}

		User user = userRepository.findByEmail(authentication.getName()).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found"));

		// 2. Verify published question
		Question question = questionRepository.findByIdAndStatus(questionId, QuestionStatus.PUBLISHED)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));

		// 3. Retrieve test cases
		List<TestCase> testCases = testCaseRepository.findByQuestion_IdOrderByExecutionOrderAsc(questionId);

		if (testCases.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No test cases configured for this question");
		}

		List<TestCaseResultResponse> results = new ArrayList<>();

		int totalMarks = 4;
		int passedCount = 0;
		int testNumber = 0;

		// 4. Execute code against every test case
		for (TestCase testCase : testCases) {

			testNumber++;

			CodeExecutionRequest executionRequest = new CodeExecutionRequest(request.sourceCode(), request.language(),
					testCase.getInputData());

			ExecutionResultResponse execution = executeAndWait(executionRequest);

			boolean passed = false;
			String actualOutput = execution.stdout();

			if (execution.status() == ExecutionStatus.ACCEPTED) {
				passed = normalize(actualOutput).equals(normalize(testCase.getExpectedOutput()));
			}

			int marksAwarded=0;

			if (passed) {
				passedCount++;
			}

			// 5. Hide hidden test-case output and maximum marks
			results.add(new TestCaseResultResponse(testNumber, testCase.isSample(), passed,
					passed ? ExecutionStatus.ACCEPTED
							: execution.status() == ExecutionStatus.ACCEPTED ? ExecutionStatus.WRONG_ANSWER
									: execution.status(),
					passed ? "Test case passed"
							: execution.status() == ExecutionStatus.ACCEPTED ? "Incorrect output" : execution.message(),
					testCase.isSample() ? actualOutput : null, marksAwarded,
					testCase.isSample() ? testCase.getMarks() : 0));
		}

		// 6. Determine final verdict
		int obtainedMarks = passedCount == testCases.size() ? 4 : 0;

		String verdict = passedCount == testCases.size() ? "ACCEPTED" : "FAILED";
		
		// 7. Save evaluation result only when required
		if (saveSubmission) {

		    Submission submission = new Submission();

		    submission.setUser(user);
		    submission.setQuestion(question);
		    submission.setLanguage(request.language());
		    submission.setVerdict(verdict);
		    submission.setTotalTestCases(testCases.size());
		    submission.setPassedTestCases(passedCount);
		    submission.setTotalMarks(totalMarks);
		    submission.setObtainedMarks(obtainedMarks);

		    submissionRepository.save(submission);
		}

		// 8. Return evaluation response
		return new EvaluationResponse(questionId, testCases.size(), passedCount, totalMarks, obtainedMarks, verdict,
				results);
	}

	// Submit code and poll until execution finishes
	private ExecutionResultResponse executeAndWait(CodeExecutionRequest request) {

		Judge0SubmissionResponse submission = judge0Service.submitCode(request);

		if (submission == null || submission.token() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Judge0 did not return a submission token");
		}

		String token = submission.token();

		for (int attempt = 0; attempt < 20; attempt++) {

			try {
				Thread.sleep(1000);
			} catch (InterruptedException ex) {
				Thread.currentThread().interrupt();

				throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Execution polling interrupted");
			}

			ExecutionResultResponse result = judge0Service.getResult(token);

			if (result.finished()) {
				return result;
			}
		}

		throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Judge0 execution did not finish in time");
	}

	// Ignore differences in whitespace
	private String normalize(String output) {

		if (output == null) {
			return "";
		}

		return output.trim().replaceAll("\\s+", " ");
	}
}
