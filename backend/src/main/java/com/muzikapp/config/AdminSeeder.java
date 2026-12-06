package com.muzikapp.config;

import com.muzikapp.entity.Role;
import com.muzikapp.entity.User;
import com.muzikapp.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Uygulama ilk açıldığında hiç yönetici yoksa bir yönetici hesabı oluşturur.
 * Bilgiler application.properties / ortam değişkenlerinden okunur (@Value).
 */
@Component
public class AdminSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;
    private final String email;

    public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       @Value("${app.admin.username}") String username,
                       @Value("${app.admin.password}") String password,
                       @Value("${app.admin.email}") String email) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
        this.email = email;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername(username)) {
            userRepository.save(new User(username, email, passwordEncoder.encode(password), Role.ADMIN));
            log.info("Yönetici hesabı oluşturuldu: {}", username);
        }
    }
}
