package com.muzikapp.entity;

import jakarta.persistence.*;

/**
 * tracks tablosu: Deezer API'den gelen şarkıların yerel kopyası.
 * Bir şarkı birden çok çalma listesinde yer alabilir; aynı Deezer şarkısı
 * yalnızca bir kez kaydedilir (deezer_id benzersizdir).
 */
@Entity
@Table(name = "tracks")
public class Track {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "deezer_id", nullable = false, unique = true)
    private Long deezerId;

    @Column(nullable = false)
    private String title;

    @Column(name = "artist_name", nullable = false)
    private String artistName;

    @Column(name = "deezer_artist_id")
    private Long deezerArtistId;

    @Column(name = "album_title")
    private String albumTitle;

    @Column(name = "cover_url", length = 500)
    private String coverUrl;

    /** Deezer'ın 30 saniyelik önizleme MP3 adresi. */
    @Column(name = "preview_url", length = 500)
    private String previewUrl;

    @Column(name = "duration_sec")
    private Integer durationSec;

    public Track() {
    }

    public Long getId() { return id; }
    public Long getDeezerId() { return deezerId; }
    public void setDeezerId(Long deezerId) { this.deezerId = deezerId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }
    public Long getDeezerArtistId() { return deezerArtistId; }
    public void setDeezerArtistId(Long deezerArtistId) { this.deezerArtistId = deezerArtistId; }
    public String getAlbumTitle() { return albumTitle; }
    public void setAlbumTitle(String albumTitle) { this.albumTitle = albumTitle; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public String getPreviewUrl() { return previewUrl; }
    public void setPreviewUrl(String previewUrl) { this.previewUrl = previewUrl; }
    public Integer getDurationSec() { return durationSec; }
    public void setDurationSec(Integer durationSec) { this.durationSec = durationSec; }
}
