package org.yolearn.feedback.service;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.yolearn.feedback.event.FeedbackEventDto;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Notifier tous les utilisateurs d'une formation
     */
    public void notifyFormation(Long formationId, FeedbackEventDto event) {
        String destination = "/topic/formation/" + formationId;
        messagingTemplate.convertAndSend(destination, event);
        log.info("Event envoyé à {}: {}", destination, event.getEventType());
    }

    /**
     * Notifier un apprenant spécifique
     */
    public void notifyApprenant(Long apprenantId, FeedbackEventDto event) {
        String destination = "/queue/apprenant/" + apprenantId;
        messagingTemplate.convertAndSend(destination, event);
        log.info("Event envoyé à {}: {}", destination, event.getEventType());
    }

    /**
     * Notifier un feedback spécifique (tous les abonnés)
     */
    public void notifyFeedback(Long feedbackId, FeedbackEventDto event) {
        String destination = "/topic/feedback/" + feedbackId;
        messagingTemplate.convertAndSend(destination, event);
        log.info("Event envoyé à {}: {}", destination, event.getEventType());
    }

    /**
     * Broadcast à tous les instructeurs
     */
    public void notifyAllInstructors(FeedbackEventDto event) {
        messagingTemplate.convertAndSend("/topic/instructors", event);
        log.info("Event broadcast aux instructeurs: {}", event.getEventType());
    }
}
