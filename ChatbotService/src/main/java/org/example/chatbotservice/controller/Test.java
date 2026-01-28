package org.example.chatbotservice.controller;

import org.example.chatbotservice.service.ChatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/chat/test")
public class Test {
    private final ChatService chatService;
    public Test(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public String test() {
        return chatService.testOpenIdConnection();
    }
}
