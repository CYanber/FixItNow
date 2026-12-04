package com.fixitnow.controller;

import com.fixitnow.dto.ProfileRequest;
import com.fixitnow.dto.UserResponse;
import com.fixitnow.exception.ApiExceptions.BadRequestException;
import com.fixitnow.exception.ApiExceptions.NotFoundException;
import com.fixitnow.model.Role;
import com.fixitnow.model.ServiceType;
import com.fixitnow.model.User;
import com.fixitnow.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/** The signed-in user's own profile. Email and role cannot be changed here. */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final UserRepository userRepository;

    public ProfileController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public UserResponse view(Authentication auth) {
        return UserResponse.from(current(auth));
    }

    @PutMapping
    public UserResponse update(Authentication auth, @Valid @RequestBody ProfileRequest request) {
        User user = current(auth);
        List<ServiceType> services = List.of();
        if (user.getRole() == Role.PROVIDER) {
            if (request.services() != null) {
                services = request.services().stream().filter(Objects::nonNull).distinct().toList();
            }
            if (services.isEmpty()) {
                throw new BadRequestException("Select at least one service you offer");
            }
        }
        String fullName = request.fullName().trim();
        String phone = request.phone() == null || request.phone().isBlank() ? null : request.phone().trim();
        userRepository.updateProfile(user.getId(), fullName, phone, services);
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setServices(services);
        return UserResponse.from(user);
    }

    private User current(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
