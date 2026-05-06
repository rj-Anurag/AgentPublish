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
 * Hashnode adapter — GraphQL API with Personal Access Token.
 *
 * <ul>
 *   <li>Auth: PAT in Authorization Bearer header</li>
 *   <li>Content: native Markdown</li>
 *   <li>API: GraphQL — {@code POST https://gql.hashnode.com}</li>
 * </ul>
 *
 * <p><strong>Note:</strong> You must set the {@code publicationId} in the
 * credential map. Find it in your Hashnode blog dashboard URL.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HashnodeAdapter implements PlatformAdapter {

    private static final String GRAPHQL_URL = "https://gql.hashnode.com";
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Override
    public PlatformType getPlatformType() {
        return PlatformType.HASHNODE;
    }

    @Override
    public PlatformCapabilities getCapabilities() {
        return new PlatformCapabilities(
            true,   // supportsMarkdown
            false,  // supportsHtml
            true,   // supportsCanonicalUrl
            true,   // supportsTags
            5,      // maxTags
            true,   // supportsUpdate
            true,   // supportsDelete
            true,   // supportsCoverImage
            0,      // maxTitleLength
            0       // maxBodyLength
        );
    }

    @Override
    public boolean validateCredentials(Map<String, String> creds) {
        try {
            String query = """
                {"query":"{ me { id username } }"}
                """;
            String response = restClient.post()
                    .uri(GRAPHQL_URL)
                    .header("Authorization", "Bearer " + creds.get("apiKey"))
                    .body(query.strip())
                    .retrieve()
                    .body(String.class);

            JsonNode json = objectMapper.readTree(response);
            return json.has("data") && json.get("data").has("me");
        } catch (Exception e) {
            log.warn("Hashnode credential validation failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public AdapterPublishResult publish(Content content, Map<String, String> creds) {
        try {
            String publicationId = creds.get("publicationId");
            if (publicationId == null || publicationId.isBlank()) {
                return AdapterPublishResult.failure("publicationId is required in Hashnode credentials");
            }

            // Build the tags array for GraphQL
            StringBuilder tagsArray = new StringBuilder("[");
            var tags = content.getTagList().stream().limit(5).toList();
            for (int i = 0; i < tags.size(); i++) {
                if (i > 0) tagsArray.append(",");
                tagsArray.append("{slug:\"").append(escapeGraphQL(tags.get(i))).append("\",name:\"").append(escapeGraphQL(tags.get(i))).append("\"}");
            }
            tagsArray.append("]");

            String mutation = String.format("""
                {
                  "query": "mutation { publishPost(input: { title: \\"%s\\", contentMarkdown: \\"%s\\", publicationId: \\"%s\\", tags: %s%s%s }) { post { id url } } }"
                }
                """,
                escapeGraphQL(content.getTitle()),
                escapeGraphQL(content.getBodyMarkdown()),
                escapeGraphQL(publicationId),
                tagsArray,
                content.getCanonicalUrl() != null
                    ? String.format(", originalArticleURL: \\\"%s\\\"", escapeGraphQL(content.getCanonicalUrl()))
                    : "",
                content.getCoverImageUrl() != null
                    ? String.format(", coverImageOptions: { coverImageURL: \\\"%s\\\" }", escapeGraphQL(content.getCoverImageUrl()))
                    : ""
            );

            String response = restClient.post()
                    .uri(GRAPHQL_URL)
                    .header("Authorization", "Bearer " + creds.get("apiKey"))
                    .body(mutation.strip())
                    .retrieve()
                    .body(String.class);

            JsonNode json = objectMapper.readTree(response);

            if (json.has("errors")) {
                String error = json.get("errors").get(0).get("message").asText();
                return AdapterPublishResult.failure(error);
            }

            JsonNode post = json.at("/data/publishPost/post");
            String postId = post.get("id").asText();
            String url = post.get("url").asText();

            log.info("Published to Hashnode: {} → {}", content.getTitle(), url);
            return AdapterPublishResult.success(postId, url);

        } catch (Exception e) {
            log.error("Hashnode publish failed for '{}': {}", content.getTitle(), e.getMessage());
            return AdapterPublishResult.failure(e.getMessage());
        }
    }

    private String escapeGraphQL(String input) {
        if (input == null) return "";
        return input
                .replace("\\", "\\\\\\\\")
                .replace("\"", "\\\\\\\"")
                .replace("\n", "\\\\n")
                .replace("\r", "");
    }
}
