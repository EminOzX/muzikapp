package com.muzikapp.service;

import com.muzikapp.dto.DeezerDtos.TrackDto;
import com.muzikapp.dto.PlaylistDtos.PlaylistDto;
import com.muzikapp.dto.PlaylistDtos.PlaylistRequest;
import com.muzikapp.dto.PlaylistDtos.TrackItemDto;
import com.muzikapp.entity.*;
import com.muzikapp.repository.*;
import com.muzikapp.security.AppUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Çalma listesi iş mantığı: CRUD, şarkı ekleme/çıkarma, beğenme ve yetki kontrolleri.
 * @Transactional: metot içindeki tüm veritabanı işlemleri tek bir işlem (transaction)
 * olarak yürütülür; hata olursa hepsi geri alınır (rollback).
 */
@Service
public class PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final PlaylistTrackRepository playlistTrackRepository;
    private final PlaylistLikeRepository likeRepository;
    private final TrackRepository trackRepository;
    private final UserRepository userRepository;
    private final ArtistFollowRepository followRepository;
    private final DeezerClient deezer;

    public PlaylistService(PlaylistRepository playlistRepository,
                           PlaylistTrackRepository playlistTrackRepository,
                           PlaylistLikeRepository likeRepository,
                           TrackRepository trackRepository,
                           UserRepository userRepository,
                           ArtistFollowRepository followRepository,
                           DeezerClient deezer) {
        this.playlistRepository = playlistRepository;
        this.playlistTrackRepository = playlistTrackRepository;
        this.likeRepository = likeRepository;
        this.trackRepository = trackRepository;
        this.userRepository = userRepository;
        this.followRepository = followRepository;
        this.deezer = deezer;
    }

    // ---------- READ ----------

    @Transactional(readOnly = true)
    public List<PlaylistDto> myPlaylists(AppUserDetails me) {
        return playlistRepository.findByOwnerIdOrderByCreatedAtDesc(me.getId()).stream()
                .map(p -> toDto(p, me, false)).toList();
    }

    @Transactional(readOnly = true)
    public List<PlaylistDto> popularPublic(AppUserDetails me) {
        return playlistRepository.findPopularPublic().stream()
                .map(p -> toDto(p, me, false)).toList();
    }

    @Transactional(readOnly = true)
    public List<PlaylistDto> likedPlaylists(AppUserDetails me) {
        return likeRepository.findByUserIdOrderByCreatedAtDesc(me.getId()).stream()
                .map(PlaylistLike::getPlaylist)
                .filter(p -> p.isPublicList() || isOwner(p, me))
                .map(p -> toDto(p, me, false)).toList();
    }

    /**
     * Önerilen listeler: takip edilen sanatçıların şarkılarını içeren, başkalarına ait
     * herkese açık listeler. Kullanıcı kimseyi takip etmiyorsa popüler listeler döner.
     */
    @Transactional(readOnly = true)
    public List<PlaylistDto> recommended(AppUserDetails me) {
        List<Long> artistIds = followRepository.findByUserIdOrderByCreatedAtDesc(me.getId()).stream()
                .map(ArtistFollow::getDeezerArtistId).toList();
        List<Playlist> source = artistIds.isEmpty()
                ? playlistRepository.findPopularPublic()
                : playlistRepository.findPublicContainingArtists(artistIds, me.getId());
        return source.stream()
                .filter(p -> !isOwner(p, me))
                .limit(12)
                .map(p -> toDto(p, me, false)).toList();
    }

    @Transactional(readOnly = true)
    public PlaylistDto get(Long id, AppUserDetails me) {
        Playlist p = findReadable(id, me);
        return toDto(p, me, true);
    }

    /** Thymeleaf paylaşım sayfası için: yalnızca herkese açık listeler. */
    @Transactional(readOnly = true)
    public PlaylistDto getPublic(Long id) {
        Playlist p = playlistRepository.findById(id)
                .filter(Playlist::isPublicList)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Liste bulunamadı"));
        return toDto(p, null, true);
    }

    // ---------- CREATE / UPDATE / DELETE ----------

    @Transactional
    public PlaylistDto create(PlaylistRequest req, AppUserDetails me) {
        User owner = userRepository.getReferenceById(me.getId());
        Playlist p = new Playlist();
        p.setOwner(owner);
        apply(p, req);
        return toDto(playlistRepository.save(p), me, true);
    }

    @Transactional
    public PlaylistDto update(Long id, PlaylistRequest req, AppUserDetails me) {
        Playlist p = findOwned(id, me);
        apply(p, req); // değişiklikler transaction sonunda otomatik kaydedilir (dirty checking)
        return toDto(p, me, true);
    }

    @Transactional
    public void delete(Long id, AppUserDetails me) {
        Playlist p = findById(id);
        if (!isOwner(p, me) && !me.isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bu listeyi silme yetkiniz yok");
        }
        playlistRepository.delete(p);
    }

    // ---------- Şarkı ekleme / çıkarma ----------

    @Transactional
    public PlaylistDto addTrack(Long playlistId, Long deezerTrackId, AppUserDetails me) {
        Playlist p = findOwned(playlistId, me);
        Track track = trackRepository.findByDeezerId(deezerTrackId)
                .orElseGet(() -> trackRepository.save(fromDeezer(deezer.getTrack(deezerTrackId))));

        if (playlistTrackRepository.existsByPlaylistIdAndTrackId(p.getId(), track.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu şarkı zaten listede");
        }
        int nextPosition = p.getItems().size() + 1;
        p.getItems().add(new PlaylistTrack(p, track, nextPosition));
        return toDto(p, me, true);
    }

    @Transactional
    public PlaylistDto removeTrack(Long playlistId, Long trackId, AppUserDetails me) {
        Playlist p = findOwned(playlistId, me);
        boolean removed = p.getItems().removeIf(i -> i.getTrack().getId().equals(trackId));
        if (!removed) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Şarkı listede bulunamadı");
        }
        // Sıra numaralarını yeniden düzenle
        int pos = 1;
        for (PlaylistTrack item : p.getItems()) {
            item.setPosition(pos++);
        }
        return toDto(p, me, true);
    }

    // ---------- Beğeni ----------

    @Transactional
    public PlaylistDto like(Long playlistId, AppUserDetails me) {
        Playlist p = findReadable(playlistId, me);
        if (!likeRepository.existsByUserIdAndPlaylistId(me.getId(), playlistId)) {
            p.getLikes().add(new PlaylistLike(userRepository.getReferenceById(me.getId()), p));
        }
        return toDto(p, me, false);
    }

    @Transactional
    public PlaylistDto unlike(Long playlistId, AppUserDetails me) {
        Playlist p = findReadable(playlistId, me);
        p.getLikes().removeIf(l -> l.getUser().getId().equals(me.getId()));
        return toDto(p, me, false);
    }

    // ---------- yardımcılar ----------

    private Playlist findById(Long id) {
        return playlistRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Liste bulunamadı"));
    }

    /** Okuma yetkisi: liste herkese açıksa ya da sahibi/yöneticiyse. */
    private Playlist findReadable(Long id, AppUserDetails me) {
        Playlist p = findById(id);
        if (!p.isPublicList() && !isOwner(p, me) && !me.isAdmin()) {
            // Gizli listenin varlığını bile belli etmemek için 404 dönülür
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Liste bulunamadı");
        }
        return p;
    }

    /** Değiştirme yetkisi: yalnızca listenin sahibi. */
    private Playlist findOwned(Long id, AppUserDetails me) {
        Playlist p = findReadable(id, me);
        if (!isOwner(p, me)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bu liste size ait değil");
        }
        return p;
    }

    private static boolean isOwner(Playlist p, AppUserDetails me) {
        return me != null && p.getOwner().getId().equals(me.getId());
    }

    private static void apply(Playlist p, PlaylistRequest req) {
        p.setName(req.name().trim());
        p.setDescription(req.description() == null ? null : req.description().trim());
        p.setPublicList(req.publicList());
    }

    private static Track fromDeezer(TrackDto d) {
        Track t = new Track();
        t.setDeezerId(d.id());
        t.setTitle(d.title());
        t.setArtistName(d.artistName());
        t.setDeezerArtistId(d.artistId());
        t.setAlbumTitle(d.albumTitle());
        t.setCoverUrl(d.cover());
        t.setPreviewUrl(d.preview());
        t.setDurationSec(d.duration());
        return t;
    }

    private PlaylistDto toDto(Playlist p, AppUserDetails me, boolean withTracks) {
        List<PlaylistTrack> items = p.getItems();
        String cover = items.isEmpty() ? null : items.get(0).getTrack().getCoverUrl();
        boolean liked = me != null && p.getLikes().stream()
                .anyMatch(l -> l.getUser().getId().equals(me.getId()));
        List<TrackItemDto> tracks = withTracks
                ? items.stream().map(i -> {
                    Track t = i.getTrack();
                    return new TrackItemDto(t.getId(), t.getDeezerId(), t.getTitle(), t.getArtistName(),
                            t.getDeezerArtistId(), t.getAlbumTitle(), t.getCoverUrl(),
                            t.getDurationSec(), i.getPosition());
                }).toList()
                : List.of();
        return new PlaylistDto(p.getId(), p.getName(), p.getDescription(), p.isPublicList(),
                p.getOwner().getId(), p.getOwner().getUsername(), items.size(), p.getLikes().size(),
                liked, isOwner(p, me), cover, p.getCreatedAt(), tracks);
    }
}
