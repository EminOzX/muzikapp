package com.muzikapp.repository;

import com.muzikapp.entity.ArtistFollow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ArtistFollowRepository extends JpaRepository<ArtistFollow, Long> {

    List<ArtistFollow> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<ArtistFollow> findByUserIdAndDeezerArtistId(Long userId, Long deezerArtistId);

    boolean existsByUserIdAndDeezerArtistId(Long userId, Long deezerArtistId);

    void deleteByUserId(Long userId);
}
