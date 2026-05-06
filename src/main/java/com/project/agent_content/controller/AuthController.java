package com.project.agent_content.controller;

import com.project.agent_content.model.dto.AuthResponse;
import com.project.agent_content.model.dto.LoginRequest;
import com.project.agent_content.model.dto.OtpRequest;
import com.project.agent_content.model.dto.OtpVerifyRequest;
import com.project.agent_content.model.dto.ProfileUpdateRequest;
import com.project.agent_content.model.dto.RegisterRequest;
import com.project.agent_content.model.entity.User;
import com.project.agent_content.repository.UserRepository;
import com.project.agent_content.service.JwtService;
import com.project.agent_content.service.OtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    @PostMapping("/otp/request")
    public Map<String, Object> requestOtp(@Valid @RequestBody OtpRequest request) {
        otpService.issueCode(request.email());
        return Map.of(
            "status", "sent",
            "expiresInMinutes", 10
        );
    }

    @PostMapping("/otp/verify")
    public AuthResponse verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        if (!otpService.verifyCode(request.email(), request.code())) {
            throw new RuntimeException("Invalid or expired verification code");
        }

        String email = request.email().trim().toLowerCase();
        User user = userRepository.findByEmail(email).orElseGet(() -> userRepository.save(User.builder()
                .email(email)
                .name(email.substring(0, email.indexOf("@")))
                .authProvider("email_otp")
                .build()));

        String token = jwtService.generateToken(user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .name(user.getName())
                .build();
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .authProvider("local")
                .build();

        userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .name(user.getName())
                .build();
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .name(user.getName())
                .build();
    }

    @GetMapping("/me")
    public Map<String, Object> getCurrentUser() {
        User user = getCurrentUserEntity();

        return toUserResponse(user);
    }

    @PatchMapping("/profile")
    public Map<String, Object> updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        User user = getCurrentUserEntity();

        if (request.name() != null) {
            user.setName(request.name().trim());
        }
        if (request.picture() != null) {
            user.setPicture(request.picture().trim());
        }

        userRepository.save(user);
        return toUserResponse(user);
    }

    @PostMapping("/profile/email/confirm")
    public AuthResponse confirmEmailChange(@Valid @RequestBody OtpVerifyRequest request) {
        User user = getCurrentUserEntity();
        String newEmail = request.email().trim().toLowerCase();

        if (!otpService.verifyCode(newEmail, request.code())) {
            throw new RuntimeException("Invalid or expired verification code");
        }

        userRepository.findByEmail(newEmail)
                .filter(existing -> !existing.getId().equals(user.getId()))
                .ifPresent(existing -> {
                    throw new RuntimeException("Email already exists");
                });

        user.setEmail(newEmail);
        userRepository.save(user);

        String token = jwtService.generateToken(newEmail);
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .name(user.getName())
                .build();
    }

    private User getCurrentUserEntity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Not authenticated");
        }

        Object principal = authentication.getPrincipal();
        String email;

        if (principal instanceof OAuth2User) {
            OAuth2User oauth2User = (OAuth2User) principal;
            email = oauth2User.getAttribute("email");
            if (email == null) {
                email = oauth2User.getAttribute("login") + "@github.com";
            }
        } else if (principal instanceof UserDetails) {
            email = ((UserDetails) principal).getUsername();
        } else if (principal instanceof String) {
            email = (String) principal;
        } else {
            throw new RuntimeException("Unsupported principal: " + principal.getClass().getName());
        }

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private Map<String, Object> toUserResponse(User user) {
        return Map.of(
            "id", user.getId(),
            "email", user.getEmail(),
            "name", user.getName() != null ? user.getName() : "",
            "picture", user.getPicture() != null ? user.getPicture() : ""
        );
    }
}
