package com.muzikapp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * React uygulaması derlendikten sonra static/app klasörüne kopyalanır.
 * Kök adres ve /app istekleri React'in index.html dosyasına yönlendirilir.
 * React içinde HashRouter kullanıldığı için (/app/#/...) ek yönlendirme gerekmez.
 */
@Controller
public class SpaController {

    @GetMapping({"/", "/app", "/app/"})
    public String index() {
        return "forward:/app/index.html";
    }
}
