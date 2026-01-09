package org.example.chatbotservice; // Adapter le package si besoin

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Classe principale pour le microservice Chatbot AI.
 */
// 1. @SpringBootApplication : Point d'entrée standard de l'application Spring Boot.
// 2. @EnableFeignClients : ESSENTIEL pour l'AXE 3. Active la capacité d'utiliser
//    les interfaces Feign pour appeler les autres microservices (Formation, Formateur, etc.).
@EnableFeignClients
@SpringBootApplication
public class ChatbotServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChatbotServiceApplication.class, args);
    }
}