package com.sems.dto;

import com.sems.entity.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.List;

public final class AuthDTOs {
    private AuthDTOs() {}

    public static final String INDIAN_PHONE_REGEX = "^(\\+91[-\\s]?)?[6-9]\\d{9}$";
    public static final String INDIAN_PHONE_MSG =
            "Phone number must be a valid 10-digit Indian mobile number (starting with 6-9)";

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password,
            @NotBlank(message = "Phone number is required")
            @Pattern(regexp = INDIAN_PHONE_REGEX, message = INDIAN_PHONE_MSG)
            String phone
    ) {}

    public record RegisterRequest(
            @NotBlank String fullName,
            @Email @NotBlank String email,
            @NotBlank String password,
            @NotBlank(message = "Phone number is required")
            @Pattern(regexp = INDIAN_PHONE_REGEX, message = INDIAN_PHONE_MSG)
            String phone,
            @NotNull Role role,
            String organizationName,
            List<String> interests
    ) {}

    public record AuthResponse(
            String token,
            Long userId,
            String fullName,
            String email,
            Role role
    ) {}
}
