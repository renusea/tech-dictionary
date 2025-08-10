package com.example.pictionary.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "player")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Player {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String name;

    @Column(nullable=false)
    private String gpn;

    @Column(nullable=false)
    private String teamName;
}
