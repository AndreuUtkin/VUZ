package com.vuz.university.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "students")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Student extends User {
    
    // Меняем на EAGER чтобы избежать проблем с сессией
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;
    
    @Column(name = "department", nullable = false)
    private String department;
    
    @Column(name = "student_number", unique = true, nullable = false)
    private String studentNumber;
    
    @Column(name = "entry_year", nullable = false)
    private Integer entryYear;
}