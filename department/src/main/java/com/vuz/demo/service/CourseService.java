package com.vuz.demo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vuz.demo.entity.Course;
import com.vuz.demo.repository.CourseRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CourseService {
    
    private final CourseRepository courseRepository;
    private final UniversitySyncService universitySyncService;
    
    public List<Course> getAllCourses() {
        return courseRepository.findByIsActiveTrue();
    }
    
    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }
    
    @Transactional
    public Course createCourse(Course course) {
        // Если указан teacherId, проверяем существование преподавателя
        if (course.getTeacherId() != null) {
            if (!universitySyncService.teacherExists(course.getTeacherId())) {
                throw new RuntimeException("Teacher not found: " + course.getTeacherId());
            }
            
            // Получаем информацию о преподавателе для заполнения полей
            var teacher = universitySyncService.getTeacherById(course.getTeacherId());
            course.setTeacherUsername(teacher.getUsername());
            course.setTeacherDepartment(teacher.getDepartment());
        }
        
        return courseRepository.save(course);
    }
    
    @Transactional
    public Course updateCourse(Long id, Course courseDetails) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        course.setName(courseDetails.getName());
        course.setDescription(courseDetails.getDescription());
        course.setSemester(courseDetails.getSemester());
        course.setGroupName(courseDetails.getGroupName());
        
        // Обновляем информацию о преподавателе
        if (courseDetails.getTeacherId() != null) {
            if (!universitySyncService.teacherExists(courseDetails.getTeacherId())) {
                throw new RuntimeException("Teacher not found: " + courseDetails.getTeacherId());
            }
            
            course.setTeacherId(courseDetails.getTeacherId());
            var teacher = universitySyncService.getTeacherById(courseDetails.getTeacherId());
            course.setTeacherUsername(teacher.getUsername());
            course.setTeacherDepartment(teacher.getDepartment());
        } else {
            course.setTeacherId(null);
            course.setTeacherUsername(null);
            course.setTeacherDepartment(null);
        }
        
        return courseRepository.save(course);
    }
    
    @Transactional
    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        course.setIsActive(false);
        courseRepository.save(course);
    }
    
    public List<Course> getCoursesByGroup(String groupName) {
        return courseRepository.findByGroupName(groupName);
    }
    
    public List<Course> getCoursesByTeacher(Long teacherId) {
        return courseRepository.findByTeacherId(teacherId);
    }
    
    public List<Course> getCoursesByTeacherUsername(String username) {
        return courseRepository.findByTeacherUsername(username);
    }
    
    
}