package com.JwtCode.DTO;


import com.JwtCode.enums.DifficultyLevel;
import lombok.Data;
import lombok.Getter;

import java.util.List;

@Data
public class QuizRequest {
    private String name;
    private int durationInMinutes;
    private List<QuestionRequest> questions;

    @Data
    public static class QuestionRequest {
        private String questionName;
        private DifficultyLevel difficulty;
        private List<OptionRequest> options;

        @Data
        @Getter
        public static class OptionRequest {
            private String mcqOption;
            private boolean correct;

            public boolean getCorrect() {
                return correct;
            }
        }
    }
}
