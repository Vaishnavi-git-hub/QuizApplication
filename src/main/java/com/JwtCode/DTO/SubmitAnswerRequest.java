package com.JwtCode.DTO;

import lombok.Data;

@Data
public class SubmitAnswerRequest {
    private Long quizAttemptId;
    private Long questionId;
    private Long selectedChoiceId;
    private int currentQuestionIndex;
}

