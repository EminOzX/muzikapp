package com.muzikapp.repository;

import com.muzikapp.entity.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {

    List<Playlist> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    List<Playlist> findByPublicListTrueOrderByCreatedAtDesc();

    long countByOwnerId(Long ownerId);

    /** JPQL ile özel sorgu: herkese açık listeler, beğeni sayısına göre (keşfet sayfası). */
    @Query("""
            SELECT p FROM Playlist p
            WHERE p.publicList = true
            ORDER BY SIZE(p.likes) DESC, p.createdAt DESC
            """)
    List<Playlist> findPopularPublic();
}
