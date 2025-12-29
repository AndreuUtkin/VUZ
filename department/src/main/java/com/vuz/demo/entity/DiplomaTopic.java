package com.vuz.demo.entity;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "diploma_topics")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiplomaTopic {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "title", nullable = false, length = 500)
    private String title;
    
    @Column(name = "description", length = 2000)
    private String description;
    
    @Column(name = "student_username", nullable = false)
    private String studentUsername;
    
    @Column(name = "student_full_name")
    private String studentFullName;
    
    // Курсы, которые затрагивает тема
     @JsonIgnore
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "topic_courses",
        joinColumns = @JoinColumn(name = "topic_id"),
        inverseJoinColumns = @JoinColumn(name = "course_id")
    )
    private Set<Course> relatedCourses = new HashSet<>();
    
    // ID преподавателей, которым интересна тема (из university сервиса)
    @JsonIgnore
    @ElementCollection
    @CollectionTable(name = "interested_teachers", 
                     joinColumns = @JoinColumn(name = "topic_id"))
    @Column(name = "teacher_id")
    private Set<Long> interestedTeacherIds = new HashSet<>();
    
    // ID выбранного руководителя (один из заинтересованных преподавателей)
    @Column(name = "selected_teacher_id")
    private Long selectedTeacherId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TopicStatus status = TopicStatus.PROPOSED;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    public enum TopicStatus {
        PROPOSED,      // Предложена
        UNDER_REVIEW,  // На рассмотрении
        APPROVED,      // Одобрена
        REJECTED,      // Отклонена
        IN_PROGRESS,   // В работе
        COMPLETED      // Завершена
    }
}