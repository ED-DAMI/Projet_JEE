package org.yolearn.feedback.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.yolearn.feedback.model.Feedback;
import org.yolearn.feedback.model.FeedbackStatus;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    // Feedbacks d'un apprenant
    Page<Feedback> findByApprenantId(Long apprenantId, Pageable pageable);

    // Feedbacks d'une formation
    Page<Feedback> findByFormationId(Long formationId, Pageable pageable);

    // Feedbacks par statut
    Page<Feedback> findByStatus(FeedbackStatus status, Pageable pageable);

    // Feedbacks d'une formation avec un statut spécifique
    Page<Feedback> findByFormationIdAndStatus(Long formationId, FeedbackStatus status, Pageable pageable);

    // Compter les feedbacks en attente pour une formation
    Long countByFormationIdAndStatus(Long formationId, FeedbackStatus status);

    // Recherche de feedbacks par titre ou contenu
    @Query("SELECT f FROM Feedback f WHERE " +
            "LOWER(f.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(f.content) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Feedback> searchFeedbacks(@Param("keyword") String keyword, Pageable pageable);
}