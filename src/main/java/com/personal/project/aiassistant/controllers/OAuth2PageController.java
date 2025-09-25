package com.personal.project.aiassistant.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.UUID;

@Controller
public class OAuth2PageController {

    @GetMapping("/oauth-success")
    public String oauthSuccess(@RequestParam(required = false) String token,
                              @RequestParam(required = false) String user,
                              @RequestParam(required = false) String provider,
                              Model model) {
        
        model.addAttribute("token", token != null ? token : "No token received");
        model.addAttribute("user", user != null ? user : "Unknown user");
        model.addAttribute("provider", provider != null ? provider : "Unknown provider");
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("sessionId", "SESS_" + UUID.randomUUID().toString().substring(0, 8));
        
        return "oauth-success";
    }

    @GetMapping("/oauth-error")
    public String oauthError(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String description,
                            Model model) {
        
        model.addAttribute("errorType", error != null ? error : "unknown_error");
        model.addAttribute("errorDescription", description != null ? description : "An unexpected error occurred");
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("sessionId", "SESS_" + UUID.randomUUID().toString().substring(0, 8));
        
        return "oauth-error";
    }
}

