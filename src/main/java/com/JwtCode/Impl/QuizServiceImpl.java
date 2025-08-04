package com.JwtCode.Impl;


import com.JwtCode.DTO.QuizRequest;
import com.JwtCode.DTO.QuizSummaryDto;
import com.JwtCode.Repository.QuestionRepository;
import com.JwtCode.Repository.QuizRepository;
import com.JwtCode.entities.Choice;
import com.JwtCode.entities.Question;
import com.JwtCode.entities.Quiz;
import com.JwtCode.exceptions.ResourceNotFoundException;
import com.JwtCode.service.QuizService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class QuizServiceImpl implements QuizService {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;


    @Override
    public Quiz createQuiz(QuizRequest request) {
        Quiz quiz = quizRepository.findByName(request.getName()).orElse(null);

        if (quiz == null) {
            quiz = new Quiz();
            quiz.setName(request.getName());

        }

        List<Question> existingQuestions = quiz.getQuestions();

        for (QuizRequest.QuestionRequest q : request.getQuestions()) {
            boolean questionExists = existingQuestions.stream()
                    .anyMatch(eq -> eq.getQuestionName().equalsIgnoreCase(q.getQuestionName()));

            if (!questionExists) {
                Question question = new Question();
                question.setQuestionName(q.getQuestionName());
                question.setQuiz(quiz);

                List<Choice> options = q.getOptions().stream().map(opt -> {
                    Choice option = new Choice();
                    option.setMcqOption(opt.getMcqOption());
                    option.setCorrect(opt.getCorrect());
                    option.setQuestion(question);
                    return option;
                }).collect(Collectors.toList());

                question.setOptions(options);
                existingQuestions.add(question);
            }
        }

        quiz.setQuestions(existingQuestions);
        return quizRepository.save(quiz);
    }


    @Override
    public Quiz updateQuiz(Long id, QuizRequest request) {
        return null;
    }

    //@Override
//    public Quiz createOrUpdateQuiz(QuizRequest request) {
//        Quiz quiz = quizRepository.findByName(request.getName()).orElse(null);
//
//        if (quiz == null) {
//            quiz = new Quiz();
//            quiz.setName(request.getName());
//        }
//
//        List<Question> existingQuestions = quiz.getQuestions();
//
//        for (QuizRequest.QuestionRequest qRequest : request.getQuestions()) {
//            // Check if question exists
//            Question existingQuestion = existingQuestions.stream()
//                    .filter(eq -> eq.getQuestionName().equalsIgnoreCase(qRequest.getQuestionName()))
//                    .findFirst()
//                    .orElse(null);
//
//            if (existingQuestion == null) {
//                // Add new question
//                Question newQuestion = new Question();
//                newQuestion.setQuestionName(qRequest.getQuestionName());
//                newQuestion.setQuiz(quiz);
//
//                List<Choice> newOptions = qRequest.getOptions().stream().map(opt -> {
//                    Choice choice = new Choice();
//                    choice.setMcqOption(opt.getMcqOption());
//                    choice.setCorrect(opt.getCorrect());
//                    choice.setQuestion(newQuestion);
//                    return choice;
//                }).collect(Collectors.toList());
//
//                newQuestion.setOptions(newOptions);
//                existingQuestions.add(newQuestion);
//            } else {
//                // Update existing question's options intelligently
//                List<Choice> existingOptions = existingQuestion.getOptions();
//
//                for (QuizRequest.QuestionRequest.OptionRequest incomingOpt : qRequest.getOptions()) {
//                    Choice matched = existingOptions.stream()
//                            .filter(opt -> opt.getMcqOption().equalsIgnoreCase(incomingOpt.getMcqOption()))
//                            .findFirst()
//                            .orElse(null);
//
//                    if (matched == null) {
//                        // New option
//                        Choice newOpt = new Choice();
//                        newOpt.setMcqOption(incomingOpt.getMcqOption());
//                        newOpt.setCorrect(incomingOpt.getCorrect());
//                        newOpt.setQuestion(existingQuestion);
//                        existingOptions.add(newOpt);
//                    } else {
//                        // Update if 'correct' value changed
//                        if (matched.isCorrect() != incomingOpt.getCorrect()) {
//                            matched.setCorrect(incomingOpt.getCorrect());
//                        }
//                        // No need to update mcqOption since match is based on it
//                    }
//                }
//
//
//            }
//        }
//
//        quiz.setQuestions(existingQuestions);
//        return quizRepository.save(quiz);
//    }

    @Override
    @Transactional
    public Quiz createOrUpdateQuiz(QuizRequest request) {
        Quiz quiz = quizRepository.findByName(request.getName()).orElse(null);

        if (quiz == null) {
            quiz = new Quiz();
            quiz.setName(request.getName());
            quiz.setDurationInMinutes(request.getDurationInMinutes());

        }

        if (quiz.getQuestions() == null) {
            quiz.setQuestions(new ArrayList<>());
        }

        List<Question> existingQuestions = quiz.getQuestions();

        for (QuizRequest.QuestionRequest qReq : request.getQuestions()) {
            // Find existing question
            Question existingQuestion = existingQuestions.stream()
                    .filter(q -> q.getQuestionName().equalsIgnoreCase(qReq.getQuestionName()))
                    .findFirst()
                    .orElse(null);

            if (existingQuestion == null) {
                // New Question
                Question newQuestion = new Question();
                newQuestion.setQuestionName(qReq.getQuestionName());
                newQuestion.setDifficulty(qReq.getDifficulty());
                newQuestion.setQuiz(quiz);

                List<Choice> newOptions = qReq.getOptions().stream().map(opt -> {
                    Choice choice = new Choice();
                    choice.setMcqOption(opt.getMcqOption());
                    choice.setCorrect(opt.getCorrect());
                    choice.setQuestion(newQuestion);
                    return choice;
                }).collect(Collectors.toList());

                newQuestion.setOptions(newOptions);
                existingQuestions.add(newQuestion);

            } else {
                // If existing, compare and update options
                List<Choice> existingOptions = existingQuestion.getOptions();
                List<QuizRequest.QuestionRequest.OptionRequest> newOptions = qReq.getOptions();

                // Remove options that are no longer present
                existingOptions.removeIf(existingOpt ->
                        newOptions.stream()
                                .noneMatch(newOpt -> newOpt.getMcqOption().equalsIgnoreCase(existingOpt.getMcqOption()))
                );

                // Add or update existing options
                for (QuizRequest.QuestionRequest.OptionRequest newOpt : newOptions) {
                    Choice match = existingOptions.stream()
                            .filter(opt -> opt.getMcqOption().equalsIgnoreCase(newOpt.getMcqOption()))
                            .findFirst()
                            .orElse(null);

                    if (match != null) {
                        // Update correct flag if changed
                        if (match.isCorrect() != newOpt.getCorrect()) {
                            match.setCorrect(newOpt.getCorrect());
                        }
                    } else {
                        // Add new option
                        Choice choice = new Choice();
                        choice.setMcqOption(newOpt.getMcqOption());
                        choice.setCorrect(newOpt.getCorrect());
                        choice.setQuestion(existingQuestion);
                        existingOptions.add(choice);
                    }
                }

                existingQuestion.setOptions(existingOptions);
            }
        }

        quiz.setQuestions(existingQuestions);
        return quizRepository.save(quiz);
    }

    @Override
    public void deleteQuestionById(List<Long> questionIds) {

        List<Question> questions= (List<Question>) questionRepository.findAllById(questionIds);

        if(questions.isEmpty())
        {
            throw new ResourceNotFoundException("No questions found for the provided IDs");
        }

        questionRepository.deleteAll(questions);


    }


    @Override
    public void deleteQuiz(Long id) {
      Quiz quiz = quizRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Quiz not found with id "+ id));
      quizRepository.delete(quiz);
    }

    @Override
    public List<QuizSummaryDto> getAllQuizzes() {
        List<Quiz> quizzes = (List<Quiz>) quizRepository.findAll();
        return quizzes.stream()
                .map(quiz -> new QuizSummaryDto(quiz.getId(), quiz.getName(),quiz.getDurationInMinutes()))
                .collect(Collectors.toList());
    }

    @Override
    public QuizSummaryDto getQuizById(Long id) {
        Optional<Quiz> quiz=quizRepository.findById(id);
        if (quiz.isPresent()) {
            QuizSummaryDto quizDto = new QuizSummaryDto(quiz.get().getId(), quiz.get().getName(),quiz.get().getDurationInMinutes());
            return quizDto;
        }
        throw new ResourceNotFoundException("Quiz not found with id "+ id);
    }
}
