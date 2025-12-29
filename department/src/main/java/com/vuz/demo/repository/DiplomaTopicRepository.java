package com.vuz.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.vuz.demo.entity.DiplomaTopic;

@Repository
public interface DiplomaTopicRepository extends JpaRepository<DiplomaTopic, Long> {
    List<DiplomaTopic> findByStudentUsername(String studentUsername);
    List<DiplomaTopic> findBySelectedTeacherId(Long teacherId);
    
    // Используем JPQL для поиска по коллекции
    @Query("SELECT dt FROM DiplomaTopic dt JOIN dt.interestedTeacherIds teacherId WHERE teacherId = :teacherId")
    List<DiplomaTopic> findByInterestedTeacherIdsContaining(@Param("teacherId") Long teacherId);
    
    List<DiplomaTopic> findByStatus(DiplomaTopic.TopicStatus status);
    List<DiplomaTopic> findByIsActiveTrue();
    List<DiplomaTopic> findByStudentUsernameAndIsActiveTrue(String studentUsername);
    List<DiplomaTopic> findByTitleContainingIgnoreCase(String title);
}