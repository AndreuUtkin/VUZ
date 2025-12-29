package com.vuz.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ответ аутентификации")
public class AuthResponse {
    
    @Schema(description = "JWT токен", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;
    
    @Schema(description = "Тип токена", example = "Bearer")
    private String type = "Bearer";
    
    @Schema(description = "Имя пользователя", example = "ivanov_i")
    private String username;
    
    @Schema(description = "Роль", example = "STUDENT")
    private String role;
    
    @Schema(description = "Полное имя", example = "Иванов Иван Иванович")
    private String fullName;
    
    @Schema(description = "ID пользователя (studentId или teacherId)", example = "123")
    private Long userId;
}