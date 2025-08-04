package com.JwtCode.controllers;

import com.JwtCode.DTO.*;
import com.JwtCode.enums.DifficultyLevel;
import com.JwtCode.service.QuizTakingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/quiz")
public class QuizTakingController {

    @Autowired
    private QuizTakingService quizTakingService;

    @GetMapping("/attempts/{userId}")
    @PreAuthorize("hasAnyRole('ROLE_ROLE_USER','ROLE_ROLE_ADMIN')")
    public ResponseEntity<List<PastQuizAttemptResponse>> getUserAttempts(@PathVariable int userId) {
        return ResponseEntity.ok(quizTakingService.getUserAttempts(userId));
    }

    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('ROLE_ROLE_USER', 'ROLE_ROLE_ADMIN')")
    public ResponseEntity<List<QuizSummaryDto>> getAllAvailableQuizzes() {
        return ResponseEntity.ok(quizTakingService.getAllAvailableQuizzes());
    }

    @PostMapping("/start")
    @PreAuthorize("hasAnyRole('ROLE_ROLE_USER','ROLE_ROLE_ADMIN')")
    public ResponseEntity<StartQuizResponse> startQuizAttempt(
            @RequestParam int userId,
            @RequestParam Long quizId, @RequestParam DifficultyLevel difficultyLevel) {
        StartQuizResponse response = quizTakingService.startQuizAndReturnFirstQuestion(userId, quizId, difficultyLevel);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/answer")
    @PreAuthorize("hasAnyRole('ROLE_ROLE_USER','ROLE_ROLE_ADMIN')")
    public ResponseEntity<NextQuestionResponse> submitAnswerAndGetNext(@RequestBody SubmitAnswerRequest request) {
        return ResponseEntity.ok(quizTakingService.submitAnswerAndFetchNext(request));
    }

    @PostMapping("/submit")
    @PreAuthorize("hasAnyRole('ROLE_ROLE_USER','ROLE_ROLE_ADMIN')")
    public ResponseEntity<QuizAnswerResponse> submitQuiz(@RequestParam Long quizAttemptId) {
        //QuizAnswerResponse response
        return ResponseEntity.ok(quizTakingService.submitQuiz(quizAttemptId));

    }
}
