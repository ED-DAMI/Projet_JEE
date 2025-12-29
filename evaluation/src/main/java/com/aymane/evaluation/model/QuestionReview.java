package com.aymane.evaluation.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


public class QuestionReview {
    private Long questionId;
    private String prompt;
    private QuestionType type;
    private List<AnswerOption> options;
    private Object userAnswer;
    private Object correctAnswer;
    private boolean isCorrect;
    private String explanation;

    public QuestionReview() {

    }

    public QuestionReview(Long questionId, String prompt, QuestionType type, List<AnswerOption> options, Object userAnswer, Object correctAnswer, boolean isCorrect, String explanation) {
        this.questionId = questionId;
        this.prompt = prompt;
        this.type = type;
        this.options = options;
        this.userAnswer = userAnswer;
        this.correctAnswer = correctAnswer;
        this.isCorrect = isCorrect;
        this.explanation = explanation;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public QuestionReview setQuestionId(Long questionId) {
        this.questionId = questionId;
        return this;
    }

    public String getPrompt() {
        return prompt;
    }

    public QuestionReview setPrompt(String prompt) {
        this.prompt = prompt;
        return this;
    }

    public QuestionType getType() {
        return type;
    }

    public QuestionReview setType(QuestionType type) {
        this.type = type;
        return this;
    }

    public List<AnswerOption> getOptions() {
        return options;
    }

    public QuestionReview setOptions(List<AnswerOption> options) {
        this.options = options;
        return this;
    }

    public Object getUserAnswer() {
        return userAnswer;
    }

    public QuestionReview setUserAnswer(Object userAnswer) {
        this.userAnswer = userAnswer;
        return this;
    }

    public Object getCorrectAnswer() {
        return correctAnswer;
    }

    public QuestionReview setCorrectAnswer(Object correctAnswer) {
        this.correctAnswer = correctAnswer;
        return this;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public QuestionReview setCorrect(boolean correct) {
        isCorrect = correct;
        return this;
    }

    public String getExplanation() {
        return explanation;
    }

    public QuestionReview setExplanation(String explanation) {
        this.explanation = explanation;
        return this;
    }
}
