package com.muzikapp.controller;

import com.muzikapp.entity.Role;
import com.muzikapp.security.AppUserDetails;
import com.muzikapp.service.AdminService;
import com.muzikapp.service.PlaylistService;
import com.muzikapp.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Yönetici paneli — Thymeleaf ile sunucu tarafında oluşturulan (server-side rendering) sayfa.
 * Veriler Model nesnesine eklenir, templates/admin.html şablonu bunları HTML'e dönüştürür.
 * Erişim SecurityConfig'te "/admin/**" -> hasRole("ADMIN") ile kısıtlanmıştır.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final PlaylistService playlistService;

    public AdminController(AdminService adminService, UserService userService, PlaylistService playlistService) {
        this.adminService = adminService;
        this.userService = userService;
        this.playlistService = playlistService;
    }

    @GetMapping
    public String dashboard(Model model, @AuthenticationPrincipal AppUserDetails me) {
        model.addAttribute("stats", adminService.stats());
        model.addAttribute("users", adminService.users());
        model.addAttribute("playlists", adminService.playlists());
        model.addAttribute("meId", me.getId());
        return "admin";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id, @RequestParam Role role,
                             @AuthenticationPrincipal AppUserDetails me, RedirectAttributes ra) {
        if (id.equals(me.getId())) {
            ra.addFlashAttribute("error", "Kendi rolünüzü değiştiremezsiniz.");
        } else {
            userService.changeRole(id, role);
            ra.addFlashAttribute("message", "Kullanıcı rolü güncellendi.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me,
                             RedirectAttributes ra) {
        if (id.equals(me.getId())) {
            ra.addFlashAttribute("error", "Kendi hesabınızı silemezsiniz.");
        } else {
            userService.delete(id);
            ra.addFlashAttribute("message", "Kullanıcı ve tüm verileri silindi.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/playlists/{id}/delete")
    public String deletePlaylist(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me,
                                 RedirectAttributes ra) {
        playlistService.delete(id, me);
        ra.addFlashAttribute("message", "Çalma listesi kaldırıldı.");
        return "redirect:/admin";
    }
}
