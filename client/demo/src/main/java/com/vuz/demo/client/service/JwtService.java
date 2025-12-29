package com.vuz.demo.client.service;

import java.util.Base64;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {
    
    private final ObjectMapper objectMapper;
    
    public String extractUsername(String token) {
        try {
            String payload = decodeJwtPayload(token);
            JsonNode payloadJson = objectMapper.readTree(payload);
            return payloadJson.get("sub").asText();
        } catch (Exception e) {
            log.error("Error extracting username from token: {}", e.getMessage());
            return null;
        }
    }
    
    public String extractRole(String token) {
        try {
            String payload = decodeJwtPayload(token);
            JsonNode payloadJson = objectMapper.readTree(payload);
            return payloadJson.get("role").asText();
        } catch (Exception e) {
            log.error("Error extracting role from token: {}", e.getMessage());
            return null;
        }
    }
    
    public String extractFullName(String token) {
        try {
            String payload = decodeJwtPayload(token);
            JsonNode payloadJson = objectMapper.readTree(payload);
            return payloadJson.get("fullName").asText();
        } catch (Exception e) {
            log.error("Error extracting full name from token: {}", e.getMessage());
            return null;
        }
    }
    
    public boolean isTokenExpired(String token) {
        try {
            String payload = decodeJwtPayload(token);
            JsonNode payloadJson = objectMapper.readTree(payload);
            long exp = payloadJson.get("exp").asLong() * 1000; // Конвертируем в миллисекунды
            return System.currentTimeMillis() > exp;
        } catch (Exception e) {
            log.error("Error checking token expiration: {}", e.getMessage());
            return true;
        }
    }
    
    private String decodeJwtPayload(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new IllegalArgumentException("Invalid JWT token");
            }
            
            String payload = parts[1];
            byte[] decodedBytes = Base64.getUrlDecoder().decode(payload);
            return new String(decodedBytes);
            
        } catch (Exception e) {
            log.error("Error decoding JWT payload: {}", e.getMessage());
            throw new RuntimeException("Invalid JWT token", e);
        }
    }
    
    public boolean validateTokenStructure(String token) {
        try {
            String[] parts = token.split("\\.");
            return parts.length == 3;
        } catch (Exception e) {
            return false;
        }
    }
}