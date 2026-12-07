
package com.main.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.main.entity.Difficulty;
import com.main.entity.Question;
import com.main.entity.QuestionStatus;
import com.main.repository.QuestionRepo;

@Service
public class AssessmentQuestionSelectionService {

	private final QuestionRepo questionRepo;

	public AssessmentQuestionSelectionService(QuestionRepo questionRepo) {
		this.questionRepo = questionRepo;
	}

	public List<Question> selectQuestions(String topic, boolean topicBased) {

		List<Question> selectedQuestions = new ArrayList<>();

		// Fixed difficulty distribution
		selectByDifficulty(selectedQuestions, topic, topicBased, Difficulty.EASY, 5);

		selectByDifficulty(selectedQuestions, topic, topicBased, Difficulty.MEDIUM, 3);

		selectByDifficulty(selectedQuestions, topic, topicBased, Difficulty.HARD, 2);

		

		return selectedQuestions;
	}

	private void selectByDifficulty(List<Question> selectedQuestions, String topic, boolean topicBased,
			Difficulty difficulty, int requiredCount) {

		List<Question> availableQuestions;
		
		System.out.println(
			    "Difficulty: " + difficulty
			    + " | Required: " + requiredCount
			    
			);

		if (topicBased) {

			availableQuestions = questionRepo.findByTopicIgnoreCaseAndDifficultyAndStatus(topic, difficulty,
					QuestionStatus.PUBLISHED);
			
			System.out.println(
				    "Difficulty: " + difficulty
				    + " | Required: " + requiredCount
				    + " | Available: " + availableQuestions.size()
				);

		} else {

			availableQuestions = questionRepo.findByDifficultyAndStatus(difficulty, QuestionStatus.PUBLISHED);
			System.out.println(
				    "Difficulty: " + difficulty
				    + " | Required: " + requiredCount
				    + " | Available: " + availableQuestions.size()
				);
		}

		// Check whether enough questions are available
		if (availableQuestions.size() < requiredCount) {

			String message = "Not enough published " + difficulty + " questions";

			if (topicBased) {
				message += " for topic: " + topic;
			}

			message += ". Required: " + requiredCount + ", Available: " + availableQuestions.size();

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
		}

		// Randomly select the required number of questions
		Collections.shuffle(availableQuestions);

		selectedQuestions.addAll(availableQuestions.subList(0, requiredCount));
	}
}
