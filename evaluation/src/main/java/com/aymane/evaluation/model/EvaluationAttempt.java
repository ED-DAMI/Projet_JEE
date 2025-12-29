package com.aymane.evaluation.model;

import java.time.Instant;
import java.util.Map;



import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;


@Document(indexName= "evaluation_attempts")
public class EvaluationAttempt {
    @Id
    private String id;
    private Long evaluationId;
    private String userId;
    private Map<String, Object> answers;
    private Instant startedAt;
    private Instant updatedAt;

    public EvaluationAttempt() {
    }

    public EvaluationAttempt(String id, Long evaluationId, String userId, Map<String, Object> answers, Instant startedAt, Instant updatedAt) {
        this.id = id;
        this.evaluationId = evaluationId;
        this.userId = userId;
        this.answers = answers;
        this.startedAt = startedAt;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public EvaluationAttempt setId(String id) {
        this.id = id;
        return this;
    }

    public Long getEvaluationId() {
        return evaluationId;
    }

    public EvaluationAttempt setEvaluationId(Long evaluationId) {
        this.evaluationId = evaluationId;
        return this;
    }

    public String getUserId() {
        return userId;
    }

    public EvaluationAttempt setUserId(String userId) {
        this.userId = userId;
        return this;
    }

    public Map<String, Object> getAnswers() {
        return answers;
    }

    public EvaluationAttempt setAnswers(Map<String, Object> answers) {
        this.answers = answers;
        return this;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public EvaluationAttempt setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
        return this;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public EvaluationAttempt setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }
}
