package com.vuz.demo.service;

import com.vuz.demo.GrpcClientService;
import com.vuz.demo.dto.TeacherDTO;
import com.vuz.university.grpc.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UniversitySyncService {
    
    private final GrpcClientService grpcClientService;
    
    // Получить всех преподавателей
    public List<TeacherDTO> getAllTeachers() {
        TeacherListResponse response = grpcClientService.getAllTeachersFromUniversity();
        return response.getTeachersList().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // Получить преподавателя по ID
    public TeacherDTO getTeacherById(Long id) {
        TeacherResponse response = grpcClientService.getTeacherById(id);
        return convertToDTO(response);
    }
    
    // Получить преподавателя по username
    public TeacherDTO getTeacherByUsername(String username) {
        TeacherResponse response = grpcClientService.getTeacherByUsername(username);
        return convertToDTO(response);
    }
    
    // Получить преподавателей по кафедре
    public List<TeacherDTO> getTeachersByDepartment(String department) {
        TeacherListResponse response = grpcClientService.getTeachersByDepartment(department);
        return response.getTeachersList().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // Проверить существование преподавателя
    public boolean teacherExists(Long teacherId) {
        try {
            TeacherResponse response = grpcClientService.getTeacherById(teacherId);
            return response != null && response.getIsActive();
        } catch (Exception e) {
            return false;
        }
    }
    
    // Проверить существование студента
    public boolean studentExists(String username) {
        try {
            StudentResponse response = grpcClientService.getStudentByUsername(username);
            return response != null && response.getIsActive();
        } catch (Exception e) {
            return false;
        }
    }
    
    // Получить информацию о студенте
    public StudentResponse getStudentInfo(String username) {
        return grpcClientService.getStudentByUsername(username);
    }
    
    // Получить все группы
    public List<GroupResponse> getAllGroups() {
        GroupListResponse response = grpcClientService.getAllGroupsFromUniversity();
        return response.getGroupsList();
    }
    
    // Конвертация из gRPC response в DTO
    private TeacherDTO convertToDTO(TeacherResponse response) {
        TeacherDTO dto = new TeacherDTO();
        dto.setId(response.getId());
        dto.setUsername(response.getUsername());
        dto.setFullName(response.getFullName());
        dto.setEmployeeNumber(response.getEmployeeNumber());
        dto.setDepartment(response.getDepartment());
        dto.setAcademicDegree(response.getAcademicDegree());
        dto.setPosition(response.getPosition());
        dto.setIsActive(response.getIsActive());
        return dto;
    }
}