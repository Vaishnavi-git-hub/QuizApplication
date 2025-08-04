package com.JwtCode.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PastQuizAttemptResponse {

    private Long quizId;
    private String quizTitle;
    private int score;
    private LocalDateTime attemptedAt;
}
