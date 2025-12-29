package com.vuz.demo.client.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentApiClient {
    
    private final RestTemplate restTemplate;
    private final TokenService tokenService;
    private final ObjectMapper objectMapper;
    
    @Value("${department.service.url:http://localhost:8080}")
    private String departmentServiceUrl;
    
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        String token = tokenService.getToken();
        if (token != null && !token.isEmpty()) {
            headers.set("Authorization", "Bearer " + token);
            log.debug("Added Authorization header with token");
        } else {
            log.warn("No token available for request");
        }
        
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        return headers;
    }

    

    public ResponseEntity<String> getUniversityTeachers() {
        try {
            String url = departmentServiceUrl + "/api/university/teachers";
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            log.info("Fetching university teachers from: {}", url);
            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, request, String.class
            );
            
            log.debug("University teachers response status: {}", response.getStatusCode());
            return response;
            
        } catch (Exception e) {
            log.error("Error fetching university teachers: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch university teachers: " + e.getMessage());
        }
    }

    public ResponseEntity<String> getUniversityTeacherById(Long id) {
        try {
            String url = departmentServiceUrl + "/api/university/teachers/" + id;
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            log.info("Fetching university teacher by ID: {}", id);
            return restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
        } catch (Exception e) {
            log.error("Error fetching university teacher {}: {}", id, e.getMessage());
            throw new RuntimeException("Failed to fetch university teacher: " + e.getMessage());
        }
    }
    

    public ResponseEntity<String> getUniversityTeacherByUsername(String username) {
        try {
            String url = departmentServiceUrl + "/api/university/teachers/username/" + username;
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            log.info("Fetching university teacher by username: {}", username);
            return restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
        } catch (Exception e) {
            log.error("Error fetching university teacher {}: {}", username, e.getMessage());
            throw new RuntimeException("Failed to fetch university teacher: " + e.getMessage());
        }
    }
    
    public ResponseEntity<String> getUniversityTeachersByDepartment(String department) {
        try {
            String url = departmentServiceUrl + "/api/university/teachers/department/" + department;
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            log.info("Fetching university teachers by department: {}", department);
            return restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
        } catch (Exception e) {
            log.error("Error fetching university teachers by department {}: {}", department, e.getMessage());
            throw new RuntimeException("Failed to fetch university teachers by department: " + e.getMessage());
        }
    }
    public ResponseEntity<String> checkUniversityTeacherExists(Long teacherId) {
        try {
            String url = departmentServiceUrl + "/api/university/teachers/exists/" + teacherId;
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            log.info("Checking if university teacher exists: {}", teacherId);
            return restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
        } catch (Exception e) {
            log.error("Error checking university teacher existence {}: {}", teacherId, e.getMessage());
            throw new RuntimeException("Failed to check teacher existence: " + e.getMessage());
        }
    }
    
    private HttpHeaders createHeadersWithBody(Object body) {
        HttpHeaders headers = createHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
    
    // === Курсы ===
    public ResponseEntity<String> getCourses() {
        try {
            String url = departmentServiceUrl + "/api/courses";
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            log.info("Fetching courses from: {}", url);
            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, request, String.class
            );
            
            log.debug("Courses response status: {}", response.getStatusCode());
            return response;
            
        } catch (Exception e) {
            log.error("Error fetching courses: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch courses: " + e.getMessage());
        }
    }
    
    public ResponseEntity<String> getCourseById(Long id) {
        try {
            String url = departmentServiceUrl + "/api/courses/" + id;
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            return restTemplate.exchange(url, HttpMethod.GET, request, String.class);
        } catch (Exception e) {
            log.error("Error fetching course {}: {}", id, e.getMessage());
            throw new RuntimeException("Failed to fetch course: " + e.getMessage());
        }
    }
    
    public ResponseEntity<String> createCourse(Map<String, Object> courseData) {
        try {
            String url = departmentServiceUrl + "/api/courses";
            String requestBody = objectMapper.writeValueAsString(courseData);
            
            HttpEntity<String> request = new HttpEntity<>(requestBody, createHeadersWithBody(courseData));
            
            log.info("Creating course: {}", courseData);
            return restTemplate.postForEntity(url, request, String.class);
            
        } catch (Exception e) {
            log.error("Error creating course: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create course: " + e.getMessage());
        }
    }
    
    // === Темы дипломов ===
    public ResponseEntity<String> getDiplomaTopics() {
        try {
            String url = departmentServiceUrl + "/api/diploma-topics";
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            log.info("Fetching diploma topics from: {}", url);
            return restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
        } catch (Exception e) {
            log.error("Error fetching diploma topics: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch diploma topics: " + e.getMessage());
        }
    }
    
    public ResponseEntity<String> getDiplomaTopicById(Long id) {
        try {
            String url = departmentServiceUrl + "/api/diploma-topics/" + id;
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            return restTemplate.exchange(url, HttpMethod.GET, request, String.class);
        } catch (Exception e) {
            log.error("Error fetching diploma topic {}: {}", id, e.getMessage());
            throw new RuntimeException("Failed to fetch diploma topic: " + e.getMessage());
        }
    }
    
    public ResponseEntity<String> createDiplomaTopic(Map<String, Object> topicData) {
        try {
            String url = departmentServiceUrl + "/api/diploma-topics";
            String requestBody = objectMapper.writeValueAsString(topicData);
            
            HttpEntity<String> request = new HttpEntity<>(requestBody, createHeadersWithBody(topicData));
            
            log.info("Creating diploma topic: {}", topicData);
            return restTemplate.postForEntity(url, request, String.class);
            
        } catch (Exception e) {
            log.error("Error creating diploma topic: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create diploma topic: " + e.getMessage());
        }
    }
    
    public ResponseEntity<String> addInterestedTeacher(Long topicId) {
        try {
            String url = departmentServiceUrl + "/api/diploma-topics/" + topicId + "/interest";
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            log.info("Adding interested teacher to topic: {}", topicId);
            return restTemplate.postForEntity(url, request, String.class);
            
        } catch (Exception e) {
            log.error("Error adding interested teacher: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to add interested teacher: " + e.getMessage());
        }
    }
    
    // === Преподаватели ===
    public ResponseEntity<String> getTeachers() {
        try {
            // Используем /api/teachers (а не /api/university/teachers)
            String url = departmentServiceUrl + "/api/university/teachers";
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            log.info("Fetching teachers from: {}", url);
            return restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
        } catch (Exception e) {
            log.error("Error fetching teachers: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch teachers: " + e.getMessage());
        }
    }
    
    public ResponseEntity<String> getTeacherById(Long id) {
        try {
            String url = departmentServiceUrl + "/api/university/teachers/" + id;
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            return restTemplate.exchange(url, HttpMethod.GET, request, String.class);
        } catch (Exception e) {
            log.error("Error fetching teacher {}: {}", id, e.getMessage());
            throw new RuntimeException("Failed to fetch teacher: " + e.getMessage());
        }
    }
    
    public ResponseEntity<String> searchTeachers(String department, String position, String academicDegree) {
        try {
            String url = departmentServiceUrl + "/api/teachers/search";
            
            Map<String, String> params = new HashMap<>();
            if (department != null) params.put("department", department);
            if (position != null) params.put("position", position);
            if (academicDegree != null) params.put("academicDegree", academicDegree);
            
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            // Строим URL с параметрами
            StringBuilder urlBuilder = new StringBuilder(url);
            if (!params.isEmpty()) {
                urlBuilder.append("?");
                params.forEach((key, value) -> 
                    urlBuilder.append(key).append("=").append(value).append("&"));
                urlBuilder.deleteCharAt(urlBuilder.length() - 1); // Удаляем последний &
            }
            
            log.info("Searching teachers with params: {}", params);
            return restTemplate.exchange(
                urlBuilder.toString(), HttpMethod.GET, request, String.class
            );
            
        } catch (Exception e) {
            log.error("Error searching teachers: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to search teachers: " + e.getMessage());
        }
    }
    
    // === Мои данные ===
    public ResponseEntity<String> getMyTopics() {
        try {
            String url = departmentServiceUrl + "/api/diploma-topics/my-topics";
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            log.info("Fetching my diploma topics");
            return restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
        } catch (Exception e) {
            log.error("Error fetching my topics: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch my topics: " + e.getMessage());
        }
    }
    
    public ResponseEntity<String> getCurrentUserInfo() {
        try {
            String url = departmentServiceUrl + "/api/auth/me";
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            log.info("Fetching current user info");
            return restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
        } catch (Exception e) {
            log.error("Error fetching user info: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch user info: " + e.getMessage());
        }
    }
    
    // === Статистика ===
    public ResponseEntity<String> getUniversityStats() {
        try {
            String url = departmentServiceUrl + "/stats";
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            log.info("Fetching university stats");
            return restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
        } catch (Exception e) {
            log.error("Error fetching stats: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch stats: " + e.getMessage());
        }
    }
    
    // === Валидация токена ===
    public ResponseEntity<String> validateToken() {
        try {
            String url = departmentServiceUrl + "/api/auth/validate";
            HttpHeaders headers = createHeaders();
            
            HttpEntity<String> request = new HttpEntity<>(headers);
            
            log.info("Validating token");
            return restTemplate.exchange(url, HttpMethod.GET, request, String.class);
            
        } catch (Exception e) {
            log.error("Error validating token: {}", e.getMessage(), e);
            throw new RuntimeException("Token validation failed: " + e.getMessage());
        }
    }
    
    // === Проверка доступности сервиса ===
    public boolean isServiceAvailable() {
        try {
            String url = departmentServiceUrl + "/api/courses";
            HttpEntity<String> request = new HttpEntity<>(createHeaders());
            
            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, request, String.class
            );
            
            return response.getStatusCode().is2xxSuccessful() || 
                   response.getStatusCode() == HttpStatus.UNAUTHORIZED;
            
        } catch (Exception e) {
            log.debug("Service availability check failed: {}", e.getMessage());
            return false;
        }
    }
}