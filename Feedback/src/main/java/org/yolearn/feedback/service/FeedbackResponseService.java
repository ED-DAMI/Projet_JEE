package org.yolearn.feedback.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yolearn.feedback.dto.request.ResponseRequest;
import org.yolearn.feedback.dto.response.ResponseDto;
import org.yolearn.feedback.event.FeedbackEventDto;
import org.yolearn.feedback.exception.FeedbackNotFoundException;
import org.yolearn.feedback.exception.UnauthorizedException;
import org.yolearn.feedback.model.Feedback;
import org.yolearn.feedback.model.FeedbackResponse;
import org.yolearn.feedback.model.FeedbackStatus;
import org.yolearn.feedback.repository.FeedbackRepository;
import org.yolearn.feedback.repository.FeedbackResponseRepository;
import org.yolearn.feedback.security.UserPrincipal;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FeedbackResponseService {

    private final FeedbackRepository feedbackRepository;
    private final FeedbackResponseRepository responseRepository;
    private final WebSocketNotificationService notificationService;

    /**
     * Ajouter une réponse à un feedback (Instructor ou Admin)
     */
    @Transactional
    public ResponseDto addResponse(Long feedbackId, ResponseRequest request, UserPrincipal user) {
        log.info("Ajout d'une réponse au feedback ID: {} par user ID: {}", feedbackId, user.getId());

        // Récupérer le feedback
        Feedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new FeedbackNotFoundException(feedbackId));

        // Vérifier les permissions
        validateResponsePermission(feedback, user, "ajouter une réponse");

        // Créer la réponse
        FeedbackResponse response = FeedbackResponse.builder()
                .feedback(feedback)
                .authorId(user.getId())
                .authorRole(determineAuthorRole(user))
                .content(request.getContent())
                .isDeleted(false)
                .build();

        FeedbackResponse saved = responseRepository.save(response);
        log.info("Réponse créée avec succès, ID: {}", saved.getId());

        // Mettre à jour le statut du feedback
        updateFeedbackStatus(feedback);

        // Notifications WebSocket
        notifyResponseAdded(feedback, saved);

        return mapToDto(saved);
    }

    /**
     * Récupérer toutes les réponses d'un feedback
     */
    @Transactional(readOnly = true)
    public List<ResponseDto> getResponsesByFeedback(Long feedbackId, UserPrincipal user) {
        log.debug("Récupération des réponses du feedback ID: {}", feedbackId);

        // Vérifier que le feedback existe
        Feedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new FeedbackNotFoundException(feedbackId));

        // Vérifier les permissions de lecture
        validateReadPermissionForFeedback(feedback, user);

        return responseRepository.findByFeedbackIdAndIsDeletedFalse(feedbackId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * Modifier une réponse (Auteur OU Admin)
     */
    @Transactional
    public ResponseDto updateResponse(Long responseId, ResponseRequest request, UserPrincipal user) {
        log.info("Modification de la réponse ID: {} par user ID: {}", responseId, user.getId());

        FeedbackResponse response = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Réponse non trouvée avec l'ID: " + responseId));

        // Vérifier que la réponse n'est pas supprimée
        if (response.getIsDeleted()) {
            throw new RuntimeException("Cette réponse a été supprimée");
        }

        // Vérifier les permissions
        if (!user.isAdmin() && !response.getAuthorId().equals(user.getId())) {
            throw new UnauthorizedException("Vous ne pouvez modifier que vos propres réponses");
        }

        // Mettre à jour le contenu
        if (request.getContent() != null && !request.getContent().equals(response.getContent())) {
            response.setContent(request.getContent());
            FeedbackResponse updated = responseRepository.save(response);
            log.info("Réponse ID: {} modifiée avec succès", responseId);

            // Notification WebSocket
            notifyResponseUpdated(response.getFeedback(), updated);

            return mapToDto(updated);
        }

        log.debug("Aucune modification détectée pour la réponse ID: {}", responseId);
        return mapToDto(response);
    }

    /**
     * Supprimer une réponse (Soft delete) (Auteur OU Admin)
     */
    @Transactional
    public void deleteResponse(Long responseId, UserPrincipal user) {
        log.info("Suppression de la réponse ID: {} par user ID: {}", responseId, user.getId());

        FeedbackResponse response = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Réponse non trouvée avec l'ID: " + responseId));

        // Vérifier que la réponse n'est pas déjà supprimée
        if (response.getIsDeleted()) {
            throw new RuntimeException("Cette réponse est déjà supprimée");
        }

        // Vérifier les permissions
        if (!user.isAdmin() && !response.getAuthorId().equals(user.getId())) {
            throw new UnauthorizedException("Vous ne pouvez supprimer que vos propres réponses");
        }

        // Soft delete
        response.setIsDeleted(true);
        responseRepository.save(response);
        log.info("Réponse ID: {} supprimée avec succès (soft delete)", responseId);

        // Notification WebSocket
        notifyResponseDeleted(response.getFeedback(), response);

        // Mettre à jour le statut du feedback si nécessaire
        updateFeedbackStatusAfterDeletion(response.getFeedback());
    }

    /**
     * Compter les réponses non supprimées d'un feedback
     */
    @Transactional(readOnly = true)
    public Long countResponsesByFeedback(Long feedbackId) {
        return responseRepository.countByFeedbackIdAndIsDeletedFalse(feedbackId);
    }

    /**
     * Récupérer les réponses d'un auteur
     */
    @Transactional(readOnly = true)
    public List<ResponseDto> getResponsesByAuthor(Long authorId, UserPrincipal user) {
        log.debug("Récupération des réponses de l'auteur ID: {}", authorId);

        // Vérifier les permissions
        if (!user.isAdmin() && !user.getId().equals(authorId)) {
            throw new UnauthorizedException("Vous ne pouvez voir que vos propres réponses");
        }

        return responseRepository.findByAuthorIdAndIsDeletedFalse(authorId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // ========== MÉTHODES PRIVÉES ==========

    /**
     * Valider les permissions pour ajouter/modifier une réponse
     */
    private void validateResponsePermission(Feedback feedback, UserPrincipal user, String action) {
        if (user.isAdmin()) {
            return; // Admin peut tout faire
        }

        if (!user.isInstructor()) {
            throw new UnauthorizedException("Seuls les instructeurs et admins peuvent " + action);
        }

        // TODO: Vérifier que l'instructeur enseigne bien cette formation
        // via un appel GraphQL au FormationService
        // Pour l'instant, on autorise tous les instructeurs
    }

    /**
     * Valider les permissions de lecture pour un feedback
     */
    private void validateReadPermissionForFeedback(Feedback feedback, UserPrincipal user) {
        if (user.isAdmin() || user.isInstructor()) {
            return; // Admin et Instructor peuvent voir toutes les réponses
        }

        if (user.isApprenant() && feedback.getApprenantId().equals(user.getId())) {
            return; // Apprenant peut voir les réponses de son feedback
        }

        throw new UnauthorizedException("Vous n'avez pas accès à ces réponses");
    }

    /**
     * Déterminer le rôle de l'auteur pour la réponse
     */
    private String determineAuthorRole(UserPrincipal user) {
        if (user.isAdmin()) {
            return "ADMIN";
        } else if (user.isInstructor()) {
            return "INSTRUCTOR";
        }
        return "UNKNOWN";
    }

    /**
     * Mettre à jour le statut du feedback après ajout de réponse
     */
    private void updateFeedbackStatus(Feedback feedback) {
        if (feedback.getStatus() == FeedbackStatus.PENDING) {
            feedback.setStatus(FeedbackStatus.IN_PROGRESS);
            feedbackRepository.save(feedback);
            log.debug("Statut du feedback ID: {} changé à IN_PROGRESS", feedback.getId());
        }
    }

    /**
     * Mettre à jour le statut du feedback après suppression de réponses
     */
    private void updateFeedbackStatusAfterDeletion(Feedback feedback) {
        Long activeResponsesCount = responseRepository.countByFeedbackIdAndIsDeletedFalse(feedback.getId());

        if (activeResponsesCount == 0 && feedback.getStatus() == FeedbackStatus.IN_PROGRESS) {
            feedback.setStatus(FeedbackStatus.PENDING);
            feedbackRepository.save(feedback);
            log.debug("Statut du feedback ID: {} changé à PENDING (aucune réponse active)", feedback.getId());
        }
    }

    /**
     * Mapper FeedbackResponse → ResponseDto
     */
    private ResponseDto mapToDto(FeedbackResponse response) {
        return ResponseDto.builder()
                .id(response.getId())
                .authorId(response.getAuthorId())
                .authorRole(response.getAuthorRole())
                .content(response.getContent())
                .createdAt(response.getCreatedAt())
                .updatedAt(response.getUpdatedAt())
                .build();
    }

    // ========== NOTIFICATIONS WEBSOCKET ==========

    private void notifyResponseAdded(Feedback feedback, FeedbackResponse response) {
        FeedbackEventDto event = FeedbackEventDto.builder()
                .eventType(FeedbackEventDto.EventType.RESPONSE_ADDED)
                .feedbackId(feedback.getId())
                .formationId(feedback.getFormationId())
                .apprenantId(feedback.getApprenantId())
                .title("Nouvelle réponse à votre feedback")
                .message(response.getContent())
                .timestamp(LocalDateTime.now())
                .build();

        notificationService.notifyFeedback(feedback.getId(), event);
        notificationService.notifyApprenant(feedback.getApprenantId(), event);
        notificationService.notifyFormation(feedback.getFormationId(), event);
    }

    private void notifyResponseUpdated(Feedback feedback, FeedbackResponse response) {
        FeedbackEventDto event = FeedbackEventDto.builder()
                .eventType(FeedbackEventDto.EventType.RESPONSE_UPDATED)
                .feedbackId(feedback.getId())
                .formationId(feedback.getFormationId())
                .apprenantId(feedback.getApprenantId())
                .title("Réponse modifiée")
                .message(response.getContent())
                .timestamp(LocalDateTime.now())
                .build();

        notificationService.notifyFeedback(feedback.getId(), event);
        notificationService.notifyApprenant(feedback.getApprenantId(), event);
    }

    private void notifyResponseDeleted(Feedback feedback, FeedbackResponse response) {
        FeedbackEventDto event = FeedbackEventDto.builder()
                .eventType(FeedbackEventDto.EventType.RESPONSE_DELETED)
                .feedbackId(feedback.getId())
                .formationId(feedback.getFormationId())
                .apprenantId(feedback.getApprenantId())
                .title("Réponse supprimée")
                .message("Une réponse a été supprimée")
                .timestamp(LocalDateTime.now())
                .build();

        notificationService.notifyFeedback(feedback.getId(), event);
        notificationService.notifyApprenant(feedback.getApprenantId(), event);
    }
}