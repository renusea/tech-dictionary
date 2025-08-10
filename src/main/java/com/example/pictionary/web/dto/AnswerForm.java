package com.example.pictionary.web.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.StringJoiner;

public record AnswerForm(
    @NotBlank String answer,
    long imageId,
    int remainingSeconds,
    long sessionId
) {
    @Override
    public String toString() {
        return new StringJoiner(", ", AnswerForm.class.getSimpleName() + "[", "]")
                .add("answer='" + answer + "'")
                .add("imageId=" + imageId)
                .add("remainingSeconds=" + remainingSeconds)
                .add("sessionId=" + sessionId)
                .toString();
    }
}
