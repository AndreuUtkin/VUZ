package com.vuz.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vuz.demo.entity.Course;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByGroupName(String groupName);
    List<Course> findByTeacherId(Long teacherId);
    List<Course> findByTeacherUsername(String teacherUsername);
    List<Course> findByIsActiveTrue();
    Optional<Course> findByName(String name);
    List<Course> findBySemester(Integer semester);
}