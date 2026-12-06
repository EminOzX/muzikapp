package com.muzikapp.repository;

import com.muzikapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data JPA: arayüzü tanımlamak yeterli, uygulama (implementation) çalışma anında
 * Spring tarafından üretilir. Metot adları SQL sorgusuna çevrilir
 * (ör. findByUsername -> SELECT * FROM users WHERE username = ?).
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
