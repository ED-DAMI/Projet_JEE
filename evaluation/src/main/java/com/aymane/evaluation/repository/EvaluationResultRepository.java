package com.aymane.evaluation.repository;

import java.util.Optional;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import com.aymane.evaluation.model.EvaluationResult;
import org.springframework.stereotype.Repository;

@Repository
public interface EvaluationResultRepository extends ElasticsearchRepository<EvaluationResult, String> {
    Optional<EvaluationResult> findByEvaluationIdAndUserId(Long evaluationId, String userId);
}
