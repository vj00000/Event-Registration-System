package com.example.eventregistration.repository;

import com.example.eventregistration.entity.Event;
import com.example.eventregistration.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    
    /**
     * Find all active events
     */
    List<Event> findByIsActiveTrue();
    
    /**
     * Find all active events with pagination
     */
    Page<Event> findByIsActiveTrue(Pageable pageable);
    
    /**
     * Find events created by a specific user
     */
    List<Event> findByCreatedBy(User createdBy);
    
    /**
     * Find events created by a specific user ID
     */
    List<Event> findByCreatedById(Long createdById);
    
    /**
     * Find events by location
     */
    List<Event> findByLocationContainingIgnoreCase(String location);
    
    /**
     * Find events by name containing search term
     */
    List<Event> findByNameContainingIgnoreCase(String name);
    
    /**
     * Find events happening after a specific date
     */
    List<Event> findByEventDateAfter(LocalDateTime date);
    
    /**
     * Find events happening between two dates
     */
    List<Event> findByEventDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find upcoming active events
     */
    @Query("SELECT e FROM Event e WHERE e.isActive = true AND e.eventDate > :currentDate ORDER BY e.eventDate ASC")
    List<Event> findUpcomingActiveEvents(@Param("currentDate") LocalDateTime currentDate);
    
    /**
     * Find events with available capacity
     */
    @Query("SELECT e FROM Event e WHERE e.isActive = true AND e.currentRegistrations < e.maxCapacity")
    List<Event> findEventsWithAvailableCapacity();
    
    /**
     * Search events by name, description, or location
     */
    @Query("SELECT e FROM Event e WHERE e.isActive = true AND " +
           "(LOWER(e.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.location) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Event> searchEvents(@Param("searchTerm") String searchTerm);
    
    /**
     * Find events by ID and active status
     */
    Optional<Event> findByIdAndIsActiveTrue(Long id);
}
