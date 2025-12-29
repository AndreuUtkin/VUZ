package com.vuz.demo.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.vuz.demo.security.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;
    
    @Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(auth -> auth
            // === ВСЕ пути Swagger/OpenAPI ===
            .requestMatchers(
                "/",                               // Главная страница
                "/index.html",                     // HTML страница
                "/swagger-ui/**",                  // Swagger UI ресурсы
                "/swagger-ui.html",                // Основная страница Swagger UI
                "/v3/api-docs/**",                 // OpenAPI JSON
                "/api-docs/**",                    // Альтернативный путь
                "/api-docs.yaml",                  // YAML документация
                "/swagger-resources/**",           // Ресурсы Swagger
                "/swagger-resources",              // Ресурсы Swagger
                "/configuration/ui",               // Конфигурация UI
                "/configuration/security",         // Конфигурация безопасности
                "/webjars/**",                     // WebJars ресурсы
                "/favicon.ico",                    // Favicon
                "/error"                           // Страница ошибок
            ).permitAll()
            
            // === Аутентификация ===
            .requestMatchers("/api/auth/**").permitAll()
            
            // === Тестовые endpoints ===
            .requestMatchers("/stats").permitAll()  // Статистика gRPC
            
            // === Проверка здоровья ===
            .requestMatchers("/actuator/health").permitAll()
            
            // === API с ролевым доступом ===
            .requestMatchers(
                "/api/diploma-topics/**",
                "/api/courses/**"
            ).hasAnyRole("STUDENT", "TEACHER", "ADMIN")
            
            // === API для преподавателей ===
            .requestMatchers(
                "/api/teachers/**"
            ).hasAnyRole("TEACHER", "ADMIN")
            
            // === Все остальные запросы требуют аутентификации ===
            .anyRequest().authenticated()
        )
        .sessionManagement(session -> session
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        )
        .authenticationProvider(authenticationProvider())
        .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
    
    return http.build();
}
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:8080", "http://localhost:8081"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
    
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
    
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    
     @Bean
    public PasswordEncoder passwordEncoder() {
        // ВРЕМЕННО: NoOpPasswordEncoder - принимает любой пароль как есть
        // В реальном приложении используйте BCryptPasswordEncoder!
        return NoOpPasswordEncoder.getInstance();
    }
}