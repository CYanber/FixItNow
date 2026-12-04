package com.fixitnow.dto;

import com.fixitnow.model.Role;
import com.fixitnow.model.User;

import java.time.LocalDateTime;

public record UserResponse(
        String id,
        String fullName,
        String email,
        String phone,
        Role role,
        boolean verified,
        LocalDateTime createdAt
) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(),
                u.getRole(), u.isVerified(), u.getCreatedAt());
    }
}
