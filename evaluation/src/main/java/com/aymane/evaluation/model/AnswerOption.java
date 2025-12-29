package com.aymane.evaluation.model;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor


public class AnswerOption {
    private String id;
    private String text;

    public AnswerOption(String id, String text) {
        this.id = id;
        this.text = text;
    }

    public String getId() {
        return id;
    }

    public AnswerOption setId(String id) {
        this.id = id;
        return this;
    }

    public String getText() {
        return text;
    }

    public AnswerOption setText(String text) {
        this.text = text;
        return this;
    }
}
