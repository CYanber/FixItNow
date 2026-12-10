package com.fixitnow.controller;

import com.fixitnow.dto.ProfileRequest;
import com.fixitnow.dto.UserResponse;
import com.fixitnow.exception.ApiExceptions.BadRequestException;
import com.fixitnow.exception.ApiExceptions.NotFoundException;
import com.fixitnow.model.Role;
import com.fixitnow.model.User;
import com.fixitnow.repository.UserRepository;
import com.fixitnow.service.ServiceNames;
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
        List<String> services = List.of();
        int rate = 0;
        if (user.getRole() == Role.PROVIDER) {
            if (request.services() != null) {
                services = request.services().stream().filter(Objects::nonNull)
                        .map(ServiceNames::normalize).distinct().toList();
            }
            if (services.stream().anyMatch(s -> !ServiceNames.isValid(s))) {
                throw new BadRequestException("Service names must be 2-30 letters (spaces, & ' - allowed)");
            }
            if (services.size() > ServiceNames.MAX_PER_PROVIDER) {
                throw new BadRequestException("You can offer at most " + ServiceNames.MAX_PER_PROVIDER + " services");
            }
            if (services.isEmpty()) {
                throw new BadRequestException("Select at least one service you offer");
            }
            if (request.rate() == null || request.rate() < 1) {
                throw new BadRequestException("Enter your rate per visit (at least 1 peso)");
            }
            rate = request.rate();
        }
        String fullName = request.fullName().trim();
        String phone = request.phone() == null || request.phone().isBlank() ? null : request.phone().trim();
        userRepository.updateProfile(user.getId(), fullName, phone, services, rate);
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setServices(services);
        user.setRate(rate);
        return UserResponse.from(user);
    }

    private User current(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
