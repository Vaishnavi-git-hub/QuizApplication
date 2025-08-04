package com.JwtCode.controllers;

import com.JwtCode.Repository.AuthUserRepository;

import com.JwtCode.models.JwtRequest;
import com.JwtCode.models.JwtResponse;
import com.JwtCode.DTO.SetPasswordRequest;
import com.JwtCode.security.JwtHelper;
import com.JwtCode.service.AuthService;
import com.JwtCode.service.CustomUserDetailsService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/auth")
public class AuthController {


    @Autowired
    private AuthenticationManager manager;


    @Autowired
    private JwtHelper helper;

    @Autowired
    private AuthService authservice;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
   private AuthUserRepository authUserRepository;

    @Value("${admin.secret}")
    private String adminSecret;

    private Logger logger = LoggerFactory.getLogger(AuthController.class);

    // Public user registration (role = ROLE_USER)
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody JwtRequest request) {
        String message = authservice.register(request); // Assigns ROLE_USER inside
        return ResponseEntity.ok(message);
    }

    //Admin registration
    @PostMapping("/admin-register")
    public ResponseEntity<String> adminRegistration(@Valid @RequestBody JwtRequest request,@RequestHeader("X-Admin-Secret") String secretKey)
    {
        if (!adminSecret.equals(secretKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid admin secret key.");
        }

        String message=authservice.registerAdmin(request);
        return ResponseEntity.ok(message);
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@RequestBody JwtRequest request) {
        // Explicitly check if user exists
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(request.getEmail());

        // Now authenticate — since user is known to exist
        this.doAuthenticate(userDetails.getUsername(), request.getPassword());

        String token = this.helper.generateToken(userDetails);

        JwtResponse response = JwtResponse.builder()
                .jwtToken(token)
                .username(userDetails.getUsername())
                .build();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    private void doAuthenticate(String email, String password) {
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(email, password);
        manager.authenticate(authentication); // throws BadCredentialsException if wrong password
    }



    @PutMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestParam String email)
    {
        return new ResponseEntity<>(authservice.forgotPassword(email),HttpStatus.OK);

    }

    @PutMapping("/set-password")
    public ResponseEntity<String> setPassword(@Valid @RequestBody SetPasswordRequest request,@RequestParam String email)
    {
        return new ResponseEntity<>(authservice.setPassword(email,request.getNewPassword()),HttpStatus.OK);
    }


}
