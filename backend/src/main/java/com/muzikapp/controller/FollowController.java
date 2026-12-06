package com.muzikapp.controller;

import com.muzikapp.dto.PlaylistDtos.FollowDto;
import com.muzikapp.dto.PlaylistDtos.FollowRequest;
import com.muzikapp.security.AppUserDetails;
import com.muzikapp.service.FollowService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/follows")
public class FollowController {

    private final FollowService followService;

    public FollowController(FollowService followService) {
        this.followService = followService;
    }

    @GetMapping
    public List<FollowDto> list(@AuthenticationPrincipal AppUserDetails me) {
        return followService.list(me);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FollowDto follow(@Valid @RequestBody FollowRequest req, @AuthenticationPrincipal AppUserDetails me) {
        return followService.follow(req.deezerArtistId(), me);
    }

    @DeleteMapping("/{deezerArtistId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unfollow(@PathVariable Long deezerArtistId, @AuthenticationPrincipal AppUserDetails me) {
        followService.unfollow(deezerArtistId, me);
    }
}
