package com.JwtCode.Repository;

import com.JwtCode.entities.AuthUser;
import com.JwtCode.entities.QuizAttempt;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizAttemptRepository extends CrudRepository<QuizAttempt,Long> {

    // Finds all quiz attempts by a specific user's ID
    List<QuizAttempt> findByUserId(int userId);
}
