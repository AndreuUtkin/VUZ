package com.vuz.demo.client.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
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
@RequestMapping("/diploma-topics")
@RequiredArgsConstructor
public class DiplomaTopicController {
    
    private final DepartmentApiClient departmentApiClient;
    private final AuthService authService;
    private final ObjectMapper objectMapper;
    
    @GetMapping
    public String getAllTopics(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            Model model) {
        
        log.info("Loading diploma topics for user: {}", authService.getCurrentUsername());
        
        if (!authService.isAuthenticated()) {
            return "redirect:/login";
        }
        
        model.addAttribute("title", "Темы дипломных работ");
        model.addAttribute("username", authService.getCurrentUsername());
        model.addAttribute("role", authService.getCurrentRole());
        model.addAttribute("search", search);
        model.addAttribute("status", status);
        
        try {
            ResponseEntity<String> response = departmentApiClient.getDiplomaTopics();
            log.info("Department API response status: {}", response.getStatusCode());
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.info("Response body length: {}", response.getBody().length());
                JsonNode topicsJson = objectMapper.readTree(response.getBody());
                log.info("Parsed JSON, is array: {}, size: {}", 
                         topicsJson.isArray(), 
                         topicsJson.isArray() ? topicsJson.size() : "N/A");
                
                // Преобразуем JsonNode в List<Map>
                List<Map<String, Object>> topics = new ArrayList<>();
                
                if (topicsJson.isArray()) {
                    for (JsonNode topicNode : topicsJson) {
                        Map<String, Object> topic = new HashMap<>();
                        
                        // Копируем все поля
                        if (topicNode.has("id")) {
                            topic.put("id", topicNode.get("id").asLong());
                        }
                        if (topicNode.has("title")) {
                            topic.put("title", topicNode.get("title").asText());
                        }
                        if (topicNode.has("description")) {
                            topic.put("description", topicNode.get("description").asText());
                        }
                        if (topicNode.has("studentUsername")) {
                            topic.put("studentUsername", topicNode.get("studentUsername").asText());
                        }
                        if (topicNode.has("studentFullName")) {
                            topic.put("studentFullName", topicNode.get("studentFullName").asText());
                        }
                        if (topicNode.has("selectedTeacherId")) {
                            topic.put("selectedTeacherId", topicNode.get("selectedTeacherId").asLong());
                        }
                        if (topicNode.has("supervisorName")) {
                            topic.put("supervisorName", topicNode.get("supervisorName").asText());
                        }
                        if (topicNode.has("status")) {
                            topic.put("status", topicNode.get("status").asText());
                        }
                        
                        topics.add(topic);
                        log.debug("Added topic: ID={}, Title={}", 
                                 topic.get("id"), topic.get("title"));
                    }
                }
                
                model.addAttribute("topics", topics);
                log.info("Added {} topics to model", topics.size());
                
            } else {
                log.warn("Failed to load diploma topics. Status: {}, Body: {}", 
                        response.getStatusCode(), response.getBody());
                model.addAttribute("error", "Не удалось загрузить темы дипломных работ");
                model.addAttribute("topics", new ArrayList<>());
            }
            
        } catch (Exception e) {
            log.error("Error loading diploma topics: {}", e.getMessage(), e);
            model.addAttribute("error", "Ошибка загрузки тем: " + e.getMessage());
            model.addAttribute("topics", new ArrayList<>());
        }
        
