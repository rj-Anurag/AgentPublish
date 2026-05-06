package com.project.agent_content.controller;

import com.project.agent_content.model.enums.PlatformType;
import com.project.agent_content.service.CredentialVaultService;
import com.project.agent_content.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/oauth")
@RequiredArgsConstructor
public class PlatformOAuthController {

    private final SecurityUtils securityUtils;
    private final CredentialVaultService vaultService;

    // These should be moved to application.properties
    private final String LINKEDIN_CLIENT_ID = System.getenv("LINKEDIN_CLIENT_ID");
    private final String TWITTER_CLIENT_ID = System.getenv("TWITTER_CLIENT_ID");

    @GetMapping("/connect/linkedin")
    public RedirectView connectLinkedin() {
        String redirectUri = "http://localhost:8080/api/oauth/callback/linkedin";
        String authUrl = String.format(
                "https://www.linkedin.com/oauth/v2/authorization?response_type=code&client_id=%s&redirect_uri=%s&scope=w_member_social",
                LINKEDIN_CLIENT_ID, redirectUri);
        return new RedirectView(authUrl);
    }

    @GetMapping("/callback/linkedin")
    public RedirectView linkedinCallback(@RequestParam String code) {
        // In a real app, you'd exchange the code for an access token here
        // For now, we'll simulate it and store a mock token
        String userId = securityUtils.getCurrentUserId();
        vaultService.storeCredentials(userId, PlatformType.LINKEDIN, 
                Map.of("accessToken", "mock_linkedin_token_" + code), null);
        
        return new RedirectView("http://localhost:5173/platforms?success=true");
    }

    @GetMapping("/connect/twitter")
    public RedirectView connectTwitter() {
        String redirectUri = "http://localhost:8080/api/oauth/callback/twitter";
        // OAuth 2.0 PKCE flow usually preferred for Twitter, but using a simplified version for demo
        String authUrl = String.format(
                "https://twitter.com/i/oauth2/authorize?response_type=code&client_id=%s&redirect_uri=%s&scope=tweet.read%%20tweet.write%%20users.read&state=state&code_challenge=challenge&code_challenge_method=plain",
                TWITTER_CLIENT_ID, redirectUri);
        return new RedirectView(authUrl);
    }

    @GetMapping("/callback/twitter")
    public RedirectView twitterCallback(@RequestParam String code) {
        String userId = securityUtils.getCurrentUserId();
        vaultService.storeCredentials(userId, PlatformType.TWITTER, 
                Map.of("accessToken", "mock_twitter_token_" + code), null);
        
        return new RedirectView("http://localhost:5173/platforms?success=true");
    }
}
