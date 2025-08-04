package com.JwtCode.service;

import com.JwtCode.controllers.AuthController;
import com.JwtCode.entities.AuthUser;
import com.JwtCode.Repository.AuthUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;

import org.springframework.stereotype.Service;

import java.util.Collections;

    @Service
    public class CustomUserDetailsService implements UserDetailsService {

        @Autowired
        private AuthUserRepository repo;

        private Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

        @Override
        public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
            AuthUser user = repo.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            logger.info("User email.... :{}", user.getEmail());

            return new org.springframework.security.core.userdetails.User(
                    user.getEmail(),
                    user.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().toUpperCase()))

                    //This ensures that ROLE_USER or ROLE_ADMIN is assigned correctly to the authenticated principal.
            );
        }
    }

