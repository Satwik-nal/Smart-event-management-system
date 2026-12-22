package com.sems.dto;

import com.sems.dto.AuthDTOs.LoginRequest;
import com.sems.dto.AuthDTOs.RegisterRequest;
import com.sems.entity.enums.Role;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AuthPhoneValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsValidTenDigitIndianNumbers() {
        assertTrue(validator.validate(new LoginRequest("a@sems.io", "Pass123", "9876543210")).isEmpty());
        assertTrue(validator.validate(new LoginRequest("a@sems.io", "Pass123", "+91-6123456789")).isEmpty());
        assertTrue(validator.validate(new RegisterRequest(
                "Alice", "a@sems.io", "Pass123", "+91 7890123456", Role.ATTENDEE, null, List.of()
        )).isEmpty());
    }

    @Test
    void rejectsNonIndianOrNonTenDigitNumbers() {
        // Starts with 5 (invalid Indian mobile prefix)
        assertFalse(validator.validate(new LoginRequest("a@sems.io", "Pass123", "5876543210")).isEmpty());
        // Less than 10 digits
        assertFalse(validator.validate(new LoginRequest("a@sems.io", "Pass123", "98765")).isEmpty());
        // More than 10 digits
        assertFalse(validator.validate(new LoginRequest("a@sems.io", "Pass123", "98765432101")).isEmpty());
        // Non-Indian country code (+1)
        assertFalse(validator.validate(new LoginRequest("a@sems.io", "Pass123", "+1-9876543210")).isEmpty());
    }
}
