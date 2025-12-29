package com.aymane.evaluation.model;

import java.time.Instant;
import java.util.List;

import org.springframework.data.annotation.Id;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.elasticsearch.annotations.Document;





@Document(indexName = "evaluation_results")
public class EvaluationResult {
    @Id
    private String id;
    private Long evaluationId;
    private String userId;
    private int score;
    private int passingScore;
    private boolean passed;
    private int totalQuestions;
    private int correctCount;
    private List<QuestionReview> reviews;
    private Instant createdAt;

    public EvaluationResult() {
    }
    //

    public EvaluationResult(String id, Long evaluationId, String userId, int score, int passingScore, boolean passed, int totalQuestions, int correctCount, List<QuestionReview> reviews, Instant createdAt) {
        this.id = id;
        this.evaluationId = evaluationId;
        this.userId = userId;
        this.score = score;
        this.passingScore = passingScore;
        this.passed = passed;
        this.totalQuestions = totalQuestions;
        this.correctCount = correctCount;
        this.reviews = reviews;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public EvaluationResult setId(String id) {
        this.id = id;
        return this;
    }

    public Long getEvaluationId() {
        return evaluationId;
    }

    public EvaluationResult setEvaluationId(Long evaluationId) {
        this.evaluationId = evaluationId;
        return this;
    }

    public String getUserId() {
        return userId;
    }

    public EvaluationResult setUserId(String userId) {
        this.userId = userId;
        return this;
    }

    public int getScore() {
        return score;
    }

    public EvaluationResult setScore(int score) {
        this.score = score;
        return this;
    }

    public int getPassingScore() {
        return passingScore;
    }

    public EvaluationResult setPassingScore(int passingScore) {
        this.passingScore = passingScore;
        return this;
    }

    public boolean isPassed() {
        return passed;
    }

    public EvaluationResult setPassed(boolean passed) {
        this.passed = passed;
        return this;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public EvaluationResult setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
        return this;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public EvaluationResult setCorrectCount(int correctCount) {
        this.correctCount = correctCount;
        return this;
    }

    public List<QuestionReview> getReviews() {
        return reviews;
    }

    public EvaluationResult setReviews(List<QuestionReview> reviews) {
        this.reviews = reviews;
        return this;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public EvaluationResult setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }
}
