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

import java.util.Map;

/**
 * LinkedIn adapter — OAuth 2.0 with UGC Post API.
 *
 * <ul>
 *   <li>Auth: OAuth 2.0 access token (3-legged flow)</li>
 *   <li>Content: plain text + article link (no Markdown)</li>
 *   <li>API: REST v2 — {@code POST /v2/ugcPosts}</li>
 * </ul>
 *
 * <p>LinkedIn does not support full article bodies — it shares a summary
 * with a link back to your canonical URL. The adapter extracts the excerpt
 * and appends the canonical URL as an article share.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LinkedInAdapter implements PlatformAdapter {

    private static final String API_BASE = "https://api.linkedin.com/v2";
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Override
    public PlatformType getPlatformType() {
        return PlatformType.LINKEDIN;
    }

    @Override
    public PlatformCapabilities getCapabilities() {
        return new PlatformCapabilities(
            false,  // supportsMarkdown
            false,  // supportsHtml
            false,  // supportsCanonicalUrl (shares link instead)
            false,  // supportsTags
            0,      // maxTags
            false,  // supportsUpdate
            true,   // supportsDelete
            false,  // supportsCoverImage
            0,      // maxTitleLength
            3000    // maxBodyLength (post text limit)
        );
    }

    @Override
    public boolean validateCredentials(Map<String, String> creds) {
        try {
            String response = restClient.get()
                    .uri(API_BASE + "/userinfo")
                    .header("Authorization", "Bearer " + creds.get("accessToken"))
                    .retrieve()
                    .body(String.class);

            JsonNode json = objectMapper.readTree(response);
            return json.has("sub");
        } catch (Exception e) {
            log.warn("LinkedIn credential validation failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public AdapterPublishResult publish(Content content, Map<String, String> creds) {
        try {
            // First, get the user's person URN
            String userInfo = restClient.get()
                    .uri(API_BASE + "/userinfo")
                    .header("Authorization", "Bearer " + creds.get("accessToken"))
                    .retrieve()
                    .body(String.class);

            JsonNode userJson = objectMapper.readTree(userInfo);
            String personUrn = "urn:li:person:" + userJson.get("sub").asText();

            // Build the share text: excerpt or first 250 chars of the body
            String shareText = content.getExcerpt() != null
                    ? content.getExcerpt()
                    : content.getBodyMarkdown().substring(0, Math.min(250, content.getBodyMarkdown().length()));

            // Append title
            shareText = content.getTitle() + "\n\n" + shareText;

            // Build the UGC post payload
            String payload;
            if (content.getCanonicalUrl() != null) {
                // Share as an article with link
                payload = objectMapper.writeValueAsString(Map.of(
                    "author", personUrn,
                    "lifecycleState", "PUBLISHED",
                    "specificContent", Map.of(
                        "com.linkedin.ugc.ShareContent", Map.of(
                            "shareCommentary", Map.of("text", shareText),
                            "shareMediaCategory", "ARTICLE",
                            "media", new Map[]{Map.of(
                                "status", "READY",
                                "originalUrl", content.getCanonicalUrl()
                            )}
                        )
                    ),
                    "visibility", Map.of(
                        "com.linkedin.ugc.MemberNetworkVisibility", "PUBLIC"
                    )
                ));
            } else {
                // Text-only post
                payload = objectMapper.writeValueAsString(Map.of(
                    "author", personUrn,
                    "lifecycleState", "PUBLISHED",
                    "specificContent", Map.of(
                        "com.linkedin.ugc.ShareContent", Map.of(
                            "shareCommentary", Map.of("text", shareText),
                            "shareMediaCategory", "NONE"
                        )
                    ),
                    "visibility", Map.of(
                        "com.linkedin.ugc.MemberNetworkVisibility", "PUBLIC"
                    )
                ));
            }

            String response = restClient.post()
                    .uri(API_BASE + "/ugcPosts")
                    .header("Authorization", "Bearer " + creds.get("accessToken"))
                    .header("X-Restli-Protocol-Version", "2.0.0")
                    .body(payload)
                    .retrieve()
                    .body(String.class);

            JsonNode json = objectMapper.readTree(response);
            String postId = json.get("id").asText();
            // LinkedIn doesn't return a direct URL — construct it
            String url = "https://www.linkedin.com/feed/update/" + postId;

            log.info("Published to LinkedIn: {} → {}", content.getTitle(), url);
            return AdapterPublishResult.success(postId, url);

        } catch (Exception e) {
            log.error("LinkedIn publish failed for '{}': {}", content.getTitle(), e.getMessage());
            return AdapterPublishResult.failure(e.getMessage());
        }
    }
}
