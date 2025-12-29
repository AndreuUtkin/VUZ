package com.vuz.university.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vuz.university.entity.Teacher;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    
    Optional<Teacher> findByEmployeeNumber(String employeeNumber);
    Optional<Teacher> findByUsername(String username);
    List<Teacher> findByDepartment(String department);
    List<Teacher> findByIsActiveTrue();
    List<Teacher> findByAcademicDegree(String academicDegree);
}