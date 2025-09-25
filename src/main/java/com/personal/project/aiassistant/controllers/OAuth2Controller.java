package com.personal.project.aiassistant.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/oauth2")
public class OAuth2Controller {

    private final ClientRegistrationRepository clientRegistrationRepository;

    @Autowired
    public OAuth2Controller(ClientRegistrationRepository clientRegistrationRepository) {
        this.clientRegistrationRepository = clientRegistrationRepository;
    }

    @GetMapping("/login-urls")
    public Map<String, String> getLoginUrls() {
        Map<String, String> loginUrls = new HashMap<>();
        
        // Google OAuth2 login URL
        ClientRegistration googleRegistration = clientRegistrationRepository.findByRegistrationId("google");
        if (googleRegistration != null) {
            String googleAuthUrl = "/oauth2/authorization/google";
            loginUrls.put("google", googleAuthUrl);
        }
        
        // GitHub OAuth2 login URL
        ClientRegistration githubRegistration = clientRegistrationRepository.findByRegistrationId("github");
        if (githubRegistration != null) {
            String githubAuthUrl = "/oauth2/authorization/github";
            loginUrls.put("github", githubAuthUrl);
        }
        
        return loginUrls;
    }

    @GetMapping("/providers")
    public Map<String, Object> getAvailableProviders() {
        Map<String, Object> providers = new HashMap<>();
        
        // Check which OAuth2 providers are configured
        ClientRegistration googleRegistration = clientRegistrationRepository.findByRegistrationId("google");
        ClientRegistration githubRegistration = clientRegistrationRepository.findByRegistrationId("github");
        
        providers.put("google", googleRegistration != null);
        providers.put("github", githubRegistration != null);
        
        return providers;
    }
}

