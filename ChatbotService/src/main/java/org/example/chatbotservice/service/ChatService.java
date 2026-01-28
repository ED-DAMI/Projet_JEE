package org.example.chatbotservice.service;

import org.example.chatbotservice.proxies.FormationProxy;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
//import org.springframework.ai.chat.memory.JdbcChatMemory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final FormationProxy formationProxy;

    public ChatService(ChatClient.Builder chatClientBuilder, FormationProxy formationProxy) {
        this.formationProxy = formationProxy;


        ChatMemory chatMemory = new org.springframework.ai.chat.memory.InMemoryChatMemory();

        this.chatClient = chatClientBuilder
                .defaultAdvisors(new PromptChatMemoryAdvisor(chatMemory))
                .build();
    }

    public String getResponse(String userPrompt, String chatId) {
        String dataFromDb;

        try {
            List<Map<String, Object>> data = formationProxy.getAllFormations();
            dataFromDb = (data != null && !data.isEmpty()) ? data.toString() : "Catalogue vide.";
        } catch (Exception e) {
            dataFromDb = "Catalogue indisponible.";
        }

        final String finalContext = dataFromDb;

        return this.chatClient.prompt()
                .system(s -> s.text("""
                               Tu es l'assistant expert de 'YoLearn'.
                               Aide l'utilisateur à naviguer dans le catalogue.
    
                                HIÉRARCHIE DES DONNÉES :
                                Formations > Cours > Chapitres > Sections.
    
                                CONTEXTE :
                                {data}
    
                                RÈGLES :
                                1. Réponds uniquement à partir du contexte fourni.
                                2. Si l'info manque, propose de contacter le support YoLearn.
                                     """
                        )
                        .param("data", finalContext))

                .advisors(a -> a.param(PromptChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, chatId))
                .user(userPrompt)
                .call()
                .content();
    }
    public String testOpenIdConnection() {
        try {
            return this.chatClient.prompt()
                    .system("donner un jok (pour faire rire) ")
                    .user("hassan ")
                    .call()
                    .content();
        } catch (Exception e) {
            return "Erreur de connexion OpenID : " + e.getMessage();
        }
    }

}
