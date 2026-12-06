package com.muzikapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Güvenlik yapılandırması.
 *
 * Kimlik doğrulama oturum (HTTP session) tabanlıdır: giriş yapan kullanıcının bilgisi
 * sunucudaki oturumda tutulur, tarayıcı JSESSIONID çerezini gönderir.
 * React (JSON ile /api/auth/login) ve Thymeleaf (form ile /login) aynı oturumu paylaşır.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /** Oturum açan kullanıcının SecurityContext'ini HTTP oturumunda saklar. */
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   SecurityContextRepository contextRepository) throws Exception {
        // CSRF: token "XSRF-TOKEN" çerezine yazılır; React bunu okuyup "X-XSRF-TOKEN"
        // başlığında geri gönderir. Thymeleaf formlarına gizli alan olarak otomatik eklenir.
        CsrfTokenRequestAttributeHandler csrfHandler = new CsrfTokenRequestAttributeHandler();
        csrfHandler.setCsrfRequestAttributeName(null); // token her istekte üretilsin, çerez hep hazır olsun

        http
            .securityContext(sc -> sc.securityContextRepository(contextRepository))
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(csrfHandler))
            .authorizeHttpRequests(auth -> auth
                // Herkese açık: React uygulamasının dosyaları, giriş/kayıt, paylaşım sayfası
                .requestMatchers("/", "/index.html", "/app/**", "/assets/**", "/favicon.ico",
                                 "/css/**", "/login", "/error").permitAll()
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/share/**").permitAll()
                // Yalnızca yönetici
                .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
                // Diğer tüm API'ler giriş gerektirir
                .requestMatchers("/api/**").authenticated()
                .anyRequest().authenticated())
            // Thymeleaf yönetici paneli için form tabanlı giriş
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/admin", true)
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout"))
            // /api/** isteklerinde giriş yoksa login sayfasına yönlendirme yerine 401 dön
            .exceptionHandling(ex -> ex
                .defaultAuthenticationEntryPointFor(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                    new AntPathRequestMatcher("/api/**")));

        return http.build();
    }
}
