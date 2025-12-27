package org.yolearn.feedback.controller.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.yolearn.feedback.dto.request.FeedbackRequest;
import org.yolearn.feedback.dto.request.FeedbackUpdateRequest;
import org.yolearn.feedback.dto.response.FeedbackResponseDto;
import org.yolearn.feedback.security.UserPrincipal;
import org.yolearn.feedback.service.FeedbackService;

@RestController
@RequestMapping("/api/v1/feedbacks")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    /**
     * Créer un feedback (Apprenant uniquement)
     */
    @PostMapping
    @PreAuthorize("hasRole('APPRENANT')")
    public ResponseEntity<FeedbackResponseDto> createFeedback(
            @Valid @RequestBody FeedbackRequest request,
            @AuthenticationPrincipal UserPrincipal user) {

        FeedbackResponseDto response = feedbackService.createFeedback(request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Récupérer tous les feedbacks (Admin uniquement)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<FeedbackResponseDto>> getAllFeedbacks(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(feedbackService.getAllFeedbacks(pageable));
    }

    /**
     * Récupérer un feedback par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponseDto> getFeedbackById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal user) {

        return ResponseEntity.ok(feedbackService.getFeedbackById(id, user));
    }

    /**
     * Récupérer les feedbacks d'un apprenant
     */
    @GetMapping("/apprenant/{apprenantId}")
    public ResponseEntity<Page<FeedbackResponseDto>> getFeedbacksByApprenant(
            @PathVariable Long apprenantId,
            @AuthenticationPrincipal UserPrincipal user,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(feedbackService.getFeedbacksByApprenant(apprenantId, user, pageable));
    }

    /**
     * Récupérer mes feedbacks (Apprenant)
     */
    @GetMapping("/my-feedbacks")
    @PreAuthorize("hasRole('APPRENANT')")
    public ResponseEntity<Page<FeedbackResponseDto>> getMyFeedbacks(
            @AuthenticationPrincipal UserPrincipal user,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(feedbackService.getFeedbacksByApprenant(user.getId(), user, pageable));
    }

    /**
     * Récupérer les feedbacks d'une formation (Instructor ou Admin)
     */
    @GetMapping("/formation/{formationId}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<Page<FeedbackResponseDto>> getFeedbacksByFormation(
            @PathVariable Long formationId,
            @AuthenticationPrincipal UserPrincipal user,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(feedbackService.getFeedbacksByFormation(formationId, user, pageable));
    }

    /**
     * Modifier un feedback
     */
    @PutMapping("/{id}")
    public ResponseEntity<FeedbackResponseDto> updateFeedback(
            @PathVariable Long id,
            @Valid @RequestBody FeedbackUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal user) {

        return ResponseEntity.ok(feedbackService.updateFeedback(id, request, user));
    }

    /**
     * Supprimer un feedback
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeedback(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal user) {

        feedbackService.deleteFeedback(id, user);
        return ResponseEntity.noContent().build();
    }

    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Feedback Service is running");
    }
}