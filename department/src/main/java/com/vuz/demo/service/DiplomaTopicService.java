package com.vuz.demo.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vuz.demo.entity.Course;
import com.vuz.demo.entity.DiplomaTopic;
import com.vuz.demo.repository.CourseRepository;
import com.vuz.demo.repository.DiplomaTopicRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DiplomaTopicService {
    
    private final DiplomaTopicRepository topicRepository;
    private final CourseRepository courseRepository;
    private final UniversitySyncService universitySyncService;
    
    public List<DiplomaTopic> getAllTopics() {
        return topicRepository.findByIsActiveTrue();
    }
    
    public DiplomaTopic getTopicById(Long id) {
        return topicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found"));
    }
    
    @Transactional
    public DiplomaTopic createTopic(DiplomaTopic topic) {
        // Проверяем существование студента
        if (!universitySyncService.studentExists(topic.getStudentUsername())) {
            throw new RuntimeException("Student not found: " + topic.getStudentUsername());
        }
        
        // Получаем полное имя студента
        var studentInfo = universitySyncService.getStudentInfo(topic.getStudentUsername());
        topic.setStudentFullName(studentInfo.getFullName());
        
        // Проверяем и устанавливаем связанные курсы
        if (topic.getRelatedCourses() != null) {
            Set<Course> courses = new HashSet<>();
            for (Course course : topic.getRelatedCourses()) {
                if (course.getId() != null) {
                    Course foundCourse = courseRepository.findById(course.getId())
                            .orElseThrow(() -> new RuntimeException("Course not found: " + course.getId()));
                    courses.add(foundCourse);
                }
            }
            topic.setRelatedCourses(courses);
        }
        
        return topicRepository.save(topic);
    }
    
    @Transactional
    public DiplomaTopic addInterestedTeacher(Long topicId, Long teacherId) {
        DiplomaTopic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new RuntimeException("Topic not found"));
        
        // Проверяем существование преподавателя
        if (!universitySyncService.teacherExists(teacherId)) {
            throw new RuntimeException("Teacher not found: " + teacherId);
        }
        
        topic.getInterestedTeacherIds().add(teacherId);
        topic.setStatus(DiplomaTopic.TopicStatus.UNDER_REVIEW);
        
        return topicRepository.save(topic);
    }
    
    @Transactional
    public DiplomaTopic selectSupervisor(Long topicId, Long teacherId) {
        DiplomaTopic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new RuntimeException("Topic not found"));
        
        // Проверяем существование преподавателя
        if (!universitySyncService.teacherExists(teacherId)) {
            throw new RuntimeException("Teacher not found: " + teacherId);
        }
        
        // Проверяем, что преподаватель заинтересован в теме
        if (!topic.getInterestedTeacherIds().contains(teacherId)) {
            throw new RuntimeException("Teacher is not interested in this topic");
        }
        
        topic.setSelectedTeacherId(teacherId);
        topic.setStatus(DiplomaTopic.TopicStatus.APPROVED);
        
        return topicRepository.save(topic);
    }
    
    @Transactional
    public DiplomaTopic updateTopicStatus(Long topicId, DiplomaTopic.TopicStatus status) {
        DiplomaTopic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new RuntimeException("Topic not found"));
        
        topic.setStatus(status);
        return topicRepository.save(topic);
    }
    
    public List<DiplomaTopic> getTopicsByStudent(String studentUsername) {
        return topicRepository.findByStudentUsernameAndIsActiveTrue(studentUsername);
    }
    
    public List<DiplomaTopic> getTopicsByTeacher(Long teacherId) {
        return topicRepository.findByInterestedTeacherIdsContaining(teacherId);
    }
    
    public List<DiplomaTopic> getTopicsBySupervisor(Long teacherId) {
        return topicRepository.findBySelectedTeacherId(teacherId);
    }
    
    @Transactional
    public void deleteTopic(Long id) {
        DiplomaTopic topic = topicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found"));
        topic.setIsActive(false);
        topicRepository.save(topic);
    }
}