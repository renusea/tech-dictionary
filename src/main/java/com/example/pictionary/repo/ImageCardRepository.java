package com.example.pictionary.repo;

import com.example.pictionary.model.ImageCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ImageCardRepository extends JpaRepository<ImageCard, Long> {
    @Query(value = "SELECT * FROM image_card ORDER BY random() LIMIT 1", nativeQuery = true)
    ImageCard pickRandom();

    // ImageCardRepository.java
    @Query(value = "SELECT * FROM image_card WHERE id <> :excludeId ORDER BY random() LIMIT 1", nativeQuery = true)
    ImageCard pickRandomExcluding(@Param("excludeId") Long excludeId);

    // ImageCardRepository.java
    @Query("select i.id from ImageCard i")
    List<Long> findAllIds();


}
