package com.muzikapp.service;

import com.muzikapp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Yönetici paneli için istatistik ve listeleme işlemleri. */
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final PlaylistRepository playlistRepository;
    private final TrackRepository trackRepository;
    private final PlaylistLikeRepository likeRepository;
    private final ArtistFollowRepository followRepository;

    public AdminService(UserRepository userRepository, PlaylistRepository playlistRepository,
                        TrackRepository trackRepository, PlaylistLikeRepository likeRepository,
                        ArtistFollowRepository followRepository) {
        this.userRepository = userRepository;
        this.playlistRepository = playlistRepository;
        this.trackRepository = trackRepository;
        this.likeRepository = likeRepository;
        this.followRepository = followRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Long> stats() {
        Map<String, Long> m = new LinkedHashMap<>();
        m.put("Kullanıcı", userRepository.count());
        m.put("Çalma listesi", playlistRepository.count());
        m.put("Kayıtlı şarkı", trackRepository.count());
        m.put("Beğeni", likeRepository.count());
        m.put("Sanatçı takibi", followRepository.count());
        return m;
    }

    /** Şablonda kolay kullanım için kullanıcı satırları. */
    public record UserRow(Long id, String username, String email, String role, String createdAt, long playlistCount) {
    }

    public record PlaylistRow(Long id, String name, String owner, boolean publicList, int trackCount, int likeCount) {
    }

    @Transactional(readOnly = true)
    public List<UserRow> users() {
        return userRepository.findAll().stream()
                .map(u -> new UserRow(u.getId(), u.getUsername(), u.getEmail(), u.getRole().name(),
                        u.getCreatedAt().toLocalDate().toString(),
                        playlistRepository.countByOwnerId(u.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PlaylistRow> playlists() {
        return playlistRepository.findAll().stream()
                .map(p -> new PlaylistRow(p.getId(), p.getName(), p.getOwner().getUsername(),
                        p.isPublicList(), p.getItems().size(), p.getLikes().size()))
                .toList();
    }
}
