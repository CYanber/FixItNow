package com.fixitnow.dto;

import com.fixitnow.model.Role;
import com.fixitnow.model.User;
import java.time.LocalDateTime;
import java.util.List;

public record LoginResponse(
    String id,
    String fullName,
    String email,
    String phone,
    Role role,
    boolean verified,
    LocalDateTime createdAt,
    List<String> services,
    int rate,
    String token
) {
    public static LoginResponse from(User user, String token) {
        return new LoginResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getPhone(),
            user.getRole(),
            user.isVerified(),
            user.getCreatedAt(),
            user.getServices(),
            user.getRate(),
            token
        );
    }
}
