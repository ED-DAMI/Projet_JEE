package org.yolearn.feedback.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yolearn.feedback.dto.request.FeedbackRequest;
import org.yolearn.feedback.dto.request.FeedbackUpdateRequest;
import org.yolearn.feedback.dto.response.FeedbackResponseDto;
import org.yolearn.feedback.dto.response.ResponseDto;
import org.yolearn.feedback.event.FeedbackEventDto;
import org.yolearn.feedback.exception.FeedbackAlreadyRespondedException;
import org.yolearn.feedback.exception.FeedbackNotFoundException;
import org.yolearn.feedback.exception.UnauthorizedException;
import org.yolearn.feedback.model.Feedback;
import org.yolearn.feedback.model.FeedbackResponse;
import org.yolearn.feedback.model.FeedbackStatus;
import org.yolearn.feedback.repository.FeedbackRepository;
import org.yolearn.feedback.security.UserPrincipal;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final WebSocketNotificationService notificationService;

    /**
     * Créer un feedback (Apprenant uniquement)
     */
    @Transactional
    public FeedbackResponseDto createFeedback(FeedbackRequest request, UserPrincipal user) {
        log.info("Création d'un feedback par l'apprenant ID: {} pour la formation ID: {}",
                user.getId(), request.getFormationId());

        // TODO: Vérifier que l'apprenant est inscrit à la formation
        // via un appel GraphQL au PersonnelService si nécessaire

        Feedback feedback = Feedback.builder()
                .formationId(request.getFormationId())
                .apprenantId(user.getId())
                .title(request.getTitle())
                .content(request.getContent())
                .rating(request.getRating())
                .category(request.getCategory())
                .isAnonymous(request.getIsAnonymous())
                .build();

        Feedback saved = feedbackRepository.save(feedback);
        log.info("Feedback créé avec succès, ID: {}", saved.getId());

        // Notification WebSocket
        notifyFeedbackCreated(saved);

        return mapToDto(saved);
    }

    /**
     * Récupérer tous les feedbacks (Admin uniquement)
     */
    @Transactional(readOnly = true)
    public Page<FeedbackResponseDto> getAllFeedbacks(Pageable pageable) {
        log.debug("Récupération de tous les feedbacks (page: {})", pageable.getPageNumber());
        return feedbackRepository.findAll(pageable)
                .map(this::mapToDto);
    }

    /**
     * Récupérer un feedback par ID
     */
    @Transactional(readOnly = true)
    public FeedbackResponseDto getFeedbackById(Long id, UserPrincipal user) {
        log.debug("Récupération du feedback ID: {} par user ID: {}", id, user.getId());

        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new FeedbackNotFoundException(id));

        // Vérifier les permissions
        validateReadPermission(feedback, user);

        return mapToDto(feedback);
    }

    /**
     * Récupérer les feedbacks d'un apprenant
     */
    @Transactional(readOnly = true)
    public Page<FeedbackResponseDto> getFeedbacksByApprenant(Long apprenantId, UserPrincipal user, Pageable pageable) {
        log.debug("Récupération des feedbacks de l'apprenant ID: {}", apprenantId);

        // Apprenant ne peut voir que ses propres feedbacks (sauf Admin)
        if (!user.isAdmin() && !user.getId().equals(apprenantId)) {
            throw new UnauthorizedException("Vous ne pouvez voir que vos propres feedbacks");
        }

        return feedbackRepository.findByApprenantId(apprenantId, pageable)
                .map(this::mapToDto);
    }

    /**
     * Récupérer les feedbacks d'une formation (Instructor + Admin)
     */
    @Transactional(readOnly = true)
    public Page<FeedbackResponseDto> getFeedbacksByFormation(Long formationId, UserPrincipal user, Pageable pageable) {
        log.debug("Récupération des feedbacks de la formation ID: {} par user ID: {}",
                formationId, user.getId());

        // Vérifier les permissions
        if (!user.isInstructor() && !user.isAdmin()) {
            throw new UnauthorizedException("Seuls les instructeurs et admins peuvent voir les feedbacks des formations");
        }

        // TODO: Si instructeur, vérifier qu'il enseigne bien cette formation
        // via un appel GraphQL au FormationService

        return feedbackRepository.findByFormationId(formationId, pageable)
                .map(this::mapToDto);
    }

    /**
     * Récupérer les feedbacks par statut (Admin + Instructor)
     */
    @Transactional(readOnly = true)
    public Page<FeedbackResponseDto> getFeedbacksByStatus(FeedbackStatus status, Pageable pageable) {
        log.debug("Récupération des feedbacks avec statut: {}", status);
        return feedbackRepository.findByStatus(status, pageable)
                .map(this::mapToDto);
    }

    /**
     * Rechercher des feedbacks par mot-clé
     */
    @Transactional(readOnly = true)
    public Page<FeedbackResponseDto> searchFeedbacks(String keyword, Pageable pageable) {
        log.debug("Recherche de feedbacks avec le mot-clé: {}", keyword);
        return feedbackRepository.searchFeedbacks(keyword, pageable)
                .map(this::mapToDto);
    }

    /**
     * Modifier un feedback (Apprenant AVANT réponse OU Admin toujours)
     */
    @Transactional
    public FeedbackResponseDto updateFeedback(Long id, FeedbackUpdateRequest request, UserPrincipal user) {
        log.info("Modification du feedback ID: {} par user ID: {}", id, user.getId());

        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new FeedbackNotFoundException(id));

        // Vérifier les permissions
        if (!user.isAdmin()) {
            // L'apprenant ne peut modifier que son propre feedback
            if (!feedback.getApprenantId().equals(user.getId())) {
                throw new UnauthorizedException("Vous ne pouvez modifier que vos propres feedbacks");
            }

            // L'apprenant ne peut modifier que si aucune réponse n'a été donnée
            if (feedback.hasResponses()) {
                throw new FeedbackAlreadyRespondedException();
            }
        }

        // Mettre à jour les champs (seulement si non null)
        boolean updated = false;

        if (request.getTitle() != null && !request.getTitle().equals(feedback.getTitle())) {
            feedback.setTitle(request.getTitle());
            updated = true;
        }

        if (request.getContent() != null && !request.getContent().equals(feedback.getContent())) {
            feedback.setContent(request.getContent());
            updated = true;
        }

        if (request.getRating() != null && !request.getRating().equals(feedback.getRating())) {
            feedback.setRating(request.getRating());
            updated = true;
        }

        if (!updated) {
            log.debug("Aucune modification détectée pour le feedback ID: {}", id);
            return mapToDto(feedback);
        }

        Feedback savedFeedback = feedbackRepository.save(feedback);
        log.info("Feedback ID: {} modifié avec succès", id);

        // Notification WebSocket
        notifyFeedbackUpdated(savedFeedback);

        return mapToDto(savedFeedback);
    }

    /**
     * Supprimer un feedback (Apprenant AVANT réponse OU Admin toujours)
     */
    @Transactional
    public void deleteFeedback(Long id, UserPrincipal user) {
        log.info("Suppression du feedback ID: {} par user ID: {}", id, user.getId());

        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new FeedbackNotFoundException(id));

        // Vérifier les permissions
        if (!user.isAdmin()) {
            // L'apprenant ne peut supprimer que son propre feedback
            if (!feedback.getApprenantId().equals(user.getId())) {
                throw new UnauthorizedException("Vous ne pouvez supprimer que vos propres feedbacks");
            }

            // L'apprenant ne peut supprimer que si aucune réponse n'a été donnée
            if (feedback.hasResponses()) {
                throw new FeedbackAlreadyRespondedException(
                        "Impossible de supprimer un feedback ayant reçu des réponses"
                );
            }
        }

        feedbackRepository.delete(feedback);
        log.info("Feedback ID: {} supprimé avec succès", id);

        // Notification WebSocket
        notifyFeedbackDeleted(feedback);
    }

    /**
     * Compter les feedbacks en attente pour une formation
     */
    @Transactional(readOnly = true)
    public Long countPendingFeedbacksByFormation(Long formationId) {
        return feedbackRepository.countByFormationIdAndStatus(formationId, FeedbackStatus.PENDING);
    }

    // ========== MÉTHODES PRIVÉES ==========

    /**
     * Vérifier les permissions de lecture
     */
    private void validateReadPermission(Feedback feedback, UserPrincipal user) {
        if (user.isAdmin()) {
            return; // Admin peut tout voir
        }

        if (user.isInstructor()) {
            // TODO: Vérifier que l'instructeur enseigne cette formation
            return;
        }

        if (user.isApprenant() && feedback.getApprenantId().equals(user.getId())) {
            return; // Apprenant peut voir ses propres feedbacks
        }

        throw new UnauthorizedException("Vous n'avez pas accès à ce feedback");
    }

    /**
     * Mapper Feedback → FeedbackResponseDto
     */
    private FeedbackResponseDto mapToDto(Feedback feedback) {
        List<ResponseDto> responseDtos = feedback.getResponses().stream()
                .filter(r -> !r.getIsDeleted())
                .map(this::mapResponseToDto)
                .collect(Collectors.toList());

        return FeedbackResponseDto.builder()
                .id(feedback.getId())
                .formationId(feedback.getFormationId())
                .apprenantId(feedback.getApprenantId())
                .title(feedback.getTitle())
                .content(feedback.getContent())
                .rating(feedback.getRating())
                .status(feedback.getStatus())
                .category(feedback.getCategory())
                .isAnonymous(feedback.getIsAnonymous())
                .responsesCount(responseDtos.size())
                .responses(responseDtos)
                .createdAt(feedback.getCreatedAt())
                .updatedAt(feedback.getUpdatedAt())
                .build();
    }

    /**
     * Mapper FeedbackResponse → ResponseDto
     */
    private ResponseDto mapResponseToDto(FeedbackResponse response) {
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

    private void notifyFeedbackCreated(Feedback feedback) {
        FeedbackEventDto event = FeedbackEventDto.builder()
                .eventType(FeedbackEventDto.EventType.FEEDBACK_CREATED)
                .feedbackId(feedback.getId())
                .formationId(feedback.getFormationId())
                .apprenantId(feedback.getApprenantId())
                .title(feedback.getTitle())
                .message("Nouveau feedback créé")
                .timestamp(LocalDateTime.now())
                .build();

        notificationService.notifyFormation(feedback.getFormationId(), event);
        notificationService.notifyAllInstructors(event);
    }

    private void notifyFeedbackUpdated(Feedback feedback) {
        FeedbackEventDto event = FeedbackEventDto.builder()
                .eventType(FeedbackEventDto.EventType.FEEDBACK_UPDATED)
                .feedbackId(feedback.getId())
                .formationId(feedback.getFormationId())
                .apprenantId(feedback.getApprenantId())
                .title(feedback.getTitle())
                .message("Feedback modifié")
                .timestamp(LocalDateTime.now())
                .build();

        notificationService.notifyFeedback(feedback.getId(), event);
        notificationService.notifyFormation(feedback.getFormationId(), event);
    }

    private void notifyFeedbackDeleted(Feedback feedback) {
        FeedbackEventDto event = FeedbackEventDto.builder()
                .eventType(FeedbackEventDto.EventType.FEEDBACK_DELETED)
                .feedbackId(feedback.getId())
                .formationId(feedback.getFormationId())
                .apprenantId(feedback.getApprenantId())
                .title(feedback.getTitle())
                .message("Feedback supprimé")
                .timestamp(LocalDateTime.now())
                .build();

        notificationService.notifyFormation(feedback.getFormationId(), event);
    }
}