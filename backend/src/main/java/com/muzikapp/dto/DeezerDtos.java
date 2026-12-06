package com.muzikapp.dto;

import java.util.List;

/** Deezer API'den gelen verinin uygulamamızda kullandığımız sadeleştirilmiş hâli. */
public final class DeezerDtos {

    private DeezerDtos() {
    }

    public record TrackDto(Long id, String title, Integer duration, String preview,
                           Long artistId, String artistName, String albumTitle, String cover) {
    }

    public record ArtistDto(Long id, String name, String picture, Long fans, Integer albums) {
    }

    /** Sanatçı sayfası: sanatçı bilgisi + popüler şarkıları + benzer sanatçılar. */
    public record ArtistDetailDto(ArtistDto artist, List<TrackDto> topTracks, List<ArtistDto> related) {
    }
}
