package com.JwtCode.DTO;

import lombok.Data;

import java.util.List;

@Data
public class QuizAnswerRequest {
    private Long quizId;
    private List<QuestionAnswer> answers;

    @Data
    public static class QuestionAnswer {
        private Long questionId;
        private Long selectedChoiceId;
    }
}