package com.vuz.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос аутентификации")
public class AuthRequest {
    
    @Schema(description = "Имя пользователя", example = "ivanov_i", required = true)
    private String username;
    
    @Schema(description = "Пароль", example = "ST001", required = true)
    private String password;
}