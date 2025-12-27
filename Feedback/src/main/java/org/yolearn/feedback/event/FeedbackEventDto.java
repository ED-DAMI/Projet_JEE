package org.yolearn.feedback.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackEventDto {

    private EventType eventType;
    private Long feedbackId;
    private Long formationId;
    private Long apprenantId;
    private String title;
    private String message;
    private LocalDateTime timestamp;

    public enum EventType {
        FEEDBACK_CREATED,
        FEEDBACK_UPDATED,
        FEEDBACK_DELETED,
        RESPONSE_ADDED,
        RESPONSE_UPDATED,
        RESPONSE_DELETED,
        STATUS_CHANGED
    }
}