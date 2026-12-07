package com.main.service;

import org.springframework.http.HttpStatus;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import com.main.dto.*;
import com.main.entity.ExecutionStatus;
import com.main.entity.Judge0Language;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;

@Service
public class Judge0Service {

	private final RestClient judge0RestClient;
	private static final Logger log = LoggerFactory.getLogger(Judge0Service.class);

	public Judge0Service(RestClient judge0RestClient) {
		this.judge0RestClient = judge0RestClient;
	}

	// Submit code to Judge0
	public Judge0SubmissionResponse submitCode(CodeExecutionRequest request) {

		int languageId = Judge0Language.getId(request.language());

		Judge0SubmissionRequest judge0Request = new Judge0SubmissionRequest(request.sourceCode(), languageId,
				request.stdin() == null ? "" : request.stdin());

		try {
			return judge0RestClient.post()
					.uri(uriBuilder -> uriBuilder.path("/submissions").queryParam("base64_encoded", "false")
							.queryParam("wait", "false").build())
					.body(judge0Request).retrieve().body(Judge0SubmissionResponse.class);

		} catch (RestClientResponseException ex) {
			throw handleJudge0HttpError(ex);

		} catch (RestClientException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
					"Unable to connect to Judge0 while submitting code.");
		}
	}

	// Retrieve execution result
	public ExecutionResultResponse getResult(String token) {

		Judge0SubmissionResponse result;

		try {
			result = judge0RestClient
					.get().uri(uriBuilder -> uriBuilder.path("/submissions/{token}")
							.queryParam("base64_encoded", "false").build(token))
					.retrieve().body(Judge0SubmissionResponse.class);

		} catch (RestClientResponseException ex) {
			throw handleJudge0HttpError(ex);

		} catch (RestClientException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
					"Unable to retrieve execution result from Judge0.");
		}

		if (result == null || result.status() == null || result.status().id() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid response received from Judge0.");
		}

		int statusId = result.status().id();

		ExecutionStatus status = ExecutionStatus.statusFromJudge0(statusId);

		boolean finished = statusId != 1 && statusId != 2;

		return new ExecutionResultResponse(
				result.token() != null ? result.token() : token,
		                status,
		                getStatusMessage(status, result),
		                result.stdout(),
		                result.stderr(),
		                result.compileOutput(),
		                result.time(),
		                result.memory(),
		                finished);
	}

	// Convert Judge0 HTTP errors into clear API errors
	private ResponseStatusException handleJudge0HttpError(RestClientResponseException ex) {
		int statusCode = ex.getStatusCode().value();
		String responseBody = ex.getResponseBodyAsString();
		HttpHeaders headers = ex.getResponseHeaders();

		log.error("Judge0 HTTP error {} | Headers: {} | Body: {}", statusCode, headers, responseBody);

		if (statusCode == 429) {
			boolean quotaExhausted = responseBody != null
					&& (responseBody.toLowerCase().contains("quota")
							|| responseBody.toLowerCase().contains("exceeded"));

			String message = quotaExhausted
					? "Judge0 API quota exhausted. Check your Judge0/RapidAPI usage limit."
					: "Judge0 rate limit reached. Please try again later.";

			return new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, message);
		}

		if (statusCode == 401 || statusCode == 403) {
			return new ResponseStatusException(HttpStatus.BAD_GATEWAY,
					"Judge0 authentication or subscription error (HTTP " + statusCode + "). Check your API key/plan.");
		}

		return new ResponseStatusException(HttpStatus.BAD_GATEWAY,
				"Judge0 API request failed (HTTP " + statusCode + "). Check the Judge0 API configuration or service status.");
	}

	private String getStatusMessage(ExecutionStatus status, Judge0SubmissionResponse result) {

		return switch (status) {

		case IN_QUEUE -> "Your code is waiting for execution.";

		case PROCESSING -> "Your code is currently executing.";

		case ACCEPTED -> "Code executed successfully.";

		case WRONG_ANSWER -> "Code executed, but produced an incorrect output.";

		case TIME_LIMIT_EXCEEDED -> "Execution time limit exceeded.";

		case COMPILATION_ERROR -> result.compileOutput() != null ? result.compileOutput() : "Compilation failed.";

		case RUNTIME_ERROR -> result.stderr() != null ? result.stderr() : "Runtime error occurred.";

		case INTERNAL_ERROR -> "Judge0 encountered an internal error.";

		case EXEC_FORMAT_ERROR -> "Invalid executable format.";

		default -> result.message() != null ? result.message() : "Unknown execution status.";
		};
	}
}