package com.muzikapp.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * playlist_tracks tablosu: playlists ile tracks arasındaki çoka-çok ilişkinin ara tablosu.
 * Basit @ManyToMany yerine ayrı entity kullanıldı çünkü ilişkiye ait ek bilgiler
 * (sıra numarası, eklenme tarihi) tutuluyor.
 */
@Entity
@Table(name = "playlist_tracks",
        uniqueConstraints = @UniqueConstraint(columnNames = {"playlist_id", "track_id"}))
public class PlaylistTrack {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "playlist_id", nullable = false)
    private Playlist playlist;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "track_id", nullable = false)
    private Track track;

    @Column(nullable = false)
    private int position;

    @Column(name = "added_at", nullable = false)
    private LocalDateTime addedAt = LocalDateTime.now();

    public PlaylistTrack() {
    }

    public PlaylistTrack(Playlist playlist, Track track, int position) {
        this.playlist = playlist;
        this.track = track;
        this.position = position;
    }

    public Long getId() { return id; }
    public Playlist getPlaylist() { return playlist; }
    public Track getTrack() { return track; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public LocalDateTime getAddedAt() { return addedAt; }
}
