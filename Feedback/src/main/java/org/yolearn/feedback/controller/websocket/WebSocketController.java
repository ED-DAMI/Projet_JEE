package org.yolearn.feedback.controller.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.yolearn.feedback.event.FeedbackEventDto;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {

    /**
     * Un utilisateur s'abonne aux notifications d'une formation
     */
    @MessageMapping("/formation/{formationId}/subscribe")
    @SendTo("/topic/formation/{formationId}")
    public FeedbackEventDto subscribeToFormation(
            @DestinationVariable Long formationId,
            SimpMessageHeaderAccessor headerAccessor) {

        log.info("User subscribed to formation {}", formationId);

        return FeedbackEventDto.builder()
                .eventType(FeedbackEventDto.EventType.STATUS_CHANGED)
                .formationId(formationId)
                .message("Connecté aux notifications de la formation " + formationId)
                .timestamp(java.time.LocalDateTime.now())
                .build();
    }

    /**
     * Ping pour maintenir la connexion active
     */
    @MessageMapping("/ping")
    @SendTo("/topic/pong")
    public String ping(@Payload String message) {
        return "pong: " + message;
    }
}
