package com.sems.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sems.dto.AuthDTOs.*;
import com.sems.entity.Admin;
import com.sems.entity.Attendee;
import com.sems.entity.Organizer;
import com.sems.entity.User;
import com.sems.exception.ResourceNotFoundException;
import com.sems.repository.UserRepository;
import com.sems.security.CustomUserDetailsService;
import com.sems.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
            JwtService jwtService,
            ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
    }

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Email already registered: " + req.email());
        }

        String normalizedPhone = normalizeIndianPhone(req.phone());
        String hash = passwordEncoder.encode(req.password());
        User user = switch (req.role()) {
            case ORGANIZER -> new Organizer(req.fullName(), req.email(), hash, normalizedPhone,
                    req.organizationName() != null ? req.organizationName() : req.fullName());
            case ADMIN -> new Admin(req.fullName(), req.email(), hash, normalizedPhone);
            case ATTENDEE -> new Attendee(req.fullName(), req.email(), hash, normalizedPhone,
                    toJson(req.interests() != null ? req.interests() : List.of()));
        };

        User saved = userRepository.save(user);
        UserDetails details = userDetailsService.loadUserByUsername(saved.getEmail());
        String token = jwtService.generateToken(details, saved.getRole().name());
        return new AuthResponse(token, saved.getId(), saved.getFullName(), saved.getEmail(), saved.getRole());
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "This email is not registered. Please sign up first to login."));

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password()));

        UserDetails details = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(details, user.getRole().name());
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }

    private String normalizeIndianPhone(String rawPhone) {
        String digits = rawPhone.replaceAll("\\D", "");
        if (digits.length() == 12 && digits.startsWith("91")) {
            digits = digits.substring(2);
        }
        return "+91-" + digits;
    }

    private String toJson(List<String> interests) {
        try {
            return objectMapper.writeValueAsString(interests);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }
}
