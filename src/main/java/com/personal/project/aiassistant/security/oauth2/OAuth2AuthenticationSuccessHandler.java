package com.personal.project.aiassistant.security.oauth2;

import com.personal.project.aiassistant.enums.Role;
import com.personal.project.aiassistant.models.User;
import com.personal.project.aiassistant.repositories.UserRepository;
import com.personal.project.aiassistant.security.jwt.JwtUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Component
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Autowired
    public OAuth2AuthenticationSuccessHandler(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                     Authentication authentication) throws IOException, ServletException {
        
        try {
            if (authentication instanceof OAuth2AuthenticationToken) {
                OAuth2AuthenticationToken oauth2Token = (OAuth2AuthenticationToken) authentication;
                OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
                
                String provider = oauth2Token.getAuthorizedClientRegistrationId();
                User user = processOAuth2User(oauth2User, provider);
                
                // Generate JWT token
                String token = jwtUtil.generateToken(user.getEmail());
                
                // For now, redirect to a success page with the token
                // Later, you can change this to redirect to your frontend
                String redirectUrl = UriComponentsBuilder
                        .fromUriString("/oauth-success")
                        .queryParam("token", token)
                        .queryParam("user", user.getEmail())
                        .queryParam("provider", provider)
                        .build()
                        .toUriString();
                
                getRedirectStrategy().sendRedirect(request, response, redirectUrl);
            } else {
                super.onAuthenticationSuccess(request, response, authentication);
            }
        } catch (Exception e) {
            // Log the error for debugging
            System.err.println("OAuth2 authentication error: " + e.getMessage());
            e.printStackTrace();
            
            // Redirect to error page instead of throwing exception
            String errorUrl = UriComponentsBuilder
                    .fromUriString("/oauth-error")
                    .queryParam("error", "authentication_failed")
                    .queryParam("description", e.getMessage())
                    .build()
                    .toUriString();
            
            getRedirectStrategy().sendRedirect(request, response, errorUrl);
        }
    }

    private User processOAuth2User(OAuth2User oauth2User, String provider) {
        String email = getEmailFromOAuth2User(oauth2User, provider);
        String name = getNameFromOAuth2User(oauth2User, provider);
        
        // Check if user already exists
        Optional<User> existingUser = userRepository.findUserByEmail(email);
        
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            // Update last login time if needed
            return user;
        } else {
            // Create new user
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setUsername(name != null ? name : email.split("@")[0]);
            newUser.setRole(Role.USER);
            // Set a random password for OAuth2 users (they won't use it)
            newUser.setPassword("OAUTH2_USER_" + System.currentTimeMillis());
            // Set creation time
            newUser.setCreatedAt(LocalDateTime.now());
            
            return userRepository.save(newUser);
        }
    }

    private String getEmailFromOAuth2User(OAuth2User oauth2User, String provider) {
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        if ("google".equals(provider)) {
            return (String) attributes.get("email");
        } else if ("github".equals(provider)) {
            // GitHub might not always provide email in attributes
            String email = (String) attributes.get("email");
            if (email == null) {
                // Try to get from user details or use username + @github.com
                String username = (String) attributes.get("login");
                return username + "@github.com";
            }
            return email;
        }
        
        return (String) attributes.get("email");
    }

    private String getNameFromOAuth2User(OAuth2User oauth2User, String provider) {
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        if ("google".equals(provider)) {
            return (String) attributes.get("name");
        } else if ("github".equals(provider)) {
            String name = (String) attributes.get("name");
            if (name == null) {
                return (String) attributes.get("login");
            }
            return name;
        }
        
        return (String) attributes.get("name");
    }
}
