package com.example.pictionary.service;

import com.example.pictionary.model.*;
import com.example.pictionary.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class GameService {
    private final ImageCardRepository imageRepo;
    private final PlayerRepository playerRepo;
    private final GameSessionRepository sessionRepo;

    @Transactional
    public GameSession startSession(String teamName, String p1Name, String p1Gpn, String p2Name, String p2Gpn) {
        if (p2Name == null || p2Name.isBlank()) {
            p2Name = null;
        }
        if (p2Gpn == null || p2Gpn.isBlank()) {
            p2Gpn = null;
        }

        // store/update players
        playerRepo.save(Player.builder().name(p1Name).gpn(p1Gpn).teamName(teamName).build());
        if (p2Name != null && p2Gpn != null) {
            playerRepo.save(Player.builder().name(p2Name).gpn(p2Gpn).teamName(teamName).build());
        }

        GameSession session = GameSession.builder()
                .teamName(teamName)
                .player1Name(p1Name).player1Gpn(p1Gpn)
                .player2Name(p2Name).player2Gpn(p2Gpn)
                .score(0)
                .startedAt(LocalDateTime.now())
                .build();
        return sessionRepo.save(session);
    }

    public ImageCard pickRandomImage() {
        return imageRepo.pickRandom();

    }

    public ImageCard findImageCardById(Long id) {
        return imageRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("ImageCard not found with id: " + id));

    }
    public List<Long> findAllIds() {
        return imageRepo.findAllIds();
    }

    public ImageCard pickRandomExcluding(Long excludeId) {
        return imageRepo.pickRandomExcluding(excludeId);
    }

    public boolean existsByTeamName(String teamName) {
        return playerRepo.existsByTeamName(teamName);
    }
    public boolean existsByGpn(String gpn) {
        return playerRepo.existsByGpn(gpn);
    }

    @Transactional
    public GameSession endSession(long sessionId, int score) {
        GameSession s = sessionRepo.findById(sessionId).orElseThrow();
        s.setScore(score);
        s.setEndedAt(LocalDateTime.now());
        return sessionRepo.save(s);
    }

    public boolean isCorrect(ImageCard card, String userInput) {
        String norm = normalize(userInput);
        String[] alts = card.getAnswer().split("\\|");
        System.out.println("userInput : " + userInput + ", answer :: " + Arrays.toString(alts));
        return Arrays.stream(alts).map(this::normalize).anyMatch(norm::contains);
    }

    private String normalize(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim().replaceAll("\\s+", " ");
    }
}
