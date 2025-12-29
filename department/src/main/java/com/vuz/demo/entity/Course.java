package com.vuz.demo.entity;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "courses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Course {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "description", length = 1000)
    private String description;
    
    @Column(name = "semester", nullable = false)
    private Integer semester; // 1-8 семестр
    
    // Связь с группой из university сервиса
    @Column(name = "group_name", nullable = false)
    private String groupName;
    
    // ID преподавателя из university сервиса (не локальная связь)
    @Column(name = "teacher_id")
    private Long teacherId;
    
    // Имя пользователя преподавателя для удобства
    @Column(name = "teacher_username")
    private String teacherUsername;
    
    // Название кафедры преподавателя
    @Column(name = "teacher_department")
    private String teacherDepartment;
    
    // Темы дипломных работ, которые затрагивают этот курс
    @ManyToMany(mappedBy = "relatedCourses")
    @JsonIgnore
    private Set<DiplomaTopic> diplomaTopics = new HashSet<>();
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}