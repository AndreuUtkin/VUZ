package com.vuz.demo.controller;

import com.vuz.demo.dto.TeacherDTO;
import com.vuz.demo.service.UniversitySyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/university/teachers")
@RequiredArgsConstructor
@Tag(name = "University Teachers", description = "Работа с преподавателями из University сервиса")
public class UniversityTeacherController {
    
    private final UniversitySyncService universitySyncService;
    
    @GetMapping
    @Operation(summary = "Получить всех преподавателей", description = "Получает список преподавателей из University сервиса")
    public ResponseEntity<List<TeacherDTO>> getAllTeachers() {
        return ResponseEntity.ok(universitySyncService.getAllTeachers());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Получить преподавателя по ID", description = "Получает информацию о преподавателе по ID из University сервиса")
    public ResponseEntity<TeacherDTO> getTeacherById(
            @Parameter(description = "ID преподавателя") @PathVariable Long id) {
        return ResponseEntity.ok(universitySyncService.getTeacherById(id));
    }
    
    @GetMapping("/username/{username}")
    @Operation(summary = "Получить преподавателя по имени пользователя", description = "Получает информацию о преподавателе по username из University сервиса")
    public ResponseEntity<TeacherDTO> getTeacherByUsername(
            @Parameter(description = "Имя пользователя преподавателя") @PathVariable String username) {
        return ResponseEntity.ok(universitySyncService.getTeacherByUsername(username));
    }
    
    @GetMapping("/department/{department}")
    @Operation(summary = "Получить преподавателей по кафедре", description = "Получает список преподавателей по кафедре из University сервиса")
    public ResponseEntity<List<TeacherDTO>> getTeachersByDepartment(
            @Parameter(description = "Название кафедры") @PathVariable String department) {
        return ResponseEntity.ok(universitySyncService.getTeachersByDepartment(department));
    }
    
    @GetMapping("/exists/{teacherId}")
    @Operation(summary = "Проверить существование преподавателя", description = "Проверяет, существует ли преподаватель в University сервисе")
    public ResponseEntity<Boolean> teacherExists(
            @Parameter(description = "ID преподавателя") @PathVariable Long teacherId) {
        return ResponseEntity.ok(universitySyncService.teacherExists(teacherId));
    }
}