package com.vuz.demo;

import org.springframework.stereotype.Service;

import com.vuz.university.grpc.DepartmentRequest;
import com.vuz.university.grpc.Empty;
import com.vuz.university.grpc.GetUserRequest;
import com.vuz.university.grpc.GroupListResponse;
import com.vuz.university.grpc.StudentListResponse;
import com.vuz.university.grpc.StudentResponse;
import com.vuz.university.grpc.TeacherListResponse;
import com.vuz.university.grpc.TeacherResponse;
import com.vuz.university.grpc.UniversityServiceGrpc;
import com.vuz.university.grpc.UniversityStatsResponse;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.client.inject.GrpcClient;

@Service
public class GrpcClientService {
    
    @GrpcClient("university-service")
    private UniversityServiceGrpc.UniversityServiceBlockingStub universityServiceStub;
    
    // === Методы для работы с University сервисом ===
    
    public String getUniversityStats() {
        try {
            Empty request = Empty.newBuilder().build();
            UniversityStatsResponse response = universityServiceStub.getUniversityStats(request);
            
            return String.format("Статистика университета:\n" +
                    "Студентов: %d\n" +
                    "Преподавателей: %d\n" +
                    "Групп: %d",
                    response.getTotalStudents(),
                    response.getTotalTeachers(),
                    response.getTotalGroups());
        } catch (Exception e) {
            return "Ошибка при получении статистики: " + e.getMessage();
        }
    }
    
    // Получить всех преподавателей
    public TeacherListResponse getAllTeachersFromUniversity() {
        try {
            Empty request = Empty.newBuilder().build();
            return universityServiceStub.getAllTeachers(request);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка получения преподавателей: " + e.getMessage());
        }
    }
    
    // Получить преподавателя по ID
    // Получить преподавателя по ID
public TeacherResponse getTeacherById(Long id) {
    try {
        GetUserRequest request = GetUserRequest.newBuilder()
                .setId(id)
                .build();
        
        System.out.println("Sending GetTeacher request for ID: " + id);
        TeacherResponse response = universityServiceStub.getTeacher(request);
        System.out.println("Received response for ID " + id + ": " + response.getFullName());
        return response;
        
    } catch (StatusRuntimeException e) {
        if (e.getStatus().getCode() == Status.Code.UNIMPLEMENTED) {
            System.out.println("GetTeacher by ID is UNIMPLEMENTED, falling back to list search");
            return getTeacherByIdFallback(id);
        }
        throw new RuntimeException("Преподаватель не найден: " + e.getMessage());
    } catch (Exception e) {
        throw new RuntimeException("Ошибка получения преподавателя: " + e.getMessage());
    }
}

private TeacherResponse getTeacherByIdFallback(Long id) {
    try {
        // Получаем всех преподавателей
        Empty request = Empty.newBuilder().build();
        TeacherListResponse allTeachers = universityServiceStub.getAllTeachers(request);
        
        System.out.println("Searching in " + allTeachers.getTeachersCount() + " teachers for ID: " + id);
        
        // Ищем по ID
        for (TeacherResponse teacher : allTeachers.getTeachersList()) {
            if (teacher.getId() == id) {
                System.out.println("Found teacher in list: " + teacher.getFullName());
                return teacher;
            }
        }
        
        throw new RuntimeException("Преподаватель не найден в списке: ID=" + id);
        
    } catch (Exception e) {
        throw new RuntimeException("Ошибка поиска преподавателя в списке: " + e.getMessage());
    }
}
    
    public TeacherResponse getTeacherByUsername(String username) {
    try {
        GetUserRequest request = GetUserRequest.newBuilder()
                .setUsername(username)  // Убедитесь, что это поле установлено
                .build();
        
        System.out.println("Sending GetTeacher request for username: " + username);
        TeacherResponse response = universityServiceStub.getTeacher(request);
        System.out.println("Received response: " + response.getFullName());
        return response;
        
    } catch (StatusRuntimeException e) {
        if (e.getStatus().getCode() == Status.Code.UNIMPLEMENTED) {
            System.out.println("GetTeacher by username is UNIMPLEMENTED, falling back to list search");
            return getTeacherByUsernameFallback(username);
        }
        throw new RuntimeException("Преподаватель не найден: " + e.getMessage());
    } catch (Exception e) {
        throw new RuntimeException("Ошибка получения преподавателя: " + e.getMessage());
    }
}

private TeacherResponse getTeacherByUsernameFallback(String username) {
    try {
        // Получаем всех преподавателей
        Empty request = Empty.newBuilder().build();
        TeacherListResponse allTeachers = universityServiceStub.getAllTeachers(request);
        
        System.out.println("Searching in " + allTeachers.getTeachersCount() + " teachers");
        
        // Ищем по username
        for (TeacherResponse teacher : allTeachers.getTeachersList()) {
            if (teacher.getUsername().equals(username)) {
                System.out.println("Found teacher in list: " + teacher.getFullName());
                return teacher;
            }
        }
        
        throw new RuntimeException("Преподаватель не найден в списке: " + username);
        
    } catch (Exception e) {
        throw new RuntimeException("Ошибка поиска преподавателя в списке: " + e.getMessage());
    }
}
    
    // Получить преподавателей по кафедре
    public TeacherListResponse getTeachersByDepartment(String department) {
        try {
            DepartmentRequest request = DepartmentRequest.newBuilder()
                    .setDepartment(department)
                    .build();
            return universityServiceStub.getTeachersByDepartment(request);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка получения преподавателей: " + e.getMessage());
        }
    }
    
    // Получить всех студентов
    public StudentListResponse getAllStudentsFromUniversity() {
        try {
            Empty request = Empty.newBuilder().build();
            return universityServiceStub.getAllStudents(request);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка получения студентов: " + e.getMessage());
        }
    }
    
    // Получить студента по username
    public StudentResponse getStudentByUsername(String username) {
        try {
            GetUserRequest request = GetUserRequest.newBuilder()
                    .setUsername(username)
                    .build();
            return universityServiceStub.getStudent(request);
        } catch (Exception e) {
            throw new RuntimeException("Студент не найден: " + e.getMessage());
        }
    }
    
    // Получить все группы
    public GroupListResponse getAllGroupsFromUniversity() {
        try {
            Empty request = Empty.newBuilder().build();
            return universityServiceStub.getAllGroups(request);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка получения групп: " + e.getMessage());
        }
    }

    
}