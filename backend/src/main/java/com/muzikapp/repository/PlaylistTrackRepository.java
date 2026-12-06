package com.muzikapp.repository;

import com.muzikapp.entity.PlaylistTrack;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlaylistTrackRepository extends JpaRepository<PlaylistTrack, Long> {

    boolean existsByPlaylistIdAndTrackId(Long playlistId, Long trackId);

    Optional<PlaylistTrack> findByPlaylistIdAndTrackId(Long playlistId, Long trackId);

    int countByPlaylistId(Long playlistId);
}