        return "diploma-topics";
    }
    
    @PostMapping("/{id}/interest")
    public ResponseEntity<Map<String, Object>> showInterest(@PathVariable Long id) {
        log.info("Showing interest in topic ID: {}", id);
        
        Map<String, Object> responseBody = new HashMap<>();
        
        if (!authService.isAuthenticated()) {
            responseBody.put("error", "Требуется авторизация");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseBody);
        }
        
        String role = authService.getCurrentRole();
        if (!"TEACHER".equals(role)) {
            responseBody.put("error", "Только преподаватели могут проявлять интерес к темам");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(responseBody);
        }
        
        try {
            ResponseEntity<String> response = departmentApiClient.addInterestedTeacher(id);
            log.info("Department API interest response: {}", response.getStatusCode());
            
            if (response.getStatusCode().is2xxSuccessful()) {
                responseBody.put("success", true);
                responseBody.put("message", "Интерес к теме успешно проявлен");
                responseBody.put("teacherName", authService.getCurrentFullName());
                
                return ResponseEntity.ok(responseBody);
            } else {
                log.error("Failed to show interest in topic {}: {}", id, response.getBody());
                responseBody.put("error", "Ошибка при проявлении интереса");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseBody);
            }
            
        } catch (Exception e) {
            log.error("Error showing interest in topic {}: {}", id, e.getMessage(), e);
            responseBody.put("error", "Ошибка: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseBody);
        }
    }
    
    // Остальные методы...
    @GetMapping("/create")
    public String showCreateTopicForm(
            @RequestParam(required = false) Long teacherId,
            Model model) {
        
        if (!authService.isAuthenticated()) {
            return "redirect:/login";
        }
        
        String role = authService.getCurrentRole();
        if (!"STUDENT".equals(role)) {
            model.addAttribute("error", "Только студенты могут создавать темы дипломных работ");
            return "redirect:/diploma-topics";
        }
        
        model.addAttribute("title", "Новая тема дипломной работы");
        model.addAttribute("currentFullName", authService.getCurrentFullName());
        
        return "diploma-topic-form";
    }
    
    @GetMapping("/my-topics")
public String getMyTopics(Model model) {
    log.info("Loading MY diploma topics for user: {}", authService.getCurrentUsername());
    
    if (!authService.isAuthenticated()) {
        return "redirect:/login";
    }
    
    String username = authService.getCurrentUsername();
    String role = authService.getCurrentRole();
    
    model.addAttribute("title", "Мои темы дипломных работ");
    model.addAttribute("username", username);
    model.addAttribute("role", role);
    model.addAttribute("isMyTopics", true); // Флаг для шаблона
    
    try {
        // Вызов API department-service для получения ТОЛЬКО МОИХ тем
        ResponseEntity<String> response = departmentApiClient.getMyTopics();
        log.info("My topics API response status: {}", response.getStatusCode());
        
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            log.info("My topics response body length: {}", response.getBody().length());
            
            // Парсим JSON ответ
            JsonNode topicsJson = objectMapper.readTree(response.getBody());
            List<Map<String, Object>> topics = new ArrayList<>();
            
            if (topicsJson.isArray()) {
                for (JsonNode topicNode : topicsJson) {
                    Map<String, Object> topic = parseTopicFromJson(topicNode);
                    topics.add(topic);
                }
            }
            
            model.addAttribute("topics", topics);
            log.info("Loaded {} of my topics", topics.size());
            
        } else {
            log.warn("Failed to load my topics. Status: {}, Body: {}", 
                    response.getStatusCode(), response.getBody());
            model.addAttribute("error", "Не удалось загрузить ваши темы");
            model.addAttribute("topics", new ArrayList<>());
        }
        
    } catch (Exception e) {
        log.error("Error loading my topics: {}", e.getMessage(), e);
        model.addAttribute("error", "Ошибка загрузки тем: " + e.getMessage());
        model.addAttribute("topics", new ArrayList<>());
    }
    
    return "diploma-topics";
}

// Вспомогательный метод для парсинга темы из JSON
private Map<String, Object> parseTopicFromJson(JsonNode topicNode) {
    Map<String, Object> topic = new HashMap<>();
    
    if (topicNode.has("id")) topic.put("id", topicNode.get("id").asLong());
    if (topicNode.has("title")) topic.put("title", topicNode.get("title").asText());
    if (topicNode.has("description")) topic.put("description", topicNode.get("description").asText());
    if (topicNode.has("studentUsername")) topic.put("studentUsername", topicNode.get("studentUsername").asText());
    if (topicNode.has("studentFullName")) topic.put("studentFullName", topicNode.get("studentFullName").asText());
    if (topicNode.has("selectedTeacherId")) {
        JsonNode teacherIdNode = topicNode.get("selectedTeacherId");
        if (!teacherIdNode.isNull()) {
            topic.put("selectedTeacherId", teacherIdNode.asLong());
        }
    }
    if (topicNode.has("status")) topic.put("status", topicNode.get("status").asText());
    
    // Для преподавателя: добавляем информацию о заинтересованных темах
    if (topicNode.has("interestedTeacherIds") && topicNode.get("interestedTeacherIds").isArray()) {
        List<Long> interestedIds = new ArrayList<>();
        for (JsonNode idNode : topicNode.get("interestedTeacherIds")) {
            interestedIds.add(idNode.asLong());
        }
        topic.put("interestedTeacherIds", interestedIds);
    }
    
    return topic;
}
}