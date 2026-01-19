package com.example.ailanguagemaster.data.model;

import java.util.List;

public class Question {
    public enum Type { MULTIPLE_CHOICE, FILL_IN_BLANK }

    private String id;
    private String text;
    private List<String> options;
    private String correctAnswer;
    private Type type;

    public Question() {}

    public Question(String id, String text, List<String> options, String correctAnswer, Type type) {
        this.id = id;
        this.text = text;
        this.options = options;
        this.correctAnswer = correctAnswer;
        this.type = type;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }
    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
}
