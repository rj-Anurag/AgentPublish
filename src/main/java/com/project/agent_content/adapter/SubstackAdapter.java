package com.project.agent_content.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.agent_content.model.dto.AdapterPublishResult;
import com.project.agent_content.model.dto.PlatformCapabilities;
import com.project.agent_content.model.entity.Content;
import com.project.agent_content.model.enums.PlatformType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class SubstackAdapter implements PlatformAdapter {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Override
    public PlatformType getPlatformType() {
        return PlatformType.SUBSTACK;
    }

    @Override
    public PlatformCapabilities getCapabilities() {
        return new PlatformCapabilities(
            true,
            true,
            true,
            true,
            0,
            false,
            false,
            true,
            0,
            0
        );
    }

    @Override
    public boolean validateCredentials(Map<String, String> creds) {
        String webhookUrl = creds.get("webhookUrl");
        return webhookUrl != null && webhookUrl.startsWith("https://");
    }

    @Override
    public AdapterPublishResult publish(Content content, Map<String, String> creds) {
        String webhookUrl = creds.get("webhookUrl");
        if (webhookUrl == null || webhookUrl.isBlank()) {
            return AdapterPublishResult.failure("Substack requires a webhookUrl bridge because Substack has no stable official public publishing API.");
        }

        try {
            Map<String, Object> payload = Map.of(
                "platform", "SUBSTACK",
                "title", content.getTitle(),
                "bodyMarkdown", content.getBodyMarkdown(),
                "excerpt", content.getExcerpt() == null ? "" : content.getExcerpt(),
                "canonicalUrl", content.getCanonicalUrl() == null ? "" : content.getCanonicalUrl(),
                "publicationUrl", creds.getOrDefault("publicationUrl", ""),
                "sentAt", Instant.now().toString()
            );
            String body = objectMapper.writeValueAsString(payload);

            RestClient.RequestBodySpec request = restClient.post()
                    .uri(webhookUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body);

            String secret = creds.get("apiKey");
            if (secret != null && !secret.isBlank()) {
                request.header("X-Openflux-Signature", hmacSha256(secret, body));
            }

            request.retrieve().toBodilessEntity();
            String url = creds.getOrDefault("publicationUrl", "substack-webhook://handoff");
            return AdapterPublishResult.success("substack-webhook-" + Instant.now().toEpochMilli(), url);
        } catch (Exception e) {
            log.error("Substack webhook handoff failed for '{}': {}", content.getTitle(), e.getMessage());
            return AdapterPublishResult.failure(e.getMessage());
        }
    }

    private String hmacSha256(String secret, String body) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return "sha256=" + HexFormat.of().formatHex(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
    }
}
