package com.JwtCode.DTO;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class QuizAnswerResponse {
    private String quizTitle;
    private LocalDateTime quizStartTime;
    private LocalDateTime quizEndTime;

    private int totalNumberOfQuestions;
    private int totalNumberOfAttendedQuestions;
    private int correctAnswers;
    private int score;

    private List<QuestionFeedback> feedbackList = new ArrayList<>();
    private List<UnattemptedQuestion> unattemptedQuestions = new ArrayList<>();

    @Data
    public static class QuestionFeedback {
        private Long questionId;
        private String questionText;
        private Long selectedChoiceId;
        private String selectedChoiceText;
        private String correctAnswerText;
        private boolean correct;
    }

    @Data
    public static class UnattemptedQuestion {
        private Long questionId;
        private String questionText;
        private List<ChoiceDTO> choices = new ArrayList<>();
    }

    @Data
    public static class ChoiceDTO {
        private Long choiceId;
        private String choiceText;
    }
}
