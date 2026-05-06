package com.project.agent_content.controller;

import com.project.agent_content.model.dto.AnalyticsResponse;
import com.project.agent_content.model.dto.DashboardResponse;
import com.project.agent_content.service.InsightsService;
import com.project.agent_content.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/insights")
@RequiredArgsConstructor
public class InsightsController {

    private final InsightsService insightsService;
    private final SecurityUtils securityUtils;

    @GetMapping("/dashboard")
    public DashboardResponse dashboard() {
        return insightsService.dashboard(securityUtils.getCurrentUserId());
    }

    @GetMapping("/analytics")
    public AnalyticsResponse analytics() {
        return insightsService.analytics(securityUtils.getCurrentUserId());
    }
}
