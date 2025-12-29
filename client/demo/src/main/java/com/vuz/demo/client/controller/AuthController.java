package com.vuz.demo.client.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.vuz.demo.client.service.AuthService;
import com.vuz.demo.client.service.DepartmentApiClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    private final DepartmentApiClient departmentApiClient;
    
    @GetMapping("/login")
    public String loginPage(
            @RequestParam(required = false) Boolean error,
            @RequestParam(required = false) Boolean expired,
            Model model) {
        
        model.addAttribute("title", "Вход - Department Client");
        
        if (Boolean.TRUE.equals(error)) {
            model.addAttribute("error", "Неверные учетные данные");
        }
        
        if (Boolean.TRUE.equals(expired)) {
            model.addAttribute("error", "Сессия истекла. Пожалуйста, войдите снова.");
        }
        
        // Проверяем доступность Department Service
        boolean serviceAvailable = departmentApiClient.isServiceAvailable();
        model.addAttribute("serviceAvailable", serviceAvailable);
        
        if (!serviceAvailable) {
            model.addAttribute("warning", "Department Service недоступен. Проверьте подключение.");
        }
        
        return "login";
    }
    
    @PostMapping("/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            Model model) {
        
        log.info("Login attempt for user: {}", username);
        
        try {
            boolean success = authService.login(username, password);
            
            if (success) {
                log.info("Login successful for user: {}", username);
                return "redirect:/dashboard";
            } else {
                log.warn("Login failed for user: {}", username);
                model.addAttribute("error", "Неверные учетные данные");
                model.addAttribute("username", username);
                return "login";
            }
        } catch (Exception e) {
            log.error("Login error for user {}: {}", username, e.getMessage(), e);
            model.addAttribute("error", "Ошибка подключения к сервису: " + e.getMessage());
            model.addAttribute("username", username);
            return "login";
        }
    }
    
    @GetMapping("/logout")
    public String logout() {
        String username = authService.getCurrentUsername();
        log.info("Logging out user: {}", username);
        authService.logout();
        return "redirect:/login?expired=true";
    }
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        if (!authService.isAuthenticated()) {
            return "redirect:/login?expired=true";
        }
        
        model.addAttribute("title", "Панель управления");
        model.addAttribute("username", authService.getCurrentUsername());
        model.addAttribute("role", authService.getCurrentRole());
        model.addAttribute("fullName", authService.getCurrentFullName());
        
        // Проверяем соединение с Department Service
        boolean serviceConnected = authService.isDepartmentServiceAvailable();
        model.addAttribute("serviceConnected", serviceConnected);
        
        if (!serviceConnected) {
            model.addAttribute("warning", "Потеряно соединение с Department Service");
        }
        
        return "dashboard";
    }
    
    @GetMapping("/")
    public String home() {
        if (authService.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        return "redirect:/login";
    }
    
    @GetMapping("/status")
    public String status(Model model) {
        boolean authenticated = authService.isAuthenticated();
        boolean serviceAvailable = departmentApiClient.isServiceAvailable();
        
        model.addAttribute("authenticated", authenticated);
        model.addAttribute("serviceAvailable", serviceAvailable);
        
        if (authenticated) {
            model.addAttribute("username", authService.getCurrentUsername());
            model.addAttribute("role", authService.getCurrentRole());
        }
        
        return "status";
    }
}