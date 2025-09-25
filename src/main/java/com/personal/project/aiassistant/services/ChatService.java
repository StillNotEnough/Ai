package com.personal.project.aiassistant.services;

import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class ChatService {

    private final ChatModel chatModel;

    @Autowired
    public ChatService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }
    public String chat(String message){
        ChatResponse response = chatModel.call(new Prompt(List.of(new UserMessage(message))));
        return response.getResult().getOutput().getText();
    }

    public Flux<String> chatStream(String message){
        return chatModel.stream(new Prompt(List.of(new UserMessage(message))))
                .mapNotNull(response -> response.getResult().getOutput().getText());
    }
}