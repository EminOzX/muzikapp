package com.muzikapp.repository;

import com.muzikapp.entity.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    /** Verilen sanatçılardan şarkı içeren, başka kullanıcılara ait herkese açık listeler. */
    @Query("""
            SELECT DISTINCT p FROM Playlist p JOIN p.items i
            WHERE p.publicList = true
              AND p.owner.id <> :userId
              AND i.track.deezerArtistId IN :artistIds
            """)
    List<Playlist> findPublicContainingArtists(@Param("artistIds") List<Long> artistIds,
                                               @Param("userId") Long userId);
}
