package com.project.agent_content.model.dto;

import com.project.agent_content.model.enums.PlatformType;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record DashboardResponse(
    long totalPosts,
    long successfulPublishes,
    long failedPublishes,
    Map<PlatformType, Long> platformPostCounts,
    List<RecentPost> recentPosts
) {
    public record RecentPost(
        String title,
        PlatformType platform,
        String url,
        Instant date,
        String status
    ) {}
}
