package com.aymane.evaluation.repository;

import java.util.Optional;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import com.aymane.evaluation.model.EvaluationAttempt;
import org.springframework.stereotype.Repository;

@Repository
public interface EvaluationAttemptRepository extends ElasticsearchRepository<EvaluationAttempt, String> {
    Optional<EvaluationAttempt> findByEvaluationIdAndUserId(Long evaluationId, String userId);
}
