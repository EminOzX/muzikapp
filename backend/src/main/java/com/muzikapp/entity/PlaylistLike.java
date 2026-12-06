package com.muzikapp.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * playlist_likes tablosu: hangi kullanıcının hangi çalma listesini beğendiği.
 * users N — N playlists ilişkisinin ikinci örneği. Bir kullanıcı bir listeyi tek kez beğenebilir.
 */
@Entity
@Table(name = "playlist_likes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "playlist_id"}))
public class PlaylistLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "playlist_id", nullable = false)
    private Playlist playlist;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public PlaylistLike() {
    }

    public PlaylistLike(User user, Playlist playlist) {
        this.user = user;
        this.playlist = playlist;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Playlist getPlaylist() { return playlist; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
