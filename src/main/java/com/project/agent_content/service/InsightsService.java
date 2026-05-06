package com.project.agent_content.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.agent_content.model.dto.AnalyticsResponse;
import com.project.agent_content.model.dto.DashboardResponse;
import com.project.agent_content.model.entity.Content;
import com.project.agent_content.model.enums.PlatformType;
import com.project.agent_content.model.enums.PublishStatus;
import com.project.agent_content.model.entity.PublishRecord;
import com.project.agent_content.repository.ContentRepository;
import com.project.agent_content.repository.PublishRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashSet;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@Service
@Slf4j
@RequiredArgsConstructor
public class InsightsService {

    private static final String DEVTO_BASE_URL = "https://dev.to/api";
    private static final String HASHNODE_GRAPHQL_URL = "https://gql.hashnode.com";
    private static final long EXTERNAL_CACHE_TTL_SECONDS = 300;
    private static final DateTimeFormatter DATE_LABEL_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private final ContentRepository contentRepository;
    private final PublishRecordRepository publishRecordRepository;
    private final CredentialVaultService credentialVaultService;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

        private final Map<String, DevtoCacheEntry> devtoCache = new ConcurrentHashMap<>();
        private final Map<String, HashnodeCacheEntry> hashnodeCache = new ConcurrentHashMap<>();

