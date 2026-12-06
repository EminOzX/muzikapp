package com.muzikapp.controller;

import com.muzikapp.dto.AuthDtos.LoginRequest;
import com.muzikapp.dto.AuthDtos.RegisterRequest;
import com.muzikapp.dto.AuthDtos.UserDto;
import com.muzikapp.entity.User;
import com.muzikapp.security.AppUserDetails;
import com.muzikapp.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

/**
 * React arayüzünün kullandığı giriş / kayıt / çıkış uç noktaları (REST API).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager,
                          SecurityContextRepository securityContextRepository,
                          UserService userService) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequest req,
                                            HttpServletRequest request, HttpServletResponse response) {
        User user = userService.register(req);
        // Kayıttan sonra kullanıcı otomatik olarak giriş yapmış olur
        authenticate(req.username(), req.password(), request, response);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserDto.from(user));
    }

    @PostMapping("/login")
    public UserDto login(@Valid @RequestBody LoginRequest req,
                         HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = authenticate(req.username(), req.password(), request, response);
        AppUserDetails principal = (AppUserDetails) auth.getPrincipal();
        return UserDto.from(userService.getById(principal.getId()));
    }

    /** Oturumdaki kullanıcıyı döner; giriş yoksa 401. React açılışta bunu çağırır. */
    @GetMapping("/me")
    public ResponseEntity<UserDto> me(@AuthenticationPrincipal AppUserDetails principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(UserDto.from(userService.getById(principal.getId())));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response,
                                       Authentication authentication) {
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return ResponseEntity.noContent().build();
    }

    /**
     * Kullanıcı adı/şifreyi AuthenticationManager ile doğrular (BCrypt karşılaştırması burada yapılır),
     * başarılıysa SecurityContext'i oluşturup HTTP oturumuna kaydeder.
     */
    private Authentication authenticate(String username, String password,
                                        HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));

        // Oturum sabitleme (session fixation) saldırısına karşı oturum kimliğini yenile
        request.getSession(true);
        request.changeSessionId();

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
        return auth;
    }
}
