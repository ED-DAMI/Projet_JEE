package org.yolearn.feedback.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yolearn.feedback.model.FeedbackResponse;

import java.util.List;

@Repository
public interface FeedbackResponseRepository extends JpaRepository<FeedbackResponse, Long> {

    // Toutes les réponses d'un feedback (non supprimées)
    List<FeedbackResponse> findByFeedbackIdAndIsDeletedFalse(Long feedbackId);

    // Réponses d'un auteur
    List<FeedbackResponse> findByAuthorIdAndIsDeletedFalse(Long authorId);

    // Compter les réponses d'un feedback
    Long countByFeedbackIdAndIsDeletedFalse(Long feedbackId);
}