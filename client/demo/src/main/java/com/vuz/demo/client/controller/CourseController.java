package com.vuz.demo.client.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {
    
    private final DepartmentApiClient departmentApiClient;
    private final AuthService authService;
    private final ObjectMapper objectMapper;
    
    @GetMapping
    public String getAllCourses(Model model) {
        if (!authService.isAuthenticated()) {
            return "redirect:/login";
        }
        
        model.addAttribute("title", "Курсы");
        model.addAttribute("username", authService.getCurrentUsername());
        model.addAttribute("role", authService.getCurrentRole());
        
        try {
            ResponseEntity<String> response = departmentApiClient.getCourses();
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode coursesJson = objectMapper.readTree(response.getBody());
                model.addAttribute("courses", coursesJson);
                model.addAttribute("coursesCount", coursesJson.size());
            } else {
                model.addAttribute("error", "Не удалось загрузить курсы");
                model.addAttribute("courses", new ArrayList<>());
            }
            
        } catch (Exception e) {
            log.error("Error loading courses: {}", e.getMessage(), e);
            model.addAttribute("error", "Ошибка загрузки курсов: " + e.getMessage());
            model.addAttribute("courses", new ArrayList<>());
        }
        
        return "courses";
    }
    
    @GetMapping("/{id}")
    public String getCourseById(@PathVariable Long id, Model model) {
        if (!authService.isAuthenticated()) {
            return "redirect:/login";
        }
        
        model.addAttribute("title", "Информация о курсе");
        
        try {
            ResponseEntity<String> response = departmentApiClient.getCourseById(id);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode courseJson = objectMapper.readTree(response.getBody());
                model.addAttribute("course", courseJson);
            } else {
                model.addAttribute("error", "Курс не найден");
                return "redirect:/courses";
            }
            
        } catch (Exception e) {
            log.error("Error loading course {}: {}", id, e.getMessage());
            model.addAttribute("error", "Ошибка загрузки курса: " + e.getMessage());
            return "redirect:/courses";
        }
        
        return "course-details";
    }
    
    @GetMapping("/create")
    public String showCreateCourseForm(Model model) {
        if (!authService.isAuthenticated()) {
            return "redirect:/login";
        }
        
        // Проверяем, что пользователь может создавать курсы
        String role = authService.getCurrentRole();
        if (!"TEACHER".equals(role) && !"ADMIN".equals(role)) {
            model.addAttribute("error", "Только преподаватели могут создавать курсы");
            return "redirect:/courses";
        }
        
        model.addAttribute("title", "Создание нового курса");
        model.addAttribute("course", new HashMap<>());
        
        return "course-form";
    }
    
    @PostMapping("/create")
    public String createCourse(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Integer semester,
            @RequestParam String groupName,
            Model model) {
        
        if (!authService.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            Map<String, Object> courseData = new HashMap<>();
            courseData.put("name", name);
            courseData.put("description", description);
            courseData.put("semester", semester);
            courseData.put("groupName", groupName);
            courseData.put("isActive", true);
            
            ResponseEntity<String> response = departmentApiClient.createCourse(courseData);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                model.addAttribute("success", "Курс успешно создан");
                return "redirect:/courses";
            } else {
                model.addAttribute("error", "Ошибка при создании курса");
                model.addAttribute("course", courseData);
                return "course-form";
            }
            
        } catch (Exception e) {
            log.error("Error creating course: {}", e.getMessage(), e);
            model.addAttribute("error", "Ошибка создания курса: " + e.getMessage());
            return "course-form";
        }
    }
}