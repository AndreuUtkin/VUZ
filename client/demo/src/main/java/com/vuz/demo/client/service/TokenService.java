package com.vuz.demo.client.service;

import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {
    
    private final HttpSession session;
    private static final String TOKEN_KEY = "auth_token";
    
    public String getToken() {
        String token = (String) session.getAttribute(TOKEN_KEY);
        if (token == null) {
            log.debug("No token found in session");
        }
        return token;
    }
    
    public void setToken(String token) {
        if (token != null && !token.isEmpty()) {
            session.setAttribute(TOKEN_KEY, token);
            log.debug("Token saved to session");
        }
    }
    
    public void clearToken() {
        session.removeAttribute(TOKEN_KEY);
        log.debug("Token cleared from session");
    }
    
    public boolean hasToken() {
        return getToken() != null && !getToken().isEmpty();
    }
    
    public boolean isValid() {
        try {
            String token = getToken();
            if (token == null || token.isEmpty()) {
                return false;
            }
            
            // Проверяем базовую структуру JWT токена
            String[] parts = token.split("\\.");
            return parts.length == 3;
            
        } catch (Exception e) {
            log.debug("Token validation error: {}", e.getMessage());
            return false;
        }
    }
}