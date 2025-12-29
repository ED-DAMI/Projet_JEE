package com.aymane.evaluation.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor

public class EvaluationQuestion {
    private Long id;
    private QuestionType type;
    private String prompt;
    private int points;
    private List<AnswerOption> options;
    private Object correctAnswer;

    public EvaluationQuestion(Long id, QuestionType type, String prompt, int points, List<AnswerOption> options, Object correctAnswer) {
        this.id = id;
        this.type = type;
        this.prompt = prompt;
        this.points = points;
        this.options = options;
        this.correctAnswer = correctAnswer;
    }

    public Long getId() {
        return id;
    }

    public EvaluationQuestion setId(Long id) {
        this.id = id;
        return this;
    }

    public QuestionType getType() {
        return type;
    }

    public EvaluationQuestion setType(QuestionType type) {
        this.type = type;
        return this;
    }

    public String getPrompt() {
        return prompt;
    }

    public EvaluationQuestion setPrompt(String prompt) {
        this.prompt = prompt;
        return this;
    }

    public int getPoints() {
        return points;
    }

    public EvaluationQuestion setPoints(int points) {
        this.points = points;
        return this;
    }

    public List<AnswerOption> getOptions() {
        return options;
    }

    public EvaluationQuestion setOptions(List<AnswerOption> options) {
        this.options = options;
        return this;
    }

    public Object getCorrectAnswer() {
        return correctAnswer;
    }

    public EvaluationQuestion setCorrectAnswer(Object correctAnswer) {
        this.correctAnswer = correctAnswer;
        return this;
    }
}
