package com.tecnocomfenalco.educhatnotes.dto;

public class ChatResponseDto {

    private String answer;
    private String intent;
    private boolean success;

    public ChatResponseDto() {
    }

    public ChatResponseDto(String answer, String intent, boolean success) {
        this.answer = answer;
        this.intent = intent;
        this.success = success;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}