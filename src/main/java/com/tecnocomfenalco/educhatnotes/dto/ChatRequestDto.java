package com.tecnocomfenalco.educhatnotes.dto;

public class ChatRequestDto {

    private String question;

    public ChatRequestDto() {
    }

    public ChatRequestDto(String question) {
        this.question = question;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}