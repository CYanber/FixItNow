package com.fixitnow.controller;

import com.fixitnow.dto.UserResponse;
import com.fixitnow.exception.ApiExceptions.BadRequestException;
import com.fixitnow.exception.ApiExceptions.NotFoundException;
import com.fixitnow.model.Role;
import com.fixitnow.model.User;
import com.fixitnow.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Role-protected dashboard endpoints. URL-level role rules live in SecurityConfig
 * (/api/customer/** -> CUSTOMER, /api/provider/** -> PROVIDER, /api/admin/** -> ADMIN).
 */
@RestController
@RequestMapping("/api")
public class DashboardController {

    private final UserRepository userRepository;

    public DashboardController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/customer/dashboard")
    public Map<String, Object> customerDashboard(Authentication auth) {
        User user = current(auth);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("user", UserResponse.from(user));
        body.put("greeting", "Welcome, " + user.getFullName() + "!");
        body.put("verifiedProviders", userRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(u -> u.getRole() == Role.PROVIDER && u.isVerified()).count());
        return body;
    }

    @GetMapping("/provider/dashboard")
    public Map<String, Object> providerDashboard(Authentication auth) {
        User user = current(auth);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("user", UserResponse.from(user));
        body.put("greeting", "Welcome, " + user.getFullName() + "!");
        body.put("verified", user.isVerified());
        return body;
    }

    @GetMapping("/admin/dashboard")
    public Map<String, Object> adminDashboard(Authentication auth) {
        User user = current(auth);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("user", UserResponse.from(user));
        body.put("totalUsers", userRepository.count());
        body.put("customers", userRepository.countByRole(Role.CUSTOMER));
        body.put("providers", userRepository.countByRole(Role.PROVIDER));
        body.put("pendingProviders", userRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(u -> u.getRole() == Role.PROVIDER && !u.isVerified()).count());
        return body;
    }

    @GetMapping("/admin/users")
    public List<UserResponse> allUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc().stream().map(UserResponse::from).toList();
    }

    @PatchMapping("/admin/providers/{id}/verify")
    public UserResponse verifyProvider(@PathVariable Long id) {
        User provider = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (provider.getRole() != Role.PROVIDER) {
            throw new BadRequestException("Only provider accounts can be verified");
        }
        provider.setVerified(true);
        return UserResponse.from(userRepository.save(provider));
    }

    private User current(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
