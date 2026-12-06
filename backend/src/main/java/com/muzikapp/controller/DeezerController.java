package com.muzikapp.controller;

import com.muzikapp.dto.DeezerDtos.ArtistDetailDto;
import com.muzikapp.dto.DeezerDtos.ArtistDto;
import com.muzikapp.dto.DeezerDtos.TrackDto;
import com.muzikapp.service.DeezerClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** React'in Deezer verilerine eriştiği uç noktalar (backend bir köprü/proxy görevi görür). */
@RestController
@RequestMapping("/api/deezer")
public class DeezerController {

    private final DeezerClient deezer;

    public DeezerController(DeezerClient deezer) {
        this.deezer = deezer;
    }

    @GetMapping("/search")
    public List<TrackDto> search(@RequestParam String q, @RequestParam(defaultValue = "25") int limit) {
        return deezer.searchTracks(q, Math.min(limit, 50));
    }

    @GetMapping("/search/artists")
    public List<ArtistDto> searchArtists(@RequestParam String q, @RequestParam(defaultValue = "12") int limit) {
        return deezer.searchArtists(q, Math.min(limit, 50));
    }

    @GetMapping("/chart")
    public List<TrackDto> chart(@RequestParam(defaultValue = "20") int limit) {
        return deezer.chart(Math.min(limit, 50));
    }

    @GetMapping("/artists/{id}")
    public ArtistDetailDto artist(@PathVariable Long id) {
        return deezer.getArtistDetail(id);
    }

    /** Önizleme adresleri süreli olduğu için çalmadan önce güncel şarkı bilgisi buradan alınır. */
    @GetMapping("/tracks/{id}")
    public TrackDto track(@PathVariable Long id) {
        return deezer.getTrack(id);
    }
}
