package com.vuz.demo.controller;

import com.vuz.demo.entity.Course;
import com.vuz.demo.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@Tag(name = "Courses", description = "Управление учебными курсами")
public class CourseController {
    
    private final CourseService courseService;
    
    @GetMapping
    @Operation(summary = "Получить все курсы", description = "Возвращает список всех активных курсов")
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Получить курс по ID", description = "Возвращает информацию о курсе по его ID")
    public ResponseEntity<Course> getCourseById(
            @Parameter(description = "ID курса") @PathVariable Long id) {
        return courseService.getCourseById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    @Operation(summary = "Создать новый курс", description = "Создает новый учебный курс")
    public ResponseEntity<Course> createCourse(
            @Parameter(description = "Данные курса") @RequestBody Course course) {
        return ResponseEntity.ok(courseService.createCourse(course));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Обновить курс", description = "Обновляет информацию о курсе")
    public ResponseEntity<Course> updateCourse(
            @Parameter(description = "ID курса") @PathVariable Long id,
            @Parameter(description = "Обновленные данные курса") @RequestBody Course courseDetails) {
        return ResponseEntity.ok(courseService.updateCourse(id, courseDetails));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить курс", description = "Деактивирует курс")
    public ResponseEntity<Void> deleteCourse(
            @Parameter(description = "ID курса") @PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/group/{groupName}")
    @Operation(summary = "Получить курсы по группе", description = "Возвращает курсы для указанной группы")
    public ResponseEntity<List<Course>> getCoursesByGroup(
            @Parameter(description = "Название группы") @PathVariable String groupName) {
        return ResponseEntity.ok(courseService.getCoursesByGroup(groupName));
    }
    
    @GetMapping("/teacher/{teacherId}")
    @Operation(summary = "Получить курсы преподавателя", description = "Возвращает курсы, которые ведет преподаватель")
    public ResponseEntity<List<Course>> getCoursesByTeacher(
            @Parameter(description = "ID преподавателя") @PathVariable Long teacherId) {
        return ResponseEntity.ok(courseService.getCoursesByTeacher(teacherId));
    }
}