package com.muzikapp.controller;

import com.muzikapp.service.PlaylistService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Herkese açık bir çalma listesinin paylaşım sayfası (Thymeleaf, giriş gerektirmez).
 * Bağlantıyı alan kişi uygulamaya üye olmadan listeyi görebilir.
 */
@Controller
public class ShareController {

    private final PlaylistService playlistService;

    public ShareController(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }

    @GetMapping("/share/playlists/{id}")
    public String share(@PathVariable Long id, Model model) {
        model.addAttribute("playlist", playlistService.getPublic(id));
        return "share";
    }
}
