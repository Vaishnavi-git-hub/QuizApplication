package com.JwtCode.service;

import com.JwtCode.DTO.*;
import com.JwtCode.enums.DifficultyLevel;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public interface QuizTakingService {

    //QuizAnswerResponse submitQuiz(int userId, QuizAnswerRequest request);

    List<PastQuizAttemptResponse> getUserAttempts(int userId);

    List<QuizSummaryDto> getAllAvailableQuizzes();

    //StartQuizResponse startQuizAndReturnFirstQuestion(int userId, Long quizId);

    NextQuestionResponse submitAnswerAndFetchNext(SubmitAnswerRequest req);

    QuizAnswerResponse submitQuiz(Long quizAttemptId);

    StartQuizResponse startQuizAndReturnFirstQuestion(int userId, Long quizId, DifficultyLevel difficultyLevel);

}
