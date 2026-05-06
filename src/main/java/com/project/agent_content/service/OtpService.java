package com.project.agent_content.service;

import com.project.agent_content.model.entity.OtpVerification;
import com.project.agent_content.repository.OtpVerificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.mail.autoconfigure.MailProperties;
import org.springframework.lang.Nullable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpVerificationRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    @Nullable
    private final JavaMailSender mailSender;
    private final MailProperties mailProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.otp.ttl-minutes:10}")
    private long ttlMinutes;

    @Transactional
    public void issueCode(String email) {
        String normalizedEmail = normalize(email);
        String code = String.format("%06d", secureRandom.nextInt(1_000_000));
        otpRepository.save(OtpVerification.builder()
                .email(normalizedEmail)
                .codeHash(passwordEncoder.encode(code))
                .expiresAt(Instant.now().plusSeconds(ttlMinutes * 60))
                .build());

        sendCode(normalizedEmail, code);
    }

    @Transactional
    public boolean verifyCode(String email, String code) {
        String normalizedEmail = normalize(email);
        return otpRepository
                .findTopByEmailAndUsedFalseAndExpiresAtAfterOrderByCreatedAtDesc(normalizedEmail, Instant.now())
                .filter(otp -> passwordEncoder.matches(code, otp.getCodeHash()))
                .map(otp -> {
                    otp.setUsed(true);
                    otpRepository.save(otp);
                    return true;
                })
                .orElse(false);
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }

    private void sendCode(String email, String code) {
        if (mailSender == null || mailProperties.getHost() == null || mailProperties.getHost().isBlank()) {
            log.info("Openflux OTP for {} is {}. It expires in {} minutes.", email, code, ttlMinutes);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Your Openflux verification code");
        message.setText("Your Openflux verification code is " + code + ". It expires in " + ttlMinutes + " minutes.");
        mailSender.send(message);
    }
}
