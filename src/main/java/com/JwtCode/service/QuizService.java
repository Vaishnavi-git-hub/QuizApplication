package com.JwtCode.service;

import com.JwtCode.DTO.QuizAnswerRequest;
import com.JwtCode.DTO.QuizAnswerResponse;
import com.JwtCode.DTO.QuizRequest;
import com.JwtCode.DTO.QuizSummaryDto;
import com.JwtCode.entities.Quiz;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public interface QuizService {
    Quiz createQuiz(QuizRequest request);

    Quiz updateQuiz(Long id, QuizRequest request);

    void deleteQuiz(Long id);

    List<QuizSummaryDto> getAllQuizzes();

    QuizSummaryDto getQuizById(Long id);
    Quiz createOrUpdateQuiz(QuizRequest request);

    void deleteQuestionById(List<Long> questionIds);


}
