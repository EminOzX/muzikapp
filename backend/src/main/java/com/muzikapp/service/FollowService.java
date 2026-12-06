package com.muzikapp.service;

import com.muzikapp.dto.DeezerDtos.ArtistDto;
import com.muzikapp.dto.PlaylistDtos.FollowDto;
import com.muzikapp.entity.ArtistFollow;
import com.muzikapp.repository.ArtistFollowRepository;
import com.muzikapp.repository.UserRepository;
import com.muzikapp.security.AppUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Sanatçı takip etme / bırakma işlemleri. */
@Service
public class FollowService {

    private final ArtistFollowRepository followRepository;
    private final UserRepository userRepository;
    private final DeezerClient deezer;

    public FollowService(ArtistFollowRepository followRepository, UserRepository userRepository,
                         DeezerClient deezer) {
        this.followRepository = followRepository;
        this.userRepository = userRepository;
        this.deezer = deezer;
    }

    @Transactional(readOnly = true)
    public List<FollowDto> list(AppUserDetails me) {
        return followRepository.findByUserIdOrderByCreatedAtDesc(me.getId()).stream()
                .map(FollowService::toDto).toList();
    }

    @Transactional
    public FollowDto follow(Long deezerArtistId, AppUserDetails me) {
        if (followRepository.existsByUserIdAndDeezerArtistId(me.getId(), deezerArtistId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu sanatçıyı zaten takip ediyorsunuz");
        }
        // Sanatçı bilgisi Deezer'dan doğrulanarak alınır
        ArtistDto artist = deezer.getArtist(deezerArtistId);
        ArtistFollow f = new ArtistFollow(userRepository.getReferenceById(me.getId()),
                artist.id(), artist.name(), artist.picture());
        return toDto(followRepository.save(f));
    }

    @Transactional
    public void unfollow(Long deezerArtistId, AppUserDetails me) {
        ArtistFollow f = followRepository.findByUserIdAndDeezerArtistId(me.getId(), deezerArtistId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Takip kaydı bulunamadı"));
        followRepository.delete(f);
    }

    private static FollowDto toDto(ArtistFollow f) {
        return new FollowDto(f.getDeezerArtistId(), f.getArtistName(), f.getPictureUrl(), f.getCreatedAt());
    }
}
