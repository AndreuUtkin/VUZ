package com.vuz.demo.client.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vuz.demo.client.service.AuthService;
import com.vuz.demo.client.service.DepartmentApiClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/teachers")
@RequiredArgsConstructor
public class TeacherController {
    
    private final DepartmentApiClient departmentApiClient;
    private final AuthService authService;
    private final ObjectMapper objectMapper;
    
    @GetMapping
    public String getAllTeachers(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String academicDegree,
            Model model) {
        
        if (!authService.isAuthenticated()) {
            return "redirect:/login";
        }
        
        model.addAttribute("title", "Преподаватели");
        model.addAttribute("username", authService.getCurrentUsername());
        model.addAttribute("role", authService.getCurrentRole());
        model.addAttribute("department", department);
        model.addAttribute("position", position);
        model.addAttribute("academicDegree", academicDegree);
        
        try {
            // Используем getTeachers() вместо getUniversityTeachers()
            ResponseEntity<String> response = departmentApiClient.getTeachers();
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode teachersJson = objectMapper.readTree(response.getBody());
                
                // Конвертируем JsonNode в List<Map> для Thymeleaf
                List<Map<String, Object>> teachers = new ArrayList<>();
                List<Map<String, Object>> filteredTeachers = new ArrayList<>();
                
                for (JsonNode teacherNode : teachersJson) {
                    Map<String, Object> teacher = convertJsonNodeToMap(teacherNode);
                    teachers.add(teacher);
                    
                    // Фильтрация
                    boolean matches = true;
                    
                    if (department != null && !department.isEmpty()) {
                        String teacherDept = teacher.get("department") != null ? 
                            teacher.get("department").toString() : "";
                        matches = matches && teacherDept.toLowerCase().contains(department.toLowerCase());
                    }
                    
                    if (position != null && !position.isEmpty()) {
                        String teacherPos = teacher.get("position") != null ? 
                            teacher.get("position").toString() : "";
                        matches = matches && teacherPos.toLowerCase().contains(position.toLowerCase());
                    }
                    
                    if (academicDegree != null && !academicDegree.isEmpty()) {
                        String teacherDegree = teacher.get("academicDegree") != null ? 
                            teacher.get("academicDegree").toString() : "";
                        matches = matches && teacherDegree.toLowerCase().contains(academicDegree.toLowerCase());
                    }
                    
                    if (matches) {
                        filteredTeachers.add(teacher);
                    }
                }
                
                // Используем filteredTeachers для отображения
                model.addAttribute("teachers", filteredTeachers);
                model.addAttribute("totalCount", teachers.size());
                model.addAttribute("filteredCount", filteredTeachers.size());
                
            } else {
                model.addAttribute("error", "Не удалось загрузить список преподавателей");
                model.addAttribute("teachers", new ArrayList<>());
            }
            
        } catch (Exception e) {
            log.error("Error loading teachers: {}", e.getMessage(), e);
            model.addAttribute("error", "Ошибка загрузки преподавателей: " + e.getMessage());
            model.addAttribute("teachers", new ArrayList<>());
        }
        
        return "teachers";
    }
    
    @GetMapping("/{id}")
    public String getTeacherById(@PathVariable Long id, Model model) {
        if (!authService.isAuthenticated()) {
            return "redirect:/login";
        }
        
        model.addAttribute("title", "Преподаватель");
        model.addAttribute("username", authService.getCurrentUsername());
        model.addAttribute("role", authService.getCurrentRole());
        
        try {
            ResponseEntity<String> response = departmentApiClient.getTeacherById(id);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode teacherJson = objectMapper.readTree(response.getBody());
                Map<String, Object> teacher = convertJsonNodeToMap(teacherJson);
                model.addAttribute("teacher", teacher);
                
            } else {
                model.addAttribute("error", "Преподаватель не найден");
                return "redirect:/teachers";
            }
            
        } catch (Exception e) {
            log.error("Error loading teacher {}: {}", id, e.getMessage());
            model.addAttribute("error", "Ошибка загрузки преподавателя: " + e.getMessage());
            return "redirect:/teachers";
        }
        
        return "teacher-details";
    }
    
    // Вспомогательный метод для конвертации JsonNode в Map
    private Map<String, Object> convertJsonNodeToMap(JsonNode node) {
        Map<String, Object> map = new HashMap<>();
        
        if (node.has("id")) map.put("id", node.get("id").asLong());
        if (node.has("fullName")) map.put("fullName", node.get("fullName").asText());
        if (node.has("username")) map.put("username", node.get("username").asText());
        if (node.has("employeeNumber")) map.put("employeeNumber", node.get("employeeNumber").asText());
        if (node.has("department")) map.put("department", node.get("department").asText());
        if (node.has("position")) map.put("position", node.get("position").asText());
        if (node.has("academicDegree")) map.put("academicDegree", node.get("academicDegree").asText());
        if (node.has("email")) map.put("email", node.get("email").asText());
        if (node.has("isActive")) map.put("isActive", node.get("isActive").asBoolean());
        if (node.has("maxStudents")) map.put("maxStudents", node.get("maxStudents").asInt());
        
        return map;
    }
    
    @GetMapping("/search")
    public String searchTeachers(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String academicDegree,
            Model model) {
        
        // Перенаправляем на основной endpoint с параметрами
        StringBuilder redirectUrl = new StringBuilder("/teachers");
        boolean hasParams = false;
        
        if (department != null && !department.isEmpty()) {
            redirectUrl.append(hasParams ? "&" : "?").append("department=").append(department);
            hasParams = true;
        }
        
        if (position != null && !position.isEmpty()) {
            redirectUrl.append(hasParams ? "&" : "?").append("position=").append(position);
            hasParams = true;
        }
        
        if (academicDegree != null && !academicDegree.isEmpty()) {
            redirectUrl.append(hasParams ? "&" : "?").append("academicDegree=").append(academicDegree);
            hasParams = true;
        }
        
        return "redirect:" + redirectUrl.toString();
    }
    
    @GetMapping("/username/{username}")
    public String getTeacherByUsername(@PathVariable String username, Model model) {
        if (!authService.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            ResponseEntity<String> response = departmentApiClient.getUniversityTeacherByUsername(username);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode teacherJson = objectMapper.readTree(response.getBody());
                Long teacherId = teacherJson.get("id").asLong();
                return "redirect:/teachers/" + teacherId;
            } else {
                model.addAttribute("error", "Преподаватель не найден");
                return "redirect:/teachers";
            }
            
        } catch (Exception e) {
            log.error("Error loading teacher by username {}: {}", username, e.getMessage());
            model.addAttribute("error", "Ошибка загрузки преподавателя: " + e.getMessage());
            return "redirect:/teachers";
        }
    }
}