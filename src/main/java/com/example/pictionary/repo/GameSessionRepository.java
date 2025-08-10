package com.example.pictionary.repo;

import com.example.pictionary.model.GameSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GameSessionRepository extends JpaRepository<GameSession, Long> {
    @Query("SELECT g FROM GameSession g WHERE g.score IS NOT NULL ORDER BY g.score DESC, g.endedAt ASC")
    List<GameSession> topScores(org.springframework.data.domain.Pageable pageable);

    @Query(value = """
            SELECT * FROM game_session
            WHERE score IS NOT NULL 
              AND started_at IS NOT NULL 
              AND ended_at IS NOT NULL
            ORDER BY 
              score DESC,
              EXTRACT(EPOCH FROM (ended_at - started_at)) ASC NULLS LAST,
              ended_at ASC
            LIMIT :limit
            """, nativeQuery = true)
    List<GameSession> topByScoreThenTime(@Param("limit") int limit);

    // GameSessionRepository.java
    @Query("select count(g) > 0 from GameSession g " +
            "where g.endedAt is null and lower(g.teamName)=lower(:team)")
    boolean existsActiveTeam(@org.springframework.data.repository.query.Param("team") String team);

    @Query("select count(g) > 0 from GameSession g " +
            "where g.endedAt is null and (" +
            "lower(g.player1Gpn)=lower(:gpn) or lower(g.player2Gpn)=lower(:gpn))")
    boolean isGpnActive(@org.springframework.data.repository.query.Param("gpn") String gpn);

}
