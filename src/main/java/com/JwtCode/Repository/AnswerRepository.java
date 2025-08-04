package com.JwtCode.Repository;

import com.JwtCode.entities.Answer;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends CrudRepository<Answer,Long> {

    List<Answer> findByQuizAttemptId(Long quizAttemptId);
}
