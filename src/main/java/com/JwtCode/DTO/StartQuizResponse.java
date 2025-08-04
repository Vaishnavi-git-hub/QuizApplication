package com.JwtCode.DTO;

import lombok.Data;

import java.util.List;

@Data
public class StartQuizResponse {
    private Long quizAttemptId;
    private int totalQuestions;
    private int durationForQuiz;
    private QuestionDto firstQuestion;

    @Data
    public static class QuestionDto {
        private Long questionId;
        private int questionIndex;
        private String questionText;
        private List<ChoiceDto> choices;

        @Data
        public static class ChoiceDto {
            private Long choiceId;
            private String text;
        }

    }
}
