package com.vuz.university.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vuz.university.entity.Group;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {
    
    Optional<Group> findByName(String name);
    List<Group> findByDepartment(String department);
    List<Group> findByCourseNumber(Integer courseNumber);
    List<Group> findByIsActiveTrue();
    List<Group> findByDepartmentAndCourseNumber(String department, Integer courseNumber);
}