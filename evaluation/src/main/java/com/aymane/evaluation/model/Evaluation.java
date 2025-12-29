package com.aymane.evaluation.model;

import java.time.Instant;
import java.util.List;

import org.springframework.data.annotation.Id;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.elasticsearch.annotations.Document;


@Document(indexName = "evaluation")
public class Evaluation {
    @Id
    private Long id;
    private String title;
    private String description;
    private String course;
    private EvaluationType type;
    private EvaluationStatus status;
    private int durationMinutes;
    private int passingScore;
    private Integer score;
    private int questionCount;
    private List<EvaluationQuestion> questions;
    private Instant createdAt;
    private Instant updatedAt;

    public Long getId() {
        return id;
    }

    public Evaluation setId(Long id) {
        this.id = id;
        return this;
    }

    public String getTitle() {
        return title;
    }

    public Evaluation setTitle(String title) {
        this.title = title;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public Evaluation setDescription(String description) {
        this.description = description;
        return this;
    }

    public String getCourse() {
        return course;
    }

    public Evaluation setCourse(String course) {
        this.course = course;
        return this;
    }

    public EvaluationType getType() {
        return type;
    }

    public Evaluation setType(EvaluationType type) {
        this.type = type;
        return this;
    }

    public EvaluationStatus getStatus() {
        return status;
    }

    public Evaluation setStatus(EvaluationStatus status) {
        this.status = status;
        return this;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public Evaluation setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
        return this;
    }

    public int getPassingScore() {
        return passingScore;
    }

    public Evaluation setPassingScore(int passingScore) {
        this.passingScore = passingScore;
        return this;
    }

    public Integer getScore() {
        return score;
    }

    public Evaluation setScore(Integer score) {
        this.score = score;
        return this;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public Evaluation setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
        return this;
    }

    public List<EvaluationQuestion> getQuestions() {
        return questions;
    }

    public Evaluation setQuestions(List<EvaluationQuestion> questions) {
        this.questions = questions;
        return this;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Evaluation setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Evaluation setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Evaluation() {
    }

    public Evaluation(Long id, String title, String description, String course, EvaluationType type, EvaluationStatus status, int durationMinutes, int passingScore, Integer score, int questionCount, List<EvaluationQuestion> questions, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.course = course;
        this.type = type;
        this.status = status;
        this.durationMinutes = durationMinutes;
        this.passingScore = passingScore;
        this.score = score;
        this.questionCount = questionCount;
        this.questions = questions;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
