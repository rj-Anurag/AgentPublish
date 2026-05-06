package com.project.agent_content.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.agent_content.model.entity.User;
import com.project.agent_content.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String picture = oauth2User.getAttribute("picture");
        String login = oauth2User.getAttribute("login");
        if ((name == null || name.isBlank()) && login != null) {
            name = login;
        }

        // GitHub uses different attribute names
        if ((email == null || email.isBlank()) && "github".equals(registrationId)) {
            email = fetchPrimaryGithubEmail(userRequest);
        }
        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException("OAuth provider did not return an email address");
        }
        email = email.trim().toLowerCase();

        Optional<User> userOptional = userRepository.findByEmail(email);
        User user;
        if (userOptional.isPresent()) {
            user = userOptional.get();
            user.setName(name);
            user.setPicture(picture);
        } else {
            user = User.builder()
                    .email(email)
                    .name(name)
                    .picture(picture)
                    .authProvider(registrationId)
                    .build();
        }
        
        userRepository.save(user);
        return oauth2User;
    }

    private String fetchPrimaryGithubEmail(OAuth2UserRequest userRequest) {
        try {
            String response = restClient.get()
                    .uri("https://api.github.com/user/emails")
                    .header("Authorization", "Bearer " + userRequest.getAccessToken().getTokenValue())
                    .retrieve()
                    .body(String.class);
            JsonNode emails = objectMapper.readTree(response);
            for (JsonNode emailNode : emails) {
                if (emailNode.path("primary").asBoolean(false) && emailNode.path("verified").asBoolean(false)) {
                    return emailNode.path("email").asText(null);
                }
            }
        } catch (Exception e) {
            log.warn("Failed to fetch GitHub primary email: {}", e.getMessage());
        }
        return null;
    }
}
