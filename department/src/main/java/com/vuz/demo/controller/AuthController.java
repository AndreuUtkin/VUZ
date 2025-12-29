package com.vuz.demo.controller;

import com.vuz.demo.dto.AuthRequest;
import com.vuz.demo.dto.AuthResponse;
import com.vuz.demo.model.AuthUser;
import com.vuz.demo.service.AuthService;
import com.vuz.demo.service.JwtService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Аутентификация и управление токенами")
@Slf4j
public class AuthController {
    
    private final AuthService authService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    
    @PostMapping("/login")
    @Operation(summary = "Вход в систему", description = "Аутентификация пользователя и получение JWT токена")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());
        
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        AuthUser authUser = (AuthUser) userDetails;
        
        // Генерируем токен с userId
        String token = jwtService.generateToken(
            authUser.getUsername(),
            authUser.getRole(),
            authUser.getFullName(),
            authUser.getUserId()
        );
        
        AuthResponse response = new AuthResponse(
            token,
            "Bearer",
            authUser.getUsername(),
            authUser.getRole(),
            authUser.getFullName(),
            authUser.getUserId() // Добавляем userId в ответ
        );
        
        log.info("Login successful for user: {} (ID: {}, Role: {})", 
                 authUser.getUsername(), authUser.getUserId(), authUser.getRole());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/validate")
    @Operation(summary = "Проверка токена", description = "Проверяет валидность JWT токена")
    public ResponseEntity<AuthResponse> validateToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            String username = jwtService.extractUsername(token);
            String role = jwtService.extractRole(token);
            String fullName = jwtService.extractFullName(token);
            Long userId = jwtService.extractUserId(token); // Извлекаем userId
            
            UserDetails userDetails = authService.loadUserByUsername(username);
            
            if (jwtService.validateToken(token, userDetails)) {
                AuthResponse response = new AuthResponse(
                    token,
                    "Bearer",
                    username,
                    role,
                    fullName,
                    userId
                );
                return ResponseEntity.ok(response);
            }
        }
        return ResponseEntity.status(401).build();
    }
    
    @GetMapping("/me")
    @Operation(summary = "Информация о текущем пользователе", description = "Возвращает информацию о текущем аутентифицированном пользователе")
    public ResponseEntity<AuthResponse> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            String username = jwtService.extractUsername(token);
            String role = jwtService.extractRole(token);
            String fullName = jwtService.extractFullName(token);
            Long userId = jwtService.extractUserId(token); // Извлекаем userId
            
            AuthResponse response = new AuthResponse(
                null, // Не возвращаем токен
                null,
                username,
                role,
                fullName,
                userId
            );
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(401).build();
    }
}