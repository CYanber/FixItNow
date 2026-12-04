package com.fixitnow.dto;

import com.fixitnow.model.Role;
import com.fixitnow.model.ServiceType;
import com.fixitnow.model.User;

import java.time.LocalDateTime;
import java.util.List;

public record UserResponse(
        String id,
        String fullName,
        String email,
        String phone,
        Role role,
        boolean verified,
        LocalDateTime createdAt,
        List<ServiceType> services
) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(),
                u.getRole(), u.isVerified(), u.getCreatedAt(), u.getServices());
    }
}
