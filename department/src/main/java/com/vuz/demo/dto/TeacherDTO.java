package com.vuz.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Преподаватель (из University сервиса)")
public class TeacherDTO {
    
    @Schema(description = "ID преподавателя", example = "1")
    private Long id;
    
    @Schema(description = "Имя пользователя", example = "ivanov_i")
    private String username;
    
    @Schema(description = "Полное имя", example = "Иванов Иван Иванович")
    private String fullName;
    
    @Schema(description = "Табельный номер", example = "TE001")
    private String employeeNumber;
    
    @Schema(description = "Кафедра", example = "Информатика")
    private String department;
    
    @Schema(description = "Ученая степень", example = "Кандидат наук")
    private String academicDegree;
    
    @Schema(description = "Должность", example = "Доцент")
    private String position;
    
    @Schema(description = "Активен ли", example = "true")
    private Boolean isActive;
    
    @Schema(description = "Email", example = "ivanov@university.com")
    private String email;
    
    @Schema(description = "Максимум студентов для руководства", example = "5")
    private Integer maxStudents = 5;
}