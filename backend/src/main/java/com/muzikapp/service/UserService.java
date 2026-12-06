package com.muzikapp.service;

import com.muzikapp.dto.AuthDtos.RegisterRequest;
import com.muzikapp.entity.Role;
import com.muzikapp.entity.User;
import com.muzikapp.repository.ArtistFollowRepository;
import com.muzikapp.repository.PlaylistLikeRepository;
import com.muzikapp.repository.PlaylistRepository;
import com.muzikapp.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Kullanıcı iş mantığı. Controller'lar doğrudan repository'ye değil bu servise başvurur
 * (Controller -> Service -> Repository katman yapısı).
 * Bağımlılıklar constructor injection ile verilir; Spring bean'leri otomatik bağlar.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PlaylistRepository playlistRepository;
    private final PlaylistLikeRepository likeRepository;
    private final ArtistFollowRepository followRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PlaylistRepository playlistRepository,
                       PlaylistLikeRepository likeRepository,
                       ArtistFollowRepository followRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.playlistRepository = playlistRepository;
        this.likeRepository = likeRepository;
        this.followRepository = followRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** CREATE: yeni kullanıcı kaydı. Şifre BCrypt ile özetlenip saklanır. */
    @Transactional
    public User register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu kullanıcı adı zaten alınmış");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu e-posta zaten kayıtlı");
        }
        User user = new User(req.username(), req.email(),
                passwordEncoder.encode(req.password()), Role.USER);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kullanıcı bulunamadı"));
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /** UPDATE: yönetici bir kullanıcının rolünü değiştirir. */
    @Transactional
    public void changeRole(Long userId, Role role) {
        User user = getById(userId);
        user.setRole(role);
    }

    /**
     * DELETE: kullanıcıyı ve ona bağlı tüm kayıtları siler.
     * Yabancı anahtar kısıtları nedeniyle önce bağımlı kayıtlar silinir.
     */
    @Transactional
    public void delete(Long userId) {
        User user = getById(userId);
        likeRepository.deleteByUserId(userId);
        followRepository.deleteByUserId(userId);
        // Listeler silinince cascade ile içerikleri ve aldıkları beğeniler de silinir
        playlistRepository.deleteAll(playlistRepository.findByOwnerIdOrderByCreatedAtDesc(userId));
        userRepository.delete(user);
    }
}
