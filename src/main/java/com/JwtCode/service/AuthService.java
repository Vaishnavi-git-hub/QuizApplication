package com.JwtCode.service;

import com.JwtCode.Repository.AuthUserRepository;
import com.JwtCode.controllers.AuthController;
import com.JwtCode.entities.AuthUser;
import com.JwtCode.exceptions.ResourceNotFoundException;
import com.JwtCode.exceptions.UserAlreadyExistsException;
import com.JwtCode.models.JwtRequest;
import com.JwtCode.util.EmailUtil;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthUserRepository authUserRepository;

    @Autowired
    private EmailUtil emailUtil;

    private Logger logger = LoggerFactory.getLogger(AuthController.class);


    public String register(JwtRequest jwtRequest) {

        Optional<AuthUser> user=authUserRepository.findByEmail(jwtRequest.getEmail());
        if(user.isPresent()) {
            throw new UserAlreadyExistsException("User already exists");
        }
        AuthUser authUser = AuthUser.builder()
                .email(jwtRequest.getEmail())
                .password(passwordEncoder.encode(jwtRequest.getPassword()))
                .role("ROLE_USER")
                .build();

        authUserRepository.save(authUser);

        return "User registered successfully";
    }

    public String registerAdmin(JwtRequest jwtrequest) {

        Optional<AuthUser> user=authUserRepository.findByEmail(jwtrequest.getEmail());
        if(user.isPresent()) {
            throw new UserAlreadyExistsException("User already exists");
        }
        AuthUser admin = AuthUser.builder()
                .email(jwtrequest.getEmail())
                .password(passwordEncoder.encode(jwtrequest.getPassword()))
                .role("ROLE_ADMIN")
                .build();

        authUserRepository.save(admin);
        return "Admin registered successfully";
    }

    public String forgotPassword(String email)
    {
          String normalizedEmail = email.trim().toLowerCase(); // Normalize input
       logger.info("normalizedEmail={}",normalizedEmail);

        AuthUser user = authUserRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        logger.info("User found: {}", user);  // This logs all fields if @ToString is used
        try {
            emailUtil.sendSetPasswordEmail(email);
        }
        catch (MessagingException e) {
            throw new RuntimeException("Unable to send set password email please try again");
        }

        return "Please check your email to set new password to your account";

    }

    public String setPassword(String email,String newPassword)
    {
        AuthUser user = authUserRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        authUserRepository.save(user);
        return "New password set successfully login with new password";
    }
}
