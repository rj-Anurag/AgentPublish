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

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class GhostAdapter implements PlatformAdapter {

    private static final String API_VERSION = "v5.0";
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Override
    public PlatformType getPlatformType() {
        return PlatformType.GHOST;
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
                    .uri(apiBase(creds) + "/site/")
                    .header("Authorization", "Ghost " + ghostJwt(creds.get("apiKey")))
                    .retrieve()
                    .body(String.class);
            return response != null && objectMapper.readTree(response).has("site");
        } catch (Exception e) {
            log.warn("Ghost credential validation failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public AdapterPublishResult publish(Content content, Map<String, String> creds) {
        try {
            Map<String, Object> post = Map.of(
                "title", content.getTitle(),
                "mobiledoc", mobiledoc(content),
                "status", "published"
            );
            Map<String, Object> payload = Map.of("posts", new Object[]{post});

            String response = restClient.post()
                    .uri(apiBase(creds) + "/posts/?source=html")
                    .header("Authorization", "Ghost " + ghostJwt(creds.get("apiKey")))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(objectMapper.writeValueAsString(payload))
                    .retrieve()
                    .body(String.class);

            JsonNode created = objectMapper.readTree(response).at("/posts/0");
            return AdapterPublishResult.success(created.get("id").asText(), created.get("url").asText());
        } catch (Exception e) {
            log.error("Ghost publish failed for '{}': {}", content.getTitle(), e.getMessage());
            return AdapterPublishResult.failure(e.getMessage());
        }
    }

    private String apiBase(Map<String, String> creds) {
        String siteUrl = creds.getOrDefault("siteUrl", "").replaceAll("/+$", "");
        return siteUrl + "/ghost/api/admin";
    }

    private String mobiledoc(Content content) throws Exception {
        String html = "<h1>" + escapeHtml(content.getTitle()) + "</h1><pre>" + escapeHtml(content.getBodyMarkdown()) + "</pre>";
        Map<String, Object> card = Map.of("cardName", "html", "html", html);
        Map<String, Object> mobiledoc = Map.of(
            "version", "0.3.1",
            "atoms", new Object[]{},
            "cards", new Object[]{new Object[]{"html", card}},
            "markups", new Object[]{},
            "sections", new Object[]{new Object[]{10, 0}}
        );
        return objectMapper.writeValueAsString(mobiledoc);
    }

    private String ghostJwt(String adminApiKey) throws Exception {
        String[] parts = adminApiKey.split(":");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Ghost Admin API key must be in id:secret format");
        }

        long now = Instant.now().getEpochSecond();
        String header = base64Url(objectMapper.writeValueAsString(Map.of("alg", "HS256", "typ", "JWT", "kid", parts[0])).getBytes(StandardCharsets.UTF_8));
        String payload = base64Url(objectMapper.writeValueAsString(Map.of("iat", now, "exp", now + 300, "aud", "/admin/")).getBytes(StandardCharsets.UTF_8));
        String unsigned = header + "." + payload;

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(HexFormat.of().parseHex(parts[1]), "HmacSHA256"));
        return unsigned + "." + base64Url(mac.doFinal(unsigned.getBytes(StandardCharsets.UTF_8)));
    }

    private String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String escapeHtml(String input) {
        if (input == null) return "";
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
