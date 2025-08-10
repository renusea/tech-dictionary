package com.example.pictionary.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.StringJoiner;

@Entity
@Table(name = "image_card")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ImageCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true)
    private String filename;

    @Column(nullable=false)
    private Integer timerSeconds;

    @Column(nullable=false)
    private String answer; // expected answer(s), separate alternatives by "|"

    @Column(nullable=false)
    private String path; // static path /images/<file>

    @Override
    public String toString() {
        return new StringJoiner(", ", ImageCard.class.getSimpleName() + "[", "]")
                .add("id=" + id)
                .add("filename='" + filename + "'")
                .add("timerSeconds=" + timerSeconds)
                .add("answer='" + answer + "'")
                .add("path='" + path + "'")
                .toString();
    }
}
