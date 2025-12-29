package com.vuz.demo.client.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final RestTemplate restTemplate;
    private final HttpSession session;
    private final ObjectMapper objectMapper;
    private final TokenService tokenService;
    
    private static final String DEPARTMENT_SERVICE_URL = "http://localhost:8080";
    private static final String TOKEN_KEY = "auth_token";
    private static final String USERNAME_KEY = "username";
    private static final String ROLE_KEY = "role";
    private static final String FULL_NAME_KEY = "full_name";
    
    public boolean login(String username, String password) {
        try {
            String url = DEPARTMENT_SERVICE_URL + "/api/auth/login";
            
            log.info("Attempting login to: {}", url);
            
            // Создаем JSON запрос
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("username", username);
            requestBody.put("password", password);
            
            String requestBodyJson = objectMapper.writeValueAsString(requestBody);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> request = new HttpEntity<>(requestBodyJson, headers);
            
            // Отправляем запрос
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            
            log.info("Response status: {}", response.getStatusCode());
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // Парсим ответ
                JsonNode jsonResponse = objectMapper.readTree(response.getBody());
                
                // Извлекаем данные
                String token = jsonResponse.get("token").asText();
                String responseUsername = jsonResponse.get("username").asText();
                String role = jsonResponse.get("role").asText();
                String fullName = jsonResponse.get("fullName").asText();
                
                // Сохраняем данные в сессии
                session.setAttribute("auth_token", token);
                session.setAttribute("username", responseUsername);
                session.setAttribute("role", role);
                session.setAttribute("full_name", fullName);
                
                // Также сохраняем в TokenService
                tokenService.setToken(token);
                
                log.info("Login successful for user: {} ({})", responseUsername, role);
                return true;
            } else {
                log.error("Login failed. Status: {}, Body: {}", 
                    response.getStatusCode(), response.getBody());
                return false;
            }
        } catch (Exception e) {
            log.error("Login error for user {}: {}", username, e.getMessage(), e);
            return false;
        }
    }   
    
    
    public void logout() {
        log.info("Logging out user: {}", getCurrentUsername());
        session.invalidate();
        tokenService.clearToken();
    }
    
    public boolean isAuthenticated() {
        return session.getAttribute(TOKEN_KEY) != null && tokenService.hasToken();
    }
    
    public String getToken() {
        return (String) session.getAttribute(TOKEN_KEY);
    }
    
    public String getCurrentUsername() {
        return (String) session.getAttribute(USERNAME_KEY);
    }
    
    public String getCurrentRole() {
        return (String) session.getAttribute(ROLE_KEY);
    }
    
    public String getCurrentFullName() {
        return (String) session.getAttribute(FULL_NAME_KEY);
    }
    
    // Проверка доступности Department Service
    public boolean isDepartmentServiceAvailable() {
        try {
            String url = DEPARTMENT_SERVICE_URL + "/api/auth/me";
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + getToken());
            HttpEntity<String> request = new HttpEntity<>(headers);
            
            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, request, String.class
            );
            
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.debug("Department service check failed: {}", e.getMessage());
            return false;
        }
    }
}