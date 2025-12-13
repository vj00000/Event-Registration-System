package com.example.eventregistration.userservice.repository;

import com.example.eventregistration.userservice.entity.Authority;
import com.example.eventregistration.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuthorityRepository extends JpaRepository<Authority, Long> {
    
    /**
     * Find all authorities for a specific user
     */
    List<Authority> findByUser(User user);
    
    /**
     * Find all authorities for a specific user ID
     */
    List<Authority> findByUserId(Long userId);
    
    /**
     * Delete all authorities for a specific user
     */
    void deleteByUser(User user);
    
    /**
     * Check if user has specific authority
     */
    boolean existsByUserAndAuthority(User user, String authority);
}
