package com.project.agent_content.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.agent_content.model.dto.AdapterPublishResult;
import com.project.agent_content.model.dto.PlatformCapabilities;
import com.project.agent_content.model.entity.Content;
import com.project.agent_content.model.enums.PlatformType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;

/**
 * Dev.to adapter — the simplest integration.
 *
 * <ul>
 *   <li>Auth: static API key in header</li>
 *   <li>Content: native Markdown</li>
 *   <li>API: REST — {@code POST /api/articles}</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DevtoAdapter implements PlatformAdapter {

    private static final String BASE_URL = "https://dev.to/api";
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Override
    public PlatformType getPlatformType() {
        return PlatformType.DEVTO;
    }

    @Override
    public PlatformCapabilities getCapabilities() {
        return new PlatformCapabilities(
            true,   // supportsMarkdown
            false,  // supportsHtml
            true,   // supportsCanonicalUrl
            true,   // supportsTags
            4,      // maxTags
            true,   // supportsUpdate
            true,   // supportsDelete
            true,   // supportsCoverImage
            0,      // maxTitleLength (no hard limit)
            0       // maxBodyLength (no hard limit)
        );
    }

    @Override
    public boolean validateCredentials(Map<String, String> creds) {
        try {
            String response = restClient.get()
                    .uri(BASE_URL + "/users/me")
                    .header("api-key", creds.get("apiKey"))
                    .retrieve()
                    .body(String.class);
            return response != null;
        } catch (Exception e) {
            log.warn("Dev.to credential validation failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public AdapterPublishResult publish(Content content, Map<String, String> creds) {
        try {
            Map<String, Object> article = new HashMap<>();
            article.put("title", content.getTitle());
            article.put("body_markdown", content.getBodyMarkdown());
            article.put("published", true);
            article.put("tags", content.getTagList().stream().limit(4).toList());

            if (content.getCanonicalUrl() != null) {
                article.put("canonical_url", content.getCanonicalUrl());
            }
            if (content.getCoverImageUrl() != null) {
                article.put("main_image", content.getCoverImageUrl());
            }

            Map<String, Object> payload = Map.of("article", article);
            String body = objectMapper.writeValueAsString(payload);

            String response = restClient.post()
                    .uri(BASE_URL + "/articles")
                    .header("api-key", creds.get("apiKey"))
                    .header("User-Agent", "AgentContent/1.0 (Mozilla/5.0)")
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode json = objectMapper.readTree(response);
            String postId = json.get("id").asText();
            String url = json.get("url").asText();

            log.info("Published to Dev.to: {} → {}", content.getTitle(), url);
            return AdapterPublishResult.success(postId, url);

        } catch (Exception e) {
            log.error("Dev.to publish failed for '{}': {}", content.getTitle(), e.getMessage());
            return AdapterPublishResult.failure(e.getMessage());
        }
    }
}
