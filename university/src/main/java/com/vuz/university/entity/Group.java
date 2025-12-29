package com.vuz.university.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "groups")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Group {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", unique = true, nullable = false)
    private String name;
    
    @Column(name = "department", nullable = false)
    private String department;
    
    @Column(name = "course_number", nullable = false)
    private Integer courseNumber; // 1-4 курс
    
    // Меняем на EAGER чтобы избежать проблем с сессией
    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Student> students = new ArrayList<>();
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    // Метод для добавления студента
    public void addStudent(Student student) {
        students.add(student);
        student.setGroup(this);
    }
    
    // Метод для удаления студента
    public void removeStudent(Student student) {
        students.remove(student);
        student.setGroup(null);
    }
    
    // Метод для получения количества студентов
    public Integer getStudentCount() {
        return students.size();
    }
}