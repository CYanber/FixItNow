
package com.fixitnow.controller;

import com.fixitnow.dto.LoginRequest;
import com.fixitnow.dto.LoginResponse;
import com.fixitnow.dto.RegisterRequest;
import com.fixitnow.dto.UserResponse;
import com.fixitnow.exception.ApiExceptions.NotFoundException;
import com.fixitnow.model.User;
import com.fixitnow.repository.UserRepository;
import com.fixitnow.security.JwtService;
import com.fixitnow.service.AuthService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final String cookieName;
    private final boolean cookieSecure;

    public AuthController(
            AuthService authService,
            JwtService jwtService,
            UserRepository userRepository,
            @Value("${app.cookie.name}") String cookieName,
            @Value("${app.cookie.secure}") boolean cookieSecure) {

        this.authService = authService;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.cookieName = cookieName;
        this.cookieSecure = cookieSecure;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        User user = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UserResponse.from(user));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        User user = authService.authenticate(request);
        String token = jwtService.generateToken(user.getEmail());

        return ResponseEntity.ok()
                .header(
                    HttpHeaders.SET_COOKIE,
                    buildCookie(token, jwtService.getExpiration()).toString()
                )
                .body(LoginResponse.from(user, token));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {

        return ResponseEntity.noContent()
                .header(
                    HttpHeaders.SET_COOKIE,
                    buildCookie("", Duration.ZERO).toString()
                )
                .build();
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new NotFoundException("User not found"));

        return UserResponse.from(user);
    }

    private ResponseCookie buildCookie(String value, Duration maxAge) {

        return ResponseCookie.from(cookieName, value)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge)
                .build();
    }
}
