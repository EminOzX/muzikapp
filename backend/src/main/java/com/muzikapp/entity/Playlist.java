package com.muzikapp.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * playlists tablosu: kullanıcıların çalma listeleri.
 * İlişkiler:
 *  - users 1 — N playlists   (owner_id yabancı anahtarı)
 *  - playlists N — N tracks  (playlist_tracks ara tablosu üzerinden)
 */
@Entity
@Table(name = "playlists")
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    /** true ise liste herkese açıktır; diğer kullanıcılar görebilir ve beğenebilir. */
    @Column(name = "is_public", nullable = false)
    private boolean publicList = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Liste silinince içindeki şarkı bağlantıları da silinir (cascade + orphanRemoval). */
    @OneToMany(mappedBy = "playlist", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<PlaylistTrack> items = new ArrayList<>();

    /** Liste silinince beğenileri de silinir. */
    @OneToMany(mappedBy = "playlist", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PlaylistLike> likes = new ArrayList<>();

    public Playlist() {
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isPublicList() { return publicList; }
    public void setPublicList(boolean publicList) { this.publicList = publicList; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<PlaylistTrack> getItems() { return items; }
    public List<PlaylistLike> getLikes() { return likes; }
}
