package com.JwtCode.Repository;

import com.JwtCode.entities.Quiz;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QuizRepository extends CrudRepository<Quiz,Long> {

 Optional<Quiz> findByName(String quizName);

}
