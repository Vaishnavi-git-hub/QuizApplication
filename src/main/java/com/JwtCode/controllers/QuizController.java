package com.JwtCode.controllers;

import com.JwtCode.DTO.QuizRequest;
import com.JwtCode.DTO.QuizSummaryDto;
import com.JwtCode.entities.Quiz;
import com.JwtCode.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quiz")
public class QuizController {

    @Autowired
    private  QuizService quizService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ROLE_ROLE_ADMIN')")
    public ResponseEntity<Quiz> createQuiz(@RequestBody QuizRequest request) {
        Quiz quiz = quizService.createQuiz(request);
        return new ResponseEntity<>(quiz, HttpStatus.CREATED);
    }

    // Create or update quiz
    @PostMapping("/upsert")
    @PreAuthorize("hasRole('ROLE_ROLE_ADMIN')")
    public ResponseEntity<Quiz> createOrUpdateQuiz(@RequestBody QuizRequest request) {
        Quiz savedQuiz = quizService.createOrUpdateQuiz(request);
        return ResponseEntity.ok(savedQuiz);
    }

    //delete quiz
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ROLE_ROLE_ADMIN')")
    public ResponseEntity<String> deleteQuiz(@PathVariable Long id)
    {
        quizService.deleteQuiz(id);
        return ResponseEntity.ok("Quiz with id "+id+"  has been deleted");
    }

    //delete questions
    @DeleteMapping("/deleteQuestions")
    @PreAuthorize("hasRole('ROLE_ROLE_ADMIN')")
    public ResponseEntity<String> deleteQuestions(@RequestBody List<Long> questionIds)
    {
      quizService.deleteQuestionById(questionIds);

      return ResponseEntity.ok("Quiz with id "+questionIds+" has been deleted");
    }

    @GetMapping("/getAllQuizzes")
    @PreAuthorize("hasRole('ROLE_ROLE_ADMIN')")
    public ResponseEntity<List<QuizSummaryDto>> getAllQuizzes()
    {
        List<QuizSummaryDto> quizzes = quizService.getAllQuizzes();
        return ResponseEntity.ok(quizzes);
    }

    @GetMapping("/getQuizById/{id}")
    @PreAuthorize("hasRole('ROLE_ROLE_ADMIN')")
    public ResponseEntity<QuizSummaryDto> getQuizById(@PathVariable Long id)
    {
       QuizSummaryDto quizSummaryDto=quizService.getQuizById(id);
       return ResponseEntity.ok(quizSummaryDto);
    }




}
