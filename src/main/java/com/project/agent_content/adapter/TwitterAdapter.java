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
 * X (Twitter) adapter — OAuth 2.0 with PKCE, API v2.
 *
 * <ul>
 *   <li>Auth: OAuth 2.0 Bearer token</li>
 *   <li>Content: plain text, 280 chars max</li>
 *   <li>API: REST v2 — {@code POST https://api.x.com/2/tweets}</li>
 *   <li>Pricing: Pay-per-use (no free tier)</li>
 * </ul>
 *
 * <p>The adapter composes a tweet from the content title + excerpt +
 * canonical URL, truncated to fit the 280-char limit.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TwitterAdapter implements PlatformAdapter {

    private static final String TWEETS_URL = "https://api.x.com/2/tweets";
    private static final int MAX_TWEET_LENGTH = 280;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Override
    public PlatformType getPlatformType() {
        return PlatformType.TWITTER;
    }

    @Override
    public PlatformCapabilities getCapabilities() {
        return new PlatformCapabilities(
            false,  // supportsMarkdown
            false,  // supportsHtml
            false,  // supportsCanonicalUrl
            false,  // supportsTags (hashtags in text)
            0,      // maxTags
            false,  // supportsUpdate
            true,   // supportsDelete
            false,  // supportsCoverImage
            0,      // maxTitleLength
            280     // maxBodyLength
        );
    }

    @Override
    public boolean validateCredentials(Map<String, String> creds) {
        try {
            String response = restClient.get()
                    .uri("https://api.x.com/2/users/me")
                    .header("Authorization", "Bearer " + creds.get("accessToken"))
                    .retrieve()
                    .body(String.class);

            JsonNode json = objectMapper.readTree(response);
            return json.has("data");
        } catch (Exception e) {
            log.warn("Twitter/X credential validation failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public AdapterPublishResult publish(Content content, Map<String, String> creds) {
        try {
            String tweetText = composeTweet(content);

            String payload = objectMapper.writeValueAsString(Map.of("text", tweetText));

            String response = restClient.post()
                    .uri(TWEETS_URL)
                    .header("Authorization", "Bearer " + creds.get("accessToken"))
                    .body(payload)
                    .retrieve()
                    .body(String.class);

            JsonNode json = objectMapper.readTree(response);
            JsonNode data = json.get("data");
            String tweetId = data.get("id").asText();
            // Construct tweet URL (X doesn't return it directly)
            String url = "https://x.com/i/status/" + tweetId;

            log.info("Published to X/Twitter: {} → {}", content.getTitle(), url);
            return AdapterPublishResult.success(tweetId, url);

        } catch (Exception e) {
            log.error("Twitter/X publish failed for '{}': {}", content.getTitle(), e.getMessage());
            return AdapterPublishResult.failure(e.getMessage());
        }
    }

    /**
     * Compose a tweet that fits within 280 chars.
     * Format: "Title\n\nExcerpt...\n\ncanonical_url"
     * URLs count as 23 chars (t.co shortening).
     */
    private String composeTweet(Content content) {
        String url = content.getCanonicalUrl() != null ? content.getCanonicalUrl() : "";
        int urlChars = url.isEmpty() ? 0 : 24; // t.co counts as 23 + newline

        String title = content.getTitle();
        String excerpt = content.getExcerpt() != null ? content.getExcerpt() : "";

        // Budget: 280 - urlChars - separators
        int budget = MAX_TWEET_LENGTH - urlChars - 4; // 4 for "\n\n" separators

        StringBuilder tweet = new StringBuilder();

        if (title.length() > budget) {
            tweet.append(title, 0, budget - 1).append("…");
        } else {
            tweet.append(title);
            int remaining = budget - title.length();
            if (!excerpt.isEmpty() && remaining > 20) {
                tweet.append("\n\n");
                if (excerpt.length() > remaining - 2) {
                    tweet.append(excerpt, 0, remaining - 3).append("…");
                } else {
                    tweet.append(excerpt);
                }
            }
        }

        if (!url.isEmpty()) {
            tweet.append("\n\n").append(url);
        }

        return tweet.toString();
    }
}
