package com.muzikapp.repository;

import com.muzikapp.entity.PlaylistLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlaylistLikeRepository extends JpaRepository<PlaylistLike, Long> {

    Optional<PlaylistLike> findByUserIdAndPlaylistId(Long userId, Long playlistId);

    boolean existsByUserIdAndPlaylistId(Long userId, Long playlistId);

    long countByPlaylistId(Long playlistId);

    List<PlaylistLike> findByUserIdOrderByCreatedAtDesc(Long userId);

    void deleteByUserId(Long userId);
}
