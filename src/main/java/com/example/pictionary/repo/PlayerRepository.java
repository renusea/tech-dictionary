package com.example.pictionary.repo;

import com.example.pictionary.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PlayerRepository extends JpaRepository<Player, Long> {
    // PlayerRepository.java

    @Query("SELECT count(p) > 0 FROM Player p WHERE lower(p.teamName) = lower(:teamName)")
    boolean existsByTeamName(String teamName);

    @Query("SELECT count(p) > 0 FROM Player p WHERE lower(p.gpn) = lower(:gpn)")
    boolean existsByGpn(String gpn);

}
