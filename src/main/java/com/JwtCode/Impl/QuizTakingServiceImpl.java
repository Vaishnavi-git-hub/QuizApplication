package com.JwtCode.Impl;

import com.JwtCode.DTO.*;
import com.JwtCode.Repository.*;
import com.JwtCode.entities.*;
import com.JwtCode.enums.DifficultyLevel;
import com.JwtCode.exceptions.ResourceNotFoundException;
import com.JwtCode.service.QuizTakingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuizTakingServiceImpl implements QuizTakingService {

    @Value("${quiz.question.count.easy}")
    private int easyCount;

    @Value("${quiz.question.count.medium}")
    private int mediumCount;

    @Value("${quiz.question.count.hard}")
    private int hardCount;

    @Autowired
    private AuthUserRepository authUserRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private ChoiceRepository choiceRepository;

    @Autowired
    private QuizAttemptRepository quizAttemptRepository;

    @Autowired
    private AnswerRepository answerRepository;



    @Override
    public List<PastQuizAttemptResponse> getUserAttempts(int userId) {
        List<QuizAttempt> attempts = quizAttemptRepository.findByUserId(userId);
        return attempts.stream().map(attempt -> {
            PastQuizAttemptResponse resp = new PastQuizAttemptResponse();
            resp.setQuizId(attempt.getQuiz().getId());
            resp.setQuizTitle(attempt.getQuiz().getName());
            resp.setScore(attempt.getScore());
            resp.setAttemptedAt(attempt.getAttemptTime());
            return resp;
        }).collect(Collectors.toList());
    }

    public List<QuizSummaryDto> getAllAvailableQuizzes() {
        List<Quiz> quizzes = (List<Quiz>) quizRepository.findAll();
        return quizzes.stream()
                .map(quiz -> new QuizSummaryDto(quiz.getId(), quiz.getName(),quiz.getDurationInMinutes()))
                .collect(Collectors.toList());
    }



    @Override
    public NextQuestionResponse submitAnswerAndFetchNext(SubmitAnswerRequest req) {

        QuizAttempt attempt = quizAttemptRepository.findById(req.getQuizAttemptId())
                .orElseThrow(() -> new RuntimeException("QuizAttempt not found"));

        Question question = questionRepository.findById(req.getQuestionId())
                .orElseThrow(() -> new RuntimeException("Question not found"));

        Choice selected = choiceRepository.findById(req.getSelectedChoiceId())
                .orElseThrow(() -> new RuntimeException("Choice not found"));


        boolean isCorrect = selected.isCorrect();

        if (LocalDateTime.now().isAfter(attempt.getEndTime())) {
            throw new RuntimeException("Time is up for this quiz.");
        }

        // Save answer
        Answer answer = new Answer();
        answer.setQuestion(question);
        answer.setSelectedChoice(selected);
        answer.setCorrect(isCorrect);
        answer.setQuizAttempt(attempt);
        answerRepository.save(answer);

        if (isCorrect) {
            attempt.setScore(attempt.getScore() + 1);
        }
        quizAttemptRepository.save(attempt);

        int nextIndex = req.getCurrentQuestionIndex() + 1;
        List<Question> selectedQuestions = attempt.getSelectedQuestions();

        // End of quiz
        if (nextIndex >= selectedQuestions.size()) {
            return new NextQuestionResponse(true, nextIndex, null);
        }

        // Fetch next question
        Question nextQuestion = selectedQuestions.get(nextIndex);

        // Build choices
        List<NextQuestionResponse.ChoiceDto> choices = nextQuestion.getOptions().stream()
                .map(option -> {
                    NextQuestionResponse.ChoiceDto dto = new NextQuestionResponse.ChoiceDto();
                    dto.setId(option.getId());
                    dto.setMcqOption(option.getMcqOption());
                    return dto;
                }).toList();

        // Build question DTO with index
        NextQuestionResponse.QuestionDto qDto = new NextQuestionResponse.QuestionDto();
        qDto.setId(nextQuestion.getId());
        qDto.setQuestionText(nextQuestion.getQuestionName());
        qDto.setQuestionIndex(nextIndex);
        qDto.setChoices(choices);

        // Final response
        NextQuestionResponse response = new NextQuestionResponse();
        response.setQuizCompleted(false);
        response.setCurrentQuestionIndex(nextIndex);
        response.setNextQuestion(qDto);

        return response;
    }




    @Override
    public QuizAnswerResponse submitQuiz(Long quizAttemptId) {
        QuizAttempt attempt = quizAttemptRepository.findById(quizAttemptId)
                .orElseThrow(() -> new RuntimeException("QuizAttempt not found"));

        List<Answer> answers = answerRepository.findByQuizAttemptId(quizAttemptId);
        List<Question> allQuestions = attempt.getSelectedQuestions();

        Set<Long> attemptedQuestionIds = answers.stream()
                .map(a -> a.getQuestion().getId())
                .collect(Collectors.toSet());

        int correctCount = 0;
        List<QuizAnswerResponse.QuestionFeedback> feedbackList = new ArrayList<>();

        for (Answer answer : answers) {
            Question question = answer.getQuestion();
            Choice selected = answer.getSelectedChoice();

            QuizAnswerResponse.QuestionFeedback feedback = new QuizAnswerResponse.QuestionFeedback();
            feedback.setQuestionId(question.getId());
            feedback.setQuestionText(question.getQuestionName());
            feedback.setSelectedChoiceId(selected.getId());
            feedback.setSelectedChoiceText(selected.getMcqOption());
            feedback.setCorrect(answer.isCorrect());

            // Set correct answer
            question.getOptions().stream()
                    .filter(Choice::isCorrect)
                    .findFirst()
                    .ifPresent(correctChoice -> feedback.setCorrectAnswerText(correctChoice.getMcqOption()));

            if (answer.isCorrect()) {
                correctCount++;
            }

            feedbackList.add(feedback);
        }

        // Unattempted questions with choices
        List<QuizAnswerResponse.UnattemptedQuestion> unattempted = allQuestions.stream()
                .filter(q -> !attemptedQuestionIds.contains(q.getId()))
                .map(q -> {
                    QuizAnswerResponse.UnattemptedQuestion uq = new QuizAnswerResponse.UnattemptedQuestion();
                    uq.setQuestionId(q.getId());
                    uq.setQuestionText(q.getQuestionName());

                    List<QuizAnswerResponse.ChoiceDTO> choiceDTOs = q.getOptions().stream()
                            .map(choice -> {
                                QuizAnswerResponse.ChoiceDTO dto = new QuizAnswerResponse.ChoiceDTO();
                                dto.setChoiceId(choice.getId());
                                dto.setChoiceText(choice.getMcqOption());
                                return dto;
                            })
                            .toList();

                    uq.setChoices(choiceDTOs);
                    return uq;
                })
                .toList();

        // Set up full response
        QuizAnswerResponse response = new QuizAnswerResponse();
        response.setQuizTitle(attempt.getQuiz().getName());
        response.setQuizStartTime(attempt.getStartTime());
        response.setQuizEndTime(attempt.getEndTime());
        response.setTotalNumberOfQuestions(allQuestions.size());
        response.setTotalNumberOfAttendedQuestions(answers.size());
        response.setCorrectAnswers(correctCount);
        response.setScore(correctCount);
        response.setFeedbackList(feedbackList);
        response.setUnattemptedQuestions(unattempted);

        // Persist score
        attempt.setScore(correctCount);
        quizAttemptRepository.save(attempt);

        return response;
    }


    @Override
    public StartQuizResponse startQuizAndReturnFirstQuestion(int userId, Long quizId, DifficultyLevel difficultyLevel) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));

        AuthUser user = authUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        int numQuestions;
        switch (difficultyLevel) {
            case EASY -> numQuestions = easyCount;
            case MEDIUM -> numQuestions = mediumCount;
            case HARD -> numQuestions = hardCount;
            default -> throw new RuntimeException("Unsupported difficulty");
        }

        List<Question> availableQuestions = quiz.getQuestions().stream()
                .filter(q -> q.getDifficulty() == difficultyLevel)
                .collect(Collectors.toList());

        if (availableQuestions.size() < numQuestions) {
            throw new RuntimeException("Not enough questions available for selected difficulty");
        }

        Collections.shuffle(availableQuestions);
        List<Question> selected = availableQuestions.stream()
                .limit(numQuestions)
                .toList();

        QuizAttempt attempt = new QuizAttempt();
        attempt.setUser(user);
        attempt.setQuiz(quiz);
        attempt.setAttemptTime(LocalDateTime.now());
        attempt.setSelectedQuestions(selected);
        attempt.setStartTime(LocalDateTime.now());
        attempt.setEndTime(LocalDateTime.now().plusMinutes(quiz.getDurationInMinutes()));


        quizAttemptRepository.save(attempt);

        Question first = selected.get(0);

        StartQuizResponse.QuestionDto dto = new StartQuizResponse.QuestionDto();
        dto.setQuestionId(first.getId());
        dto.setQuestionText(first.getQuestionName());
        dto.setQuestionIndex(0);

        List<StartQuizResponse.QuestionDto.ChoiceDto> choiceDtos = first.getOptions().stream().map(c -> {
            StartQuizResponse.QuestionDto.ChoiceDto cd = new StartQuizResponse.QuestionDto.ChoiceDto();
            cd.setChoiceId(c.getId());
            cd.setText(c.getMcqOption());
            return cd;
        }).toList();
        dto.setChoices(choiceDtos);

        StartQuizResponse response = new StartQuizResponse();
        response.setQuizAttemptId(attempt.getId());
        response.setTotalQuestions(numQuestions);
        response.setDurationForQuiz(quiz.getDurationInMinutes());
        response.setFirstQuestion(dto);

        return response;

    }
}