package com.vuz.university.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vuz.university.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByIsActiveTrue();
   
}