    @Transactional(readOnly = true)
    public DashboardResponse dashboard(String userId) {
        var records = publishRecordRepository.findByContentUserId(userId);
                Map<PlatformType, Long> counts = platformCounts(records);

        List<DashboardResponse.RecentPost> localRecentPosts = records.stream()
                .sorted(Comparator.comparing(this::activityTimestamp, Comparator.reverseOrder()))
                .limit(10)
                .map(r -> new DashboardResponse.RecentPost(
                        r.getContent() != null && r.getContent().getTitle() != null ? r.getContent().getTitle() : "Untitled",
                        r.getPlatform() != null ? r.getPlatform() : PlatformType.DEVTO,
                        r.getPlatformUrl(),
                        activityTimestamp(r),
                        r.getStatus() != null ? r.getStatus().name() : "UNKNOWN"
                ))
                .toList();

        List<DevtoArticle> devtoArticles = fetchDevtoArticles(userId);
        List<DevtoArticle> externalDevtoArticles = externalOnlyDevtoArticles(records, devtoArticles);
        counts.put(PlatformType.DEVTO, counts.getOrDefault(PlatformType.DEVTO, 0L) + externalDevtoArticles.size());

        List<HashnodeArticle> hashnodeArticles = fetchHashnodeArticles(userId);
        List<HashnodeArticle> externalHashnodeArticles = externalOnlyHashnodeArticles(records, hashnodeArticles);
        counts.put(PlatformType.HASHNODE, counts.getOrDefault(PlatformType.HASHNODE, 0L) + externalHashnodeArticles.size());

        List<DashboardResponse.RecentPost> devtoRecentPosts = externalDevtoArticles.stream()
                .map(article -> new DashboardResponse.RecentPost(
                        article.title(),
                        PlatformType.DEVTO,
                        article.url(),
                        article.publishedAt(),
                        "LIVE"
                ))
                .toList();

        List<DashboardResponse.RecentPost> hashnodeRecentPosts = externalHashnodeArticles.stream()
            .map(article -> new DashboardResponse.RecentPost(
                article.title(),
                PlatformType.HASHNODE,
                article.url(),
                article.publishedAt(),
                "LIVE"
            ))
            .toList();

        List<DashboardResponse.RecentPost> recentPosts = dedupeRecentPosts(
            Stream.concat(
                Stream.concat(localRecentPosts.stream(), devtoRecentPosts.stream()),
                hashnodeRecentPosts.stream()
            )
                .sorted(Comparator.comparing(DashboardResponse.RecentPost::date, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList()
        ).stream().limit(10).toList();

        long localTotalPosts = contentRepository.countByUserId(userId);
        long localPublishedRoutes = records.stream().filter(r -> r.getStatus() == PublishStatus.PUBLISHED).count();
        long localFailedRoutes = records.stream().filter(r -> r.getStatus() == PublishStatus.FAILED).count();

        long externalCount = externalDevtoArticles.size() + externalHashnodeArticles.size();

        return new DashboardResponse(
                localTotalPosts + externalCount,
                localPublishedRoutes + externalCount,
                localFailedRoutes,
                counts,
                recentPosts
        );
    }

    private Instant activityTimestamp(PublishRecord record) {
        return Optional.ofNullable(record.getUpdatedAt())
                .orElse(Optional.ofNullable(record.getPublishedAt())
                        .orElse(Optional.ofNullable(record.getQueuedAt()).orElse(Instant.EPOCH)));
    }

    private List<DashboardResponse.RecentPost> dedupeRecentPosts(List<DashboardResponse.RecentPost> posts) {
        Set<String> seen = new HashSet<>();
        return posts.stream()
                .filter(post -> {
                    String key = Optional.ofNullable(post.url()).orElse("") + "|" + post.platform() + "|" + post.title();
                    return seen.add(key);
                })
                .toList();
    }

    private List<DevtoArticle> fetchDevtoArticles(String userId) {
        DevtoCacheEntry cached = devtoCache.get(userId);
        Instant now = Instant.now();
        if (cached != null && now.isBefore(cached.fetchedAt().plusSeconds(EXTERNAL_CACHE_TTL_SECONDS))) {
            return cached.articles();
        }

        try {
            if (!credentialVaultService.hasCredentials(userId, PlatformType.DEVTO)) {
                devtoCache.remove(userId);
                return List.of();
            }

            String apiKey = credentialVaultService.getCredentials(userId, PlatformType.DEVTO).get("apiKey");
            if (apiKey == null || apiKey.isBlank()) {
                devtoCache.remove(userId);
                return List.of();
            }

            String response = restClient.get()
                    .uri(DEVTO_BASE_URL + "/articles/me/all?per_page=25")
                    .header("api-key", apiKey)
                    .header("User-Agent", "AgentContent/1.0 (Mozilla/5.0)")
                    .retrieve()
                    .body(String.class);

            if (response == null || response.isBlank()) {
                return cached != null ? cached.articles() : List.of();
            }

            JsonNode items = objectMapper.readTree(response);
            if (!items.isArray()) {
                return cached != null ? cached.articles() : List.of();
            }

            List<DevtoArticle> articles = StreamSupport.stream(items.spliterator(), false)
                    .map(item -> new DevtoArticle(
                            item.path("title").asText("Untitled"),
                            item.path("url").asText(null),
                        parseDevtoInstant(item)
                    ))
                    .toList();

            if (articles.isEmpty() && cached != null && !cached.articles().isEmpty()) {
                return cached.articles();
            }

            devtoCache.put(userId, new DevtoCacheEntry(now, articles));
            return articles;
        } catch (Exception e) {
            log.warn("Skipping Dev.to sync for user {}: {}", userId, e.getMessage());
            return cached != null ? cached.articles() : List.of();
        }
    }

    private List<HashnodeArticle> fetchHashnodeArticles(String userId) {
        HashnodeCacheEntry cached = hashnodeCache.get(userId);
        Instant now = Instant.now();
        if (cached != null && now.isBefore(cached.fetchedAt().plusSeconds(EXTERNAL_CACHE_TTL_SECONDS))) {
            return cached.articles();
        }

        try {
            if (!credentialVaultService.hasCredentials(userId, PlatformType.HASHNODE)) {
                hashnodeCache.remove(userId);
                return List.of();
            }

            Map<String, String> creds = credentialVaultService.getCredentials(userId, PlatformType.HASHNODE);
            String apiKey = creds.get("apiKey");
            if (apiKey == null || apiKey.isBlank()) {
                hashnodeCache.remove(userId);
                return List.of();
            }

            String publicationId = creds.get("publicationId");
            String query;
            Map<String, Object> variables;

            if (publicationId != null && !publicationId.isBlank()) {
                query = "query($publicationId: ObjectId!, $first: Int!) { publication(id: $publicationId) { posts(first: $first) { edges { node { title url publishedAt reactionCount responseCount } } } } }";
                variables = Map.of("publicationId", publicationId, "first", 25);
            } else {
                query = "query($page: Int!) { me { posts(page: $page) { edges { node { title url publishedAt reactionCount responseCount } } } } }";
                variables = Map.of("page", 1);
            }

            String payload = objectMapper.writeValueAsString(Map.of("query", query, "variables", variables));

            String response = restClient.post()
                    .uri(HASHNODE_GRAPHQL_URL)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("User-Agent", "AgentContent/1.0 (Mozilla/5.0)")
                    .body(payload)
                    .retrieve()
                    .body(String.class);

            if (response == null || response.isBlank()) {
                return cached != null ? cached.articles() : List.of();
            }

            JsonNode root = objectMapper.readTree(response);
            if (root.has("errors") && cached != null) {
                return cached.articles();
            }

            List<HashnodeArticle> articles = parseHashnodeArticles(root);
            if (articles.isEmpty() && cached != null && !cached.articles().isEmpty()) {
                return cached.articles();
            }

            hashnodeCache.put(userId, new HashnodeCacheEntry(now, articles));
            return articles;
        } catch (Exception e) {
            log.warn("Skipping Hashnode sync for user {}: {}", userId, e.getMessage());
            return cached != null ? cached.articles() : List.of();
        }
    }

    private List<HashnodeArticle> parseHashnodeArticles(JsonNode root) {
        JsonNode edges = root.path("data").path("publication").path("posts").path("edges");
        if (!edges.isArray()) {
            edges = root.path("data").path("me").path("posts").path("edges");
        }
        if (!edges.isArray()) {
            JsonNode nodes = root.path("data").path("publication").path("posts").path("nodes");
            if (nodes.isArray()) {
                edges = nodes;
            }
        }
        if (!edges.isArray()) {
            return List.of();
        }

        return StreamSupport.stream(edges.spliterator(), false)
                .map(edge -> edge.has("node") ? edge.path("node") : edge)
                .map(node -> new HashnodeArticle(
                        node.path("title").asText("Untitled"),
                        node.path("url").asText(null),
                    parseHashnodeInstant(node)
                ))
                .toList();
    }

    private Instant parseHashnodeInstant(JsonNode node) {
        String timestamp = node.path("publishedAt").asText(null);
        if (timestamp == null || timestamp.isBlank()) {
            timestamp = node.path("dateAdded").asText(null);
        }
        if (timestamp == null || timestamp.isBlank()) {
            return null;
        }
        try {
            return Instant.parse(timestamp);
        } catch (Exception e) {
            return null;
        }
    }

    private List<DevtoArticle> externalOnlyDevtoArticles(List<PublishRecord> records, List<DevtoArticle> devtoArticles) {
        Set<String> localUrls = records.stream()
                .filter(r -> r.getPlatform() == PlatformType.DEVTO)
                .map(PublishRecord::getPlatformUrl)
                .filter(url -> url != null && !url.isBlank())
                .collect(Collectors.toSet());

        Set<String> localTitles = records.stream()
                .filter(r -> r.getPlatform() == PlatformType.DEVTO)
                .map(PublishRecord::getContent)
                .filter(content -> content != null && content.getTitle() != null)
                .map(Content::getTitle)
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        return devtoArticles.stream()
                .filter(article -> {
                    String url = article.url();
                    if (url != null && !url.isBlank() && localUrls.contains(url)) {
                        return false;
                    }
                    return !localTitles.contains(article.title().trim().toLowerCase());
                })
                .toList();
    }

    private List<HashnodeArticle> externalOnlyHashnodeArticles(List<PublishRecord> records, List<HashnodeArticle> hashnodeArticles) {
        Set<String> localUrls = records.stream()
                .filter(r -> r.getPlatform() == PlatformType.HASHNODE)
                .map(PublishRecord::getPlatformUrl)
                .filter(url -> url != null && !url.isBlank())
                .collect(Collectors.toSet());

        Set<String> localTitles = records.stream()
                .filter(r -> r.getPlatform() == PlatformType.HASHNODE)
                .map(PublishRecord::getContent)
                .filter(content -> content != null && content.getTitle() != null)
                .map(Content::getTitle)
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        return hashnodeArticles.stream()
                .filter(article -> {
                    String url = article.url();
                    if (url != null && !url.isBlank() && localUrls.contains(url)) {
                        return false;
                    }
                    return !localTitles.contains(article.title().trim().toLowerCase());
                })
                .toList();
    }

    private Instant parseDevtoInstant(JsonNode item) {
        String timestamp = item.path("published_timestamp").asText(null);
        if (timestamp == null || timestamp.isBlank()) {
            timestamp = item.path("published_at").asText(null);
        }
        if (timestamp == null || timestamp.isBlank()) {
            return null;
        }
        try {
            return Instant.parse(timestamp);
        } catch (Exception e) {
            return null;
        }
    }

    private String toDateLabel(Instant instant) {
        return DATE_LABEL_FORMATTER.format(instant.atZone(ZoneId.of("UTC")).toLocalDate());
    }

    public AnalyticsResponse analytics(String userId) {
        var records = publishRecordRepository.findByContentUserId(userId);
        Map<PlatformType, Long> counts = platformCounts(records);
        List<DevtoArticle> devtoArticles = fetchDevtoArticles(userId);
        List<DevtoArticle> externalDevtoArticles = externalOnlyDevtoArticles(records, devtoArticles);
        counts.put(PlatformType.DEVTO, counts.getOrDefault(PlatformType.DEVTO, 0L) + externalDevtoArticles.size());
        List<HashnodeArticle> hashnodeArticles = fetchHashnodeArticles(userId);
        List<HashnodeArticle> externalHashnodeArticles = externalOnlyHashnodeArticles(records, hashnodeArticles);
        counts.put(PlatformType.HASHNODE, counts.getOrDefault(PlatformType.HASHNODE, 0L) + externalHashnodeArticles.size());

        Map<String, Long> postsByDate = new TreeMap<>();

        records.stream()
                .map(record -> Optional.ofNullable(record.getPublishedAt()).orElse(record.getQueuedAt()))
                .filter(instant -> instant != null)
                .forEach(instant -> {
                    String label = toDateLabel(instant);
                    postsByDate.merge(label, 1L, (current, increment) -> current + increment);
                });

        externalDevtoArticles.stream()
                .filter(article -> article.publishedAt() != null)
                .forEach(article -> {
                    String label = toDateLabel(article.publishedAt());
                    postsByDate.merge(label, 1L, (current, increment) -> current + increment);
                });

        externalHashnodeArticles.stream()
                .filter(article -> article.publishedAt() != null)
                .forEach(article -> {
                    String label = toDateLabel(article.publishedAt());
                    postsByDate.merge(label, 1L, (current, increment) -> current + increment);
                });

        List<AnalyticsResponse.TrendPoint> trends = postsByDate.entrySet().stream()
                .map(entry -> new AnalyticsResponse.TrendPoint(
                        entry.getKey(),
                    entry.getValue()
                ))
                .toList();

        long localTotalPosts = contentRepository.countByUserId(userId);
        long externalCount = externalDevtoArticles.size() + externalHashnodeArticles.size();

        return new AnalyticsResponse(
                localTotalPosts + externalCount,
                counts,
                trends
        );
    }

    private Map<PlatformType, Long> platformCounts(List<PublishRecord> records) {
        Map<PlatformType, Long> counts = new EnumMap<>(PlatformType.class);
        for (PlatformType platform : PlatformType.values()) {
            counts.put(platform, 0L);
        }
        records.stream()
                .filter(r -> r.getStatus() == PublishStatus.PUBLISHED)
                .map(PublishRecord::getPlatform)
                .filter(platform -> platform != null)
                .forEach(platform -> counts.merge(platform, 1L, (current, increment) -> current + increment));
        return counts;
    }

    private record DevtoArticle(String title, String url, Instant publishedAt) {}

    private record DevtoCacheEntry(Instant fetchedAt, List<DevtoArticle> articles) {}

    private record HashnodeArticle(String title, String url, Instant publishedAt) {}

    private record HashnodeCacheEntry(Instant fetchedAt, List<HashnodeArticle> articles) {}
}
