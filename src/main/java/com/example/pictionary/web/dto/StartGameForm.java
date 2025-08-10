package com.example.pictionary.web.dto;

import jakarta.validation.constraints.NotBlank;

public record StartGameForm(
    @NotBlank String teamName,
    @NotBlank String player1Name,
    @NotBlank String player1Gpn,
    String player2Name,
    String player2Gpn
) {}
