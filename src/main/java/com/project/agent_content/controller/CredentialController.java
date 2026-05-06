package com.project.agent_content.controller;

import com.project.agent_content.adapter.PlatformAdapter;
import com.project.agent_content.model.dto.CredentialRequest;
import com.project.agent_content.model.enums.PlatformType;
import com.project.agent_content.service.CredentialVaultService;
import com.project.agent_content.service.PlatformRegistryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * REST API for managing platform credentials.
 */
@RestController
@RequestMapping("/api/credentials")
@RequiredArgsConstructor
@Tag(name = "Credentials", description = "Store and validate platform API credentials")
public class CredentialController {

    private final CredentialVaultService vaultService;
    private final PlatformRegistryService registryService;
    private final com.project.agent_content.util.SecurityUtils securityUtils;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Store credentials for a platform",
               description = "Credentials are encrypted with AES-256-GCM before storage. " +
                             "For Dev.to/Hashnode: provide apiKey. " +
                             "For LinkedIn/Twitter: provide accessToken and refreshToken.")
    public Map<String, Object> store(@Valid @RequestBody CredentialRequest request) {
        String userId = securityUtils.getCurrentUserId();
        Map<String, String> credMap = new HashMap<>();

        if (request.apiKey() != null) {
            credMap.put("apiKey", request.apiKey());
        }
        if (request.accessToken() != null) {
            credMap.put("accessToken", request.accessToken());
        }
        if (request.refreshToken() != null) {
            credMap.put("refreshToken", request.refreshToken());
        }
        if (request.publicationId() != null) {
            credMap.put("publicationId", request.publicationId());
        }
        if (request.siteUrl() != null) {
            credMap.put("siteUrl", request.siteUrl());
        }
        if (request.username() != null) {
            credMap.put("username", request.username());
        }
        if (request.webhookUrl() != null) {
            credMap.put("webhookUrl", request.webhookUrl());
        }
        if (request.publicationUrl() != null) {
            credMap.put("publicationUrl", request.publicationUrl());
        }

        Instant expiresAt = null;
        if (request.expiresInSeconds() != null) {
            expiresAt = Instant.now().plusSeconds(request.expiresInSeconds());
        }

        vaultService.storeCredentials(userId, request.platform(), credMap, expiresAt);

        return Map.of(
            "platform", request.platform().getDisplayName(),
            "status", "stored",
            "encrypted", true
        );
    }

    @PostMapping("/validate/{platform}")
    @Operation(summary = "Validate stored credentials for a platform",
               description = "Decrypts credentials and makes a test API call to verify they work.")
    public Map<String, Object> validate(@PathVariable PlatformType platform) {
        String userId = securityUtils.getCurrentUserId();
        if (!vaultService.hasCredentials(userId, platform)) {
            return Map.of("platform", platform.getDisplayName(), "valid", false,
                         "error", "No credentials stored");
        }

        Map<String, String> creds = vaultService.getCredentials(userId, platform);
        PlatformAdapter adapter = registryService.getAdapter(platform);
        boolean valid = adapter.validateCredentials(creds);

        return Map.of(
            "platform", platform.getDisplayName(),
            "valid", valid
        );
    }

    @DeleteMapping("/{platform}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete stored credentials for a platform")
    public void delete(@PathVariable PlatformType platform) {
        String userId = securityUtils.getCurrentUserId();
        vaultService.deleteCredentials(userId, platform);
    }

    @GetMapping("/status")
    @Operation(summary = "Check which platforms have credentials configured")
    public Map<String, Boolean> status() {
        String userId = securityUtils.getCurrentUserId();
        Map<String, Boolean> result = new HashMap<>();
        for (PlatformType platform : PlatformType.values()) {
            result.put(platform.name(), vaultService.hasCredentials(userId, platform));
        }
        return result;
    }
}
