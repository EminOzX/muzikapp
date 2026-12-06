package com.muzikapp.controller;

import com.muzikapp.dto.PlaylistDtos.AddTrackRequest;
import com.muzikapp.dto.PlaylistDtos.PlaylistDto;
import com.muzikapp.dto.PlaylistDtos.PlaylistRequest;
import com.muzikapp.security.AppUserDetails;
import com.muzikapp.service.PlaylistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Çalma listesi REST API'si. HTTP metotları CRUD işlemlerine karşılık gelir:
 * POST = Create, GET = Read, PUT = Update, DELETE = Delete.
 * @AuthenticationPrincipal: oturumdaki kullanıcıyı Spring Security'den alır.
 */
@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

    private final PlaylistService playlistService;

    public PlaylistController(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }

    @GetMapping("/mine")
    public List<PlaylistDto> mine(@AuthenticationPrincipal AppUserDetails me) {
        return playlistService.myPlaylists(me);
    }

    @GetMapping("/public")
    public List<PlaylistDto> popular(@AuthenticationPrincipal AppUserDetails me) {
        return playlistService.popularPublic(me);
    }

    @GetMapping("/liked")
    public List<PlaylistDto> liked(@AuthenticationPrincipal AppUserDetails me) {
        return playlistService.likedPlaylists(me);
    }

    @GetMapping("/recommended")
    public List<PlaylistDto> recommended(@AuthenticationPrincipal AppUserDetails me) {
        return playlistService.recommended(me);
    }

    @GetMapping("/{id}")
    public PlaylistDto get(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me) {
        return playlistService.get(id, me);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlaylistDto create(@Valid @RequestBody PlaylistRequest req,
                              @AuthenticationPrincipal AppUserDetails me) {
        return playlistService.create(req, me);
    }

    @PutMapping("/{id}")
    public PlaylistDto update(@PathVariable Long id, @Valid @RequestBody PlaylistRequest req,
                              @AuthenticationPrincipal AppUserDetails me) {
        return playlistService.update(id, req, me);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me) {
        playlistService.delete(id, me);
    }

    @PostMapping("/{id}/tracks")
    public PlaylistDto addTrack(@PathVariable Long id, @Valid @RequestBody AddTrackRequest req,
                                @AuthenticationPrincipal AppUserDetails me) {
        return playlistService.addTrack(id, req.deezerTrackId(), me);
    }

    @DeleteMapping("/{id}/tracks/{trackId}")
    public PlaylistDto removeTrack(@PathVariable Long id, @PathVariable Long trackId,
                                   @AuthenticationPrincipal AppUserDetails me) {
        return playlistService.removeTrack(id, trackId, me);
    }

    @PostMapping("/{id}/like")
    public PlaylistDto like(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me) {
        return playlistService.like(id, me);
    }

    @DeleteMapping("/{id}/like")
    public PlaylistDto unlike(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me) {
        return playlistService.unlike(id, me);
    }
}
