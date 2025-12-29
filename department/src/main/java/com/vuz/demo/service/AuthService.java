package com.vuz.demo.service;

import com.vuz.demo.GrpcClientService;
import com.vuz.demo.model.AuthUser;
import com.vuz.university.grpc.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService implements UserDetailsService {
    
    private final GrpcClientService grpcClientService;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("=== LOADING USER: " + username + " ===");
        
        try {
            // Пытаемся найти студента
            try {
                System.out.println("Looking for student...");
                StudentResponse student = grpcClientService.getStudentByUsername(username);
                System.out.println("Found student: " + student.getFullName());
                System.out.println("Student number (password): " + student.getStudentNumber());
                
                 return new AuthUser(
                    student.getUsername(),
                    student.getStudentNumber(),
                    "STUDENT",
                    student.getFullName(),
                    student.getIsActive(),
                    student.getId() // studentId
                );
            } catch (Exception e) {
                System.out.println("Not a student: " + e.getMessage());
                
                // Если не студент, ищем преподавателя
                try {
                    System.out.println("Looking for teacher...");
                    TeacherResponse teacher = grpcClientService.getTeacherByUsername(username);
                    System.out.println("Found teacher: " + teacher.getFullName());
                    System.out.println("Employee number (password): " + teacher.getEmployeeNumber());
                    System.out.println("Is active: " + teacher.getIsActive());
                    
                    if (!teacher.getIsActive()) {
                        System.out.println("Teacher is INACTIVE!");
                    }
                    
                   return new AuthUser(
                        teacher.getUsername(),
                        teacher.getEmployeeNumber(),
                        "TEACHER",
                        teacher.getFullName(),
                        teacher.getIsActive(),
                        teacher.getId() // teacherId
                    );
                } catch (Exception ex) {
                    System.out.println("Teacher lookup failed: " + ex.getMessage());
                    ex.printStackTrace();
                    throw new UsernameNotFoundException("User not found: " + username);
                }
            }
        } catch (Exception e) {
            System.out.println("Final error: " + e.getMessage());
            throw new UsernameNotFoundException("User not found: " + username);
        }
    }
}