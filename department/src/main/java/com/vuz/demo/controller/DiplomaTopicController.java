package com.vuz.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vuz.demo.dto.TeacherDTO;
import com.vuz.demo.entity.DiplomaTopic;
import com.vuz.demo.service.DiplomaTopicService;
import com.vuz.demo.service.UniversitySyncService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/diploma-topics")
@RequiredArgsConstructor
@Tag(name = "Diploma Topics", description = "Управление темами дипломных работ")
public class DiplomaTopicController {
    
    private final DiplomaTopicService topicService;
    private final UniversitySyncService universitySyncService;
    
    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
    
    private boolean isTeacher() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"));
    }
    
    /**
     * Получает ID преподавателя по username из University Service
     */
    private Long getCurrentTeacherId() {
        String username = getCurrentUsername();
        log.info("Getting teacher ID for username: {}", username);
        
        try {
            TeacherDTO teacher = universitySyncService.getTeacherByUsername(username);
            if (teacher != null) {
                log.info("Found teacher: ID={}, FullName={}", teacher.getId(), teacher.getFullName());
                return teacher.getId();
            } else {
                log.warn("Teacher not found in University Service: {}", username);
                return null;
            }
        } catch (Exception e) {
            log.error("Error getting teacher ID for {}: {}", username, e.getMessage());
            return null;
        }
    }
    
    /**
     * Получает информацию о текущем преподавателе
     */
    private TeacherDTO getCurrentTeacher() {
        String username = getCurrentUsername();
        try {
            return universitySyncService.getTeacherByUsername(username);
        } catch (Exception e) {
            log.error("Error getting current teacher: {}", e.getMessage());
            return null;
        }
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    @Operation(summary = "Получить все темы", description = "Возвращает список всех активных тем дипломных работ")
    public ResponseEntity<List<DiplomaTopic>> getAllTopics() {
        log.info("Getting all diploma topics for user: {}", getCurrentUsername());
        return ResponseEntity.ok(topicService.getAllTopics());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    @Operation(summary = "Получить тему по ID", description = "Возвращает информацию о теме дипломной работы по ID")
    public ResponseEntity<DiplomaTopic> getTopicById(
            @Parameter(description = "ID темы") @PathVariable Long id) {
        log.info("Getting diploma topic {} for user: {}", id, getCurrentUsername());
        
        try {
            DiplomaTopic topic = topicService.getTopicById(id);
            return ResponseEntity.ok(topic);
        } catch (Exception e) {
            log.error("Error getting topic {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Создать новую тему", description = "Студент создает новую тему дипломной работы")
    public ResponseEntity<DiplomaTopic> createTopic(
            @Parameter(description = "Данные темы") @RequestBody DiplomaTopic topic) {
        String username = getCurrentUsername();
        log.info("Creating new diploma topic for student: {}", username);
        
        // Устанавливаем текущего студента как автора
        topic.setStudentUsername(username);
        
        try {
            DiplomaTopic createdTopic = topicService.createTopic(topic);
            log.info("Diploma topic created successfully: ID={}", createdTopic.getId());
            return ResponseEntity.ok(createdTopic);
        } catch (Exception e) {
            log.error("Error creating diploma topic: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }
    
    @PostMapping("/{topicId}/interest")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Отметить интерес преподавателя", description = "Преподаватель отмечает, что тема ему интересна")
    public ResponseEntity<DiplomaTopic> addInterestedTeacher(
            @Parameter(description = "ID темы") @PathVariable Long topicId) {
        
        String teacherUsername = getCurrentUsername();
        log.info("Teacher {} showing interest in topic {}", teacherUsername, topicId);
        
        try {
            // Получаем ID преподавателя из University Service
            Long teacherId = getCurrentTeacherId();
            
            if (teacherId == null) {
                log.error("Teacher ID not found for username: {}", teacherUsername);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
            }
            
            // Проверяем, существует ли преподаватель в University Service
            TeacherDTO teacher = getCurrentTeacher();
            if (teacher == null || !teacher.getIsActive()) {
                log.error("Teacher not found or inactive: {}", teacherUsername);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
            }
            
            log.info("Adding teacher interest: TeacherID={}, TopicID={}", teacherId, topicId);
            DiplomaTopic updatedTopic = topicService.addInterestedTeacher(topicId, teacherId);
            
            return ResponseEntity.ok(updatedTopic);
            
        } catch (Exception e) {
            log.error("Error adding teacher interest for topic {}: {}", topicId, e.getMessage(), e);
            
            // Более понятные сообщения об ошибках
            String errorMessage = e.getMessage();
            if (errorMessage.contains("Teacher not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
            } else if (errorMessage.contains("Topic not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
            }
        }
    }
    
    @PostMapping("/{topicId}/select-supervisor/{teacherId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Выбрать руководителя", description = "Студент выбирает руководителя из заинтересованных преподавателей")
    public ResponseEntity<DiplomaTopic> selectSupervisor(
            @Parameter(description = "ID темы") @PathVariable Long topicId,
            @Parameter(description = "ID преподавателя") @PathVariable Long teacherId) {
        
        String studentUsername = getCurrentUsername();
        log.info("Student {} selecting supervisor {} for topic {}", 
                 studentUsername, teacherId, topicId);
        
        try {
            // Проверяем, что текущий студент - автор темы
            DiplomaTopic topic = topicService.getTopicById(topicId);
            if (!topic.getStudentUsername().equals(studentUsername)) {
                log.warn("Student {} is not the author of topic {}", studentUsername, topicId);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            // Выбираем руководителя
            DiplomaTopic updatedTopic = topicService.selectSupervisor(topicId, teacherId);
            log.info("Supervisor selected successfully for topic {}", topicId);
            
            return ResponseEntity.ok(updatedTopic);
            
        } catch (Exception e) {
            log.error("Error selecting supervisor for topic {}: {}", topicId, e.getMessage());
            
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            } else if (e.getMessage().contains("not interested")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }
    }
    
    @GetMapping("/my-topics")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    @Operation(summary = "Получить мои темы", description = "Возвращает темы текущего пользователя")
    public ResponseEntity<List<DiplomaTopic>> getMyTopics() {
        String username = getCurrentUsername();
        log.info("Getting topics for user: {}", username);
        
        try {
            if (isTeacher()) {
                // Для преподавателя получаем teacherId по username
                Long teacherId = getCurrentTeacherId();
                
                if (teacherId == null) {
                    log.warn("Teacher ID not found for username: {}", username);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
                }
                
                log.info("Getting topics for teacher ID: {}", teacherId);
                List<DiplomaTopic> topics = topicService.getTopicsByTeacher(teacherId);
                return ResponseEntity.ok(topics);
                
            } else {
                // Для студента
                log.info("Getting topics for student: {}", username);
                List<DiplomaTopic> topics = topicService.getTopicsByStudent(username);
                return ResponseEntity.ok(topics);
            }
            
        } catch (Exception e) {
            log.error("Error getting topics for user {}: {}", username, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/teacher/topics")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Получить темы для руководства", description = "Возвращает темы, где преподаватель выбран руководителем")
    public ResponseEntity<List<DiplomaTopic>> getTopicsForSupervision() {
        String username = getCurrentUsername();
        log.info("Getting supervision topics for teacher: {}", username);
        
        try {
            Long teacherId = getCurrentTeacherId();
            
            if (teacherId == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            
            List<DiplomaTopic> topics = topicService.getTopicsBySupervisor(teacherId);
            return ResponseEntity.ok(topics);
            
        } catch (Exception e) {
            log.error("Error getting supervision topics: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping("/{topicId}/status/{status}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    @Operation(summary = "Изменить статус темы", description = "Изменяет статус темы дипломной работы")
    public ResponseEntity<DiplomaTopic> updateTopicStatus(
            @Parameter(description = "ID темы") @PathVariable Long topicId,
            @Parameter(description = "Новый статус") @PathVariable DiplomaTopic.TopicStatus status) {
        
        String username = getCurrentUsername();
        log.info("User {} updating status of topic {} to {}", username, topicId, status);
        
        try {
            DiplomaTopic updatedTopic = topicService.updateTopicStatus(topicId, status);
            return ResponseEntity.ok(updatedTopic);
            
        } catch (Exception e) {
            log.error("Error updating topic status: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}