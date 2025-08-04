package com.JwtCode.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NextQuestionResponse {
    private boolean quizCompleted;
    private int currentQuestionIndex;
    private QuestionDto nextQuestion;

    @Data
    public static class QuestionDto {
        private Long id;
        private String questionText;
        private int questionIndex;
        private List<ChoiceDto> choices;
    }

    @Data
    public static class ChoiceDto {
        private Long id;
        private String mcqOption;
    }
}


