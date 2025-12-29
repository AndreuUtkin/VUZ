package com.vuz.university.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vuz.university.entity.Student;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    
    Optional<Student> findByStudentNumber(String studentNumber);
    Optional<Student> findByUsername(String username);
    List<Student> findByGroupId(Long groupId);
    List<Student> findByDepartment(String department);
    List<Student> findByIsActiveTrue();
    List<Student> findByGroupName(String groupName);
}
