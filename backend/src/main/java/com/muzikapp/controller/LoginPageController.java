package com.muzikapp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Thymeleaf ile sunucu tarafında oluşturulan giriş sayfası (yönetici paneli için).
 * @Controller (RestController değil): dönen String bir şablon adıdır -> templates/login.html
 */
@Controller
public class LoginPageController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
