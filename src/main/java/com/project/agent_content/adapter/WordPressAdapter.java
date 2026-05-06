package com.project.agent_content.adapter;

import com.fasterxml.jackson.databind.JsonNode;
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

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class WordPressAdapter implements PlatformAdapter {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Override
    public PlatformType getPlatformType() {
        return PlatformType.WORDPRESS;
    }

    @Override
    public PlatformCapabilities getCapabilities() {
        return new PlatformCapabilities(
            true,
            true,
            true,
            true,
            0,
            true,
            true,
            true,
            0,
            0
        );
    }

    @Override
    public boolean validateCredentials(Map<String, String> creds) {
        try {
            String response = restClient.get()
                    .uri(apiBase(creds) + "/users/me")
                    .header("Authorization", basicAuth(creds))
                    .retrieve()
                    .body(String.class);
            return response != null && objectMapper.readTree(response).has("id");
        } catch (Exception e) {
            log.warn("WordPress credential validation failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public AdapterPublishResult publish(Content content, Map<String, String> creds) {
        try {
            Map<String, Object> payload = Map.of(
                "title", content.getTitle(),
                "content", content.getBodyMarkdown(),
                "status", "publish",
                "excerpt", content.getExcerpt() == null ? "" : content.getExcerpt()
            );

            String response = restClient.post()
                    .uri(apiBase(creds) + "/posts")
                    .header("Authorization", basicAuth(creds))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(objectMapper.writeValueAsString(payload))
                    .retrieve()
                    .body(String.class);

            JsonNode json = objectMapper.readTree(response);
            return AdapterPublishResult.success(json.get("id").asText(), json.get("link").asText());
        } catch (Exception e) {
            log.error("WordPress publish failed for '{}': {}", content.getTitle(), e.getMessage());
            return AdapterPublishResult.failure(e.getMessage());
        }
    }

    private String apiBase(Map<String, String> creds) {
        String siteUrl = creds.getOrDefault("siteUrl", "").replaceAll("/+$", "");
        return siteUrl + "/wp-json/wp/v2";
    }

    private String basicAuth(Map<String, String> creds) {
        String raw = creds.get("username") + ":" + creds.get("apiKey");
        return "Basic " + Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }
}
