package com.project.agent_content.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.agent_content.model.entity.PlatformCredential;
import com.project.agent_content.model.enums.PlatformType;
import com.project.agent_content.repository.PlatformCredentialRepository;
import com.project.agent_content.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Manages platform credentials with AES-256-GCM encryption at rest.
 *
 * <p>Credentials are stored as encrypted JSON blobs in the database.
 * The master key is loaded from the {@code app.vault.master-key} property
 * and should be rotated periodically in production.</p>
 */
@Slf4j
@Service
public class CredentialVaultService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;

    private final PlatformCredentialRepository credentialRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final SecretKeySpec secretKey;

    public CredentialVaultService(
            PlatformCredentialRepository credentialRepository,
            UserRepository userRepository,
            ObjectMapper objectMapper,
            @Value("${app.vault.master-key}") String masterKeyHex) {
        this.credentialRepository = credentialRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
        this.secretKey = new SecretKeySpec(hexToBytes(masterKeyHex), "AES");
    }

    /**
     * Store credentials for a platform (encrypts and persists).
     */
    @Transactional
    public void storeCredentials(String userId, PlatformType platform, Map<String, String> credentials, Instant expiresAt) {
        try {
            String json = objectMapper.writeValueAsString(credentials);
            String encrypted = encrypt(json);

            PlatformCredential entity = credentialRepository.findByUserIdAndPlatform(userId, platform)
                    .orElse(new PlatformCredential());

            entity.setUser(userRepository.getReferenceById(userId));
            entity.setPlatform(platform);
            entity.setCredentialData(encrypted);
            entity.setExpiresAt(expiresAt);
            
            credentialRepository.save(entity);

            log.info("Stored credentials for {} (User: {})", platform.getDisplayName(), userId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to store credentials for " + platform, e);
        }
    }

    /**
     * Retrieve and decrypt credentials for a platform.
     */
    public Map<String, String> getCredentials(String userId, PlatformType platform) {
        PlatformCredential entity = credentialRepository.findByUserIdAndPlatform(userId, platform)
                .orElseThrow(() -> new NoSuchElementException(
                        "No credentials configured for " + platform.getDisplayName()));

        try {
            String json = decrypt(entity.getCredentialData());
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt credentials for " + platform, e);
        }
    }

    /**
     * Check if credentials exist for a platform.
     */
    public boolean hasCredentials(String userId, PlatformType platform) {
        return credentialRepository.existsByUserIdAndPlatform(userId, platform);
    }

    /**
     * Delete credentials for a platform.
     */
    @Transactional
    public void deleteCredentials(String userId, PlatformType platform) {
        credentialRepository.deleteByUserIdAndPlatform(userId, platform);
        log.info("Deleted credentials for {} (User: {})", platform.getDisplayName(), userId);
    }

    // ── Encryption ─────────────────────────────────────────────

    private String encrypt(String plaintext) throws Exception {
        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));

        byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        // Prepend IV to ciphertext and Base64 encode
        byte[] combined = new byte[iv.length + ciphertext.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(ciphertext, 0, combined, iv.length, ciphertext.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    private String decrypt(String encryptedBase64) throws Exception {
        byte[] combined = Base64.getDecoder().decode(encryptedBase64);

        byte[] iv = new byte[GCM_IV_LENGTH];
        byte[] ciphertext = new byte[combined.length - GCM_IV_LENGTH];
        System.arraycopy(combined, 0, iv, 0, GCM_IV_LENGTH);
        System.arraycopy(combined, GCM_IV_LENGTH, ciphertext, 0, ciphertext.length);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));

        byte[] plaintext = cipher.doFinal(ciphertext);
        return new String(plaintext, StandardCharsets.UTF_8);
    }

    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }
}
