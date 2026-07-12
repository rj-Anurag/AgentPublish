package com.project.agent_content.config;

import com.project.agent_content.service.JwtService;
import com.project.agent_content.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Value("${app.frontend.base-url:http://localhost:5173}")
    private String frontendBaseUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        
        if (email == null || email.isBlank()) {
            String login = oAuth2User.getAttribute("login");
            if (login != null) {
                email = userRepository.findAll().stream()
                        .filter(u -> login.equals(u.getName()))
                        .map(user -> user.getEmail())
                        .findFirst()
                        .orElse(null);
            }
        }
        if (email == null || email.isBlank()) {
            throw new ServletException("OAuth provider did not return an email address");
        }

        String token = jwtService.generateToken(email.trim().toLowerCase());

        String targetUrl = UriComponentsBuilder.fromUriString(frontendBaseUrl + "/login/callback")
                .queryParam("token", token)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
