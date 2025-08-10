package com.example.pictionary.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Entity
@Table(name = "game_session")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GameSession {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String teamName;
    @Column(name = "player1_name")
    private String player1Name;
    @Column(name = "player1_gpn")
    private String player1Gpn;
    @Column(name = "player2_name")
    private String player2Name;
    @Column(name = "player2_gpn")
    private String player2Gpn;

    private Integer score;

    private LocalDateTime startedAt;
    private LocalDateTime endedAt;

    @Transient
    public Long getDurationSeconds() {
        if (startedAt == null || endedAt == null) return null;
        return Duration.between(startedAt, endedAt).getSeconds();
    }

    @Transient
    public String getDurationLabel() {
        Long s = getDurationSeconds();
        if (s == null) return "-";
        long minutes = s / 60;
        long seconds = s % 60;
        return minutes + " Min, " + seconds + " Sec";
    }
}
