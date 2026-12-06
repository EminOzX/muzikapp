package com.muzikapp.repository;

import com.muzikapp.entity.Track;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrackRepository extends JpaRepository<Track, Long> {

    Optional<Track> findByDeezerId(Long deezerId);
}
