package com.muzikapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.muzikapp.dto.DeezerDtos.ArtistDetailDto;
import com.muzikapp.dto.DeezerDtos.ArtistDto;
import com.muzikapp.dto.DeezerDtos.TrackDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

/**
 * Harici web servis entegrasyonu: Deezer API (https://developers.deezer.com/api).
 * Anahtar gerektirmez. Spring 6'nın RestClient'ı ile HTTP GET istekleri atılır,
 * gelen JSON Jackson'ın JsonNode'u ile okunup kendi DTO'larımıza dönüştürülür.
 *
 * React tarayıcıdan doğrudan Deezer'a gitmez (CORS izni yok); istek her zaman
 * kendi backend'imiz üzerinden yapılır.
 */
@Service
public class DeezerClient {

    private final RestClient restClient;

    public DeezerClient(@Value("${deezer.base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public List<TrackDto> searchTracks(String query, int limit) {
        JsonNode root = get("/search?q={q}&limit={limit}", query, limit);
        return mapTracks(root.path("data"));
    }

    public List<ArtistDto> searchArtists(String query, int limit) {
        JsonNode root = get("/search/artist?q={q}&limit={limit}", query, limit);
        return mapArtists(root.path("data"));
    }

    /** Deezer'ın genel popüler şarkılar listesi. */
    public List<TrackDto> chart(int limit) {
        JsonNode root = get("/chart/0/tracks?limit={limit}", limit);
        return mapTracks(root.path("data"));
    }

    public TrackDto getTrack(Long id) {
        JsonNode node = get("/track/{id}", id);
        return mapTrack(node);
    }

    public ArtistDto getArtist(Long id) {
        return mapArtist(get("/artist/{id}", id));
    }

    public ArtistDetailDto getArtistDetail(Long id) {
        ArtistDto artist = getArtist(id);
        List<TrackDto> top = mapTracks(get("/artist/{id}/top?limit=10", id).path("data"));
        List<ArtistDto> related = mapArtists(get("/artist/{id}/related?limit=8", id).path("data"));
        return new ArtistDetailDto(artist, top, related);
    }

    // ---- yardımcı metotlar ----

    private JsonNode get(String uri, Object... vars) {
        JsonNode root;
        try {
            root = restClient.get().uri(uri, vars).retrieve().body(JsonNode.class);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Deezer servisine ulaşılamadı");
        }
        if (root == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Deezer boş yanıt döndü");
        }
        // Deezer hata durumunda HTTP 200 ile {"error": {...}} döner
        if (root.has("error")) {
            int code = root.path("error").path("code").asInt();
            if (code == 800) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Deezer'da kayıt bulunamadı");
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Deezer hatası: " + root.path("error").path("message").asText());
        }
        return root;
    }

    private List<TrackDto> mapTracks(JsonNode array) {
        List<TrackDto> list = new ArrayList<>();
        for (JsonNode n : array) {
            list.add(mapTrack(n));
        }
        return list;
    }

    private TrackDto mapTrack(JsonNode n) {
        JsonNode artist = n.path("artist");
        JsonNode album = n.path("album");
        return new TrackDto(
                n.path("id").asLong(),
                n.path("title").asText(),
                n.path("duration").asInt(),
                textOrNull(n.path("preview")),
                artist.path("id").asLong(),
                artist.path("name").asText(),
                textOrNull(album.path("title")),
                textOrNull(album.path("cover_medium")));
    }

    private List<ArtistDto> mapArtists(JsonNode array) {
        List<ArtistDto> list = new ArrayList<>();
        for (JsonNode n : array) {
            list.add(mapArtist(n));
        }
        return list;
    }

    private ArtistDto mapArtist(JsonNode n) {
        return new ArtistDto(
                n.path("id").asLong(),
                n.path("name").asText(),
                textOrNull(n.path("picture_medium")),
                n.path("nb_fan").asLong(),
                n.path("nb_album").asInt());
    }

    private static String textOrNull(JsonNode node) {
        return node.isMissingNode() || node.isNull() || node.asText().isBlank() ? null : node.asText();
    }
}
