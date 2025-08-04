package com.JwtCode.Repository;

import com.JwtCode.entities.AuthUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthUserRepository extends JpaRepository<AuthUser, Integer> {

    Optional<AuthUser> findByEmail(String email);
    //Optional<AuthUser> findByEmailIgnoreCase(String email);

    AuthUser findByEmailIgnoreCase(String email);



}

