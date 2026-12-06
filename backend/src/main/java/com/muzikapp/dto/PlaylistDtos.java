package com.muzikapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public final class PlaylistDtos {

    private PlaylistDtos() {
    }

    /** Oluşturma ve güncelleme isteği (CREATE / UPDATE). */
    public record PlaylistRequest(
            @NotBlank(message = "Liste adı zorunludur")
            @Size(max = 100, message = "Liste adı en fazla 100 karakter olabilir")
            String name,
            @Size(max = 500, message = "Açıklama en fazla 500 karakter olabilir")
            String description,
            boolean publicList) {
    }

    public record AddTrackRequest(@NotNull(message = "deezerTrackId zorunludur") Long deezerTrackId) {
    }

    public record FollowRequest(@NotNull(message = "deezerArtistId zorunludur") Long deezerArtistId) {
    }

    public record TrackItemDto(Long trackId, Long deezerId, String title, String artistName,
                               Long deezerArtistId, String albumTitle, String coverUrl,
                               Integer durationSec, int position) {
    }

    public record PlaylistDto(Long id, String name, String description, boolean publicList,
                              Long ownerId, String ownerUsername, int trackCount, long likeCount,
                              boolean likedByMe, boolean mine, String coverUrl,
                              LocalDateTime createdAt, List<TrackItemDto> tracks) {
    }

    public record FollowDto(Long deezerArtistId, String artistName, String pictureUrl, LocalDateTime followedAt) {
    }
}
