package com.vuz.university.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "teachers")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Teacher extends User {
    
    @Column(name = "department", nullable = false)
    private String department;
    
    @Column(name = "employee_number", unique = true, nullable = false)
    private String employeeNumber;
    
    @Column(name = "academic_degree")
    private String academicDegree; // Кандидат наук, Доктор наук
    
    @Column(name = "position")
    private String position; // Должность
}
