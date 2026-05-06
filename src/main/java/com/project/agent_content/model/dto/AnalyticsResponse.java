package com.project.agent_content.model.dto;

import com.project.agent_content.model.enums.PlatformType;

import java.util.List;
import java.util.Map;

public record AnalyticsResponse(
    long totalPosts,
    Map<PlatformType, Long> platformPostCounts,
    List<TrendPoint> trends
) {
    public record TrendPoint(
        String label,
        long posts
    ) {}
}
