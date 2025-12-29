package com.vuz.demo;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HelloController {
    
    @GetMapping("/")
    public String redirectToSwagger() {
        // Автоматический редирект на Swagger UI
        return "redirect:/swagger-ui/index.html";
    }
}