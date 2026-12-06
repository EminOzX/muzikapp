package com.muzikapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Uygulamanın giriş noktası.
 * @SpringBootApplication = @Configuration + @EnableAutoConfiguration + @ComponentScan
 * Bu sınıfın paketi (com.muzikapp) ve alt paketleri taranır; @Service, @Controller,
 * @Repository gibi sınıflar otomatik olarak Spring bean'i hâline gelir.
 */
@SpringBootApplication
public class MuzikAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(MuzikAppApplication.class, args);
    }
}
