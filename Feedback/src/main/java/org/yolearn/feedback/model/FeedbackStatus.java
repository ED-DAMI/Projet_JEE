package org.yolearn.feedback.model;

public enum FeedbackStatus {
    PENDING,      // En attente de réponse
    IN_PROGRESS,  // Instructeur a commencé à traiter
    RESOLVED,     // Réponse fournie et clôturé
    CLOSED        // Fermé par admin
}