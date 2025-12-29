package com.aymane.evaluation.repository;

import java.util.Optional;


import com.aymane.evaluation.model.Evaluation;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EvaluationRepository extends ElasticsearchRepository<Evaluation, Long> {
    Optional<Evaluation> findTopByOrderByIdDesc();
}
