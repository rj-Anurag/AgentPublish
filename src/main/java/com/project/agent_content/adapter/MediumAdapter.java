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

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class MediumAdapter implements PlatformAdapter {

    private static final String API_BASE = "https://api.medium.com/v1";
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Override
    public PlatformType getPlatformType() {
        return PlatformType.MEDIUM;
    }

    @Override
    public PlatformCapabilities getCapabilities() {
        return new PlatformCapabilities(
            true,
            true,
            true,
            true,
            3,
            false,
            false,
            true,
            100,
            0
        );
    }

    @Override
    public boolean validateCredentials(Map<String, String> creds) {
        try {
            String response = restClient.get()
                    .uri(API_BASE + "/me")
                    .header("Authorization", "Bearer " + creds.get("accessToken"))
                    .retrieve()
                    .body(String.class);
            JsonNode json = objectMapper.readTree(response);
            return json.has("data") && json.get("data").has("id");
        } catch (Exception e) {
            log.warn("Medium credential validation failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public AdapterPublishResult publish(Content content, Map<String, String> creds) {
        try {
            String authorId = getAuthorId(creds.get("accessToken"));
            String publicationId = creds.get("publicationId");
            String endpoint = publicationId == null || publicationId.isBlank()
                    ? API_BASE + "/users/" + authorId + "/posts"
                    : API_BASE + "/publications/" + publicationId + "/posts";

            Map<String, Object> payload = new HashMap<>();
            payload.put("title", content.getTitle());
            payload.put("contentFormat", "markdown");
            payload.put("content", "# " + content.getTitle() + "\n\n" + content.getBodyMarkdown());
            payload.put("publishStatus", "public");
            payload.put("notifyFollowers", true);
            payload.put("tags", content.getTagList().stream().limit(3).toList());

            if (content.getCanonicalUrl() != null) {
                payload.put("canonicalUrl", content.getCanonicalUrl());
            }

            String response = restClient.post()
                    .uri(endpoint)
                    .header("Authorization", "Bearer " + creds.get("accessToken"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(objectMapper.writeValueAsString(payload))
                    .retrieve()
                    .body(String.class);

            JsonNode post = objectMapper.readTree(response).get("data");
            return AdapterPublishResult.success(post.get("id").asText(), post.get("url").asText());
        } catch (Exception e) {
            log.error("Medium publish failed for '{}': {}", content.getTitle(), e.getMessage());
            return AdapterPublishResult.failure(e.getMessage());
        }
    }

    private String getAuthorId(String accessToken) throws Exception {
        String response = restClient.get()
                .uri(API_BASE + "/me")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(String.class);
        return objectMapper.readTree(response).at("/data/id").asText();
    }
}
