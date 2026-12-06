package com.muzikapp.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * artist_follows tablosu: kullanıcıların takip ettiği sanatçılar.
 * Sanatçının adı ve görseli Deezer'dan alınıp burada saklanır, böylece takip listesi
 * her seferinde Deezer'a gitmeden gösterilebilir.
 */
@Entity
@Table(name = "artist_follows",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "deezer_artist_id"}))
public class ArtistFollow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "deezer_artist_id", nullable = false)
    private Long deezerArtistId;

    @Column(name = "artist_name", nullable = false)
    private String artistName;

    @Column(name = "picture_url", length = 500)
    private String pictureUrl;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public ArtistFollow() {
    }

    public ArtistFollow(User user, Long deezerArtistId, String artistName, String pictureUrl) {
        this.user = user;
        this.deezerArtistId = deezerArtistId;
        this.artistName = artistName;
        this.pictureUrl = pictureUrl;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Long getDeezerArtistId() { return deezerArtistId; }
    public String getArtistName() { return artistName; }
    public String getPictureUrl() { return pictureUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
