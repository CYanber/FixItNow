package com.fixitnow.service;

import com.fixitnow.dto.LoginRequest;
import com.fixitnow.dto.RegisterRequest;
import com.fixitnow.exception.ApiExceptions.BadRequestException;
import com.fixitnow.exception.ApiExceptions.ConflictException;
import com.fixitnow.exception.ApiExceptions.InvalidCredentialsException;
import com.fixitnow.model.Role;
import com.fixitnow.model.User;
import com.fixitnow.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(RegisterRequest req) {
        // Admin accounts can never be self-registered.
        if (req.role() == Role.ADMIN) {
            throw new BadRequestException("Only customer or provider accounts can be registered");
        }

        String email = normalize(req.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPhone(req.phone() == null || req.phone().isBlank() ? null : req.phone().trim());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(req.role());
        // Providers wait for admin verification; customers need none.
        user.setVerified(req.role() != Role.PROVIDER);
        return userRepository.create(user);
    }

    public User authenticate(LoginRequest req) {
        User user = userRepository.findByEmail(normalize(req.email()))
                .orElseThrow(InvalidCredentialsException::new);
        if (!user.isEnabled() || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return user;
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
