package com.vuz.university.service;


import java.util.List;

import org.springframework.stereotype.Service;

import com.vuz.university.entity.Group;
import com.vuz.university.entity.Student;
import com.vuz.university.entity.Teacher;
import com.vuz.university.repository.GroupRepository;
import com.vuz.university.repository.StudentRepository;
import com.vuz.university.repository.TeacherRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UniversityService {
    
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final GroupRepository groupRepository;
    
    // === Student Operations ===
    @Transactional
    public Student createStudent(Student student) {
        // Проверяем существование группы
        if (student.getGroup() != null && student.getGroup().getId() != null) {
            Group group = groupRepository.findById(student.getGroup().getId())
                    .orElseThrow(() -> new RuntimeException("Group not found"));
            student.setGroup(group);
        }
        return studentRepository.save(student);
    }
    
    public List<Student> getAllStudents() {
        return studentRepository.findByIsActiveTrue();
    }
    
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }
    
    public Student getStudentByNumber(String studentNumber) {
        return studentRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }
    
    public List<Student> getStudentsByGroup(Long groupId) {
        return studentRepository.findByGroupId(groupId);
    }
    
    public List<Student> getStudentsByGroupName(String groupName) {
        return studentRepository.findByGroupName(groupName);
    }
    
    public List<Student> getStudentsByDepartment(String department) {
        return studentRepository.findByDepartment(department);
    }
    
    // === Teacher Operations ===
    @Transactional
    public Teacher createTeacher(Teacher teacher) {
        return teacherRepository.save(teacher);
    }
    
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findByIsActiveTrue();
    }
    
    public Teacher getTeacherById(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
    }
    
    public Teacher getTeacherByEmployeeNumber(String employeeNumber) {
        return teacherRepository.findByEmployeeNumber(employeeNumber)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
    }
    
    public List<Teacher> getTeachersByDepartment(String department) {
        return teacherRepository.findByDepartment(department);
    }
    
    // === Group Operations ===
    @Transactional
    public Group createGroup(Group group) {
        return groupRepository.save(group);
    }
    
    public List<Group> getAllGroups() {
        return groupRepository.findByIsActiveTrue();
    }
    
    public Group getGroupById(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Group not found"));
    }
    
    public Group getGroupByName(String name) {
        return groupRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Group not found"));
    }
    
    @Transactional
    public void addStudentToGroup(Long studentId, Long groupId) {
        Student student = getStudentById(studentId);
        Group group = getGroupById(groupId);
        
        group.addStudent(student);
        groupRepository.save(group);
    }
    
    @Transactional
    public void removeStudentFromGroup(Long studentId, Long groupId) {
        Student student = getStudentById(studentId);
        Group group = getGroupById(groupId);
        
        group.removeStudent(student);
        groupRepository.save(group);
    }
    
    // === Statistics ===
    public UniversityStats getUniversityStats() {
        long studentCount = studentRepository.count();
        long teacherCount = teacherRepository.count();
        long groupCount = groupRepository.count();
        
        // Подсчет студентов по курсам
        List<Group> groups = groupRepository.findAll();
        
        return UniversityStats.builder()
                .totalStudents(studentCount)
                .totalTeachers(teacherCount)
                .totalGroups(groupCount)
                .build();
    }
    
    @lombok.Builder
    @lombok.Data
    public static class UniversityStats {
        private long totalStudents;
        private long totalTeachers;
        private long totalGroups;
    }
}
