package com.personal.project.aiassistant.controllers;

import com.personal.project.aiassistant.dto.requests.ChatRequest;
import com.personal.project.aiassistant.services.ChatService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@Validated
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    @Autowired
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/ask")
    public ResponseEntity<String> ask(@Valid @RequestBody ChatRequest request) {
            String response = chatService.chat(request.message());
            return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/ask-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<Flux<String>> askStream(@Valid @RequestBody ChatRequest request) {
        Flux<String> response = chatService.chatStream(request.message());
        return ResponseEntity.ok(response);
    }
}