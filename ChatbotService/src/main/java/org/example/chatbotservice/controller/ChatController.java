package org.example.chatbotservice.controller;

import org.example.chatbotservice.dto.ChatResponse;
import org.example.chatbotservice.service.ChatService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/ask")
    public ChatResponse ask(
            @RequestParam String question,
            @RequestParam(defaultValue = "default-session") String chatId) {

        // On passe le chatId au service pour récupérer l'historique correspondant
        String responseText = chatService.getResponse(question, chatId);
        return new ChatResponse(responseText);
    }
}