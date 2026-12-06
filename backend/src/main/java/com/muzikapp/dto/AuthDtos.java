package com.muzikapp.dto;

import com.muzikapp.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Kimlik doğrulama ile ilgili DTO'lar (Data Transfer Object).
 * Entity'ler doğrudan dışarı verilmez; istemciye yalnızca gereken alanlar gönderilir
 * (ör. şifre özeti asla JSON'a çıkmaz).
 */
public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "Kullanıcı adı zorunludur")
            @Size(min = 3, max = 50, message = "Kullanıcı adı 3-50 karakter olmalıdır")
            @Pattern(regexp = "^[a-zA-Z0-9_.]+$", message = "Kullanıcı adı yalnızca harf, rakam, _ ve . içerebilir")
            String username,

            @NotBlank(message = "E-posta zorunludur")
            @Email(message = "Geçerli bir e-posta giriniz")
            String email,

            @NotBlank(message = "Şifre zorunludur")
            @Size(min = 6, max = 100, message = "Şifre en az 6 karakter olmalıdır")
            String password) {
    }

    public record LoginRequest(
            @NotBlank(message = "Kullanıcı adı zorunludur") String username,
            @NotBlank(message = "Şifre zorunludur") String password) {
    }

    public record UserDto(Long id, String username, String email, String role) {
        public static UserDto from(User u) {
            return new UserDto(u.getId(), u.getUsername(), u.getEmail(), u.getRole().name());
        }
    }
}
