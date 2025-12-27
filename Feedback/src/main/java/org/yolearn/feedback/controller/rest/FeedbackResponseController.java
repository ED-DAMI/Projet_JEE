package org.yolearn.feedback.controller.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.yolearn.feedback.dto.request.ResponseRequest;
import org.yolearn.feedback.dto.response.ResponseDto;
import org.yolearn.feedback.security.UserPrincipal;
import org.yolearn.feedback.service.FeedbackResponseService;

@RestController
@RequestMapping("/api/v1/feedbacks/{feedbackId}/responses")
@RequiredArgsConstructor
public class FeedbackResponseController {

    private final FeedbackResponseService responseService;

    /**
     * Ajouter une réponse à un feedback (Instructor ou Admin)
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<ResponseDto> addResponse(
            @PathVariable Long feedbackId,
            @Valid @RequestBody ResponseRequest request,
            @AuthenticationPrincipal UserPrincipal user) {

        ResponseDto response = responseService.addResponse(feedbackId, request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Modifier une réponse (Auteur ou Admin)
     */
    @PutMapping("/{responseId}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<ResponseDto> updateResponse(
            @PathVariable Long feedbackId,
            @PathVariable Long responseId,
            @Valid @RequestBody ResponseRequest request,
            @AuthenticationPrincipal UserPrincipal user) {

        return ResponseEntity.ok(responseService.updateResponse(responseId, request, user));
    }

    /**
     * Supprimer une réponse (Auteur ou Admin)
     */
    @DeleteMapping("/{responseId}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<Void> deleteResponse(
            @PathVariable Long feedbackId,
            @PathVariable Long responseId,
            @AuthenticationPrincipal UserPrincipal user) {

        responseService.deleteResponse(responseId, user);
        return ResponseEntity.noContent().build();
    }
}