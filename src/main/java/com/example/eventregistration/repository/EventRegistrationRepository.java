package com.example.eventregistration.repository;

import com.example.eventregistration.entity.Event;
import com.example.eventregistration.entity.EventRegistration;
import com.example.eventregistration.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {
    
    /**
     * Find registration by event and user
     */
    Optional<EventRegistration> findByEventAndUser(Event event, User user);
    
    /**
     * Find registration by event ID and user ID
     */
    Optional<EventRegistration> findByEventIdAndUserId(Long eventId, Long userId);
    
    /**
     * Find all registrations for a specific event
     */
    List<EventRegistration> findByEvent(Event event);
    
    /**
     * Find all registrations for a specific event ID
     */
    List<EventRegistration> findByEventId(Long eventId);
    
    /**
     * Find all registrations for a specific user
     */
    List<EventRegistration> findByUser(User user);
    
    /**
     * Find all registrations for a specific user ID
     */
    List<EventRegistration> findByUserId(Long userId);
    
    /**
     * Find registrations by status
     */
    List<EventRegistration> findByStatus(EventRegistration.RegistrationStatus status);
    
    /**
     * Find registrations by payment status
     */
    List<EventRegistration> findByPaymentStatus(EventRegistration.PaymentStatus paymentStatus);
    
    /**
     * Check if user is registered for an event
     */
    boolean existsByEventAndUser(Event event, User user);
    
    /**
     * Check if user is registered for an event by IDs
     */
    boolean existsByEventIdAndUserId(Long eventId, Long userId);
    
    /**
     * Count registrations for an event
     */
    long countByEvent(Event event);
    
    /**
     * Count registrations for an event by ID
     */
    long countByEventId(Long eventId);
    
    /**
     * Count confirmed registrations for an event
     */
    @Query("SELECT COUNT(r) FROM EventRegistration r WHERE r.event = :event AND r.status = 'CONFIRMED'")
    long countConfirmedRegistrationsByEvent(@Param("event") Event event);
    
    /**
     * Find confirmed registrations for an event
     */
    @Query("SELECT r FROM EventRegistration r WHERE r.event = :event AND r.status = 'CONFIRMED'")
    List<EventRegistration> findConfirmedRegistrationsByEvent(@Param("event") Event event);
    
    /**
     * Find user's upcoming event registrations
     */
    @Query("SELECT r FROM EventRegistration r WHERE r.user = :user AND r.event.eventDate > CURRENT_TIMESTAMP AND r.status = 'CONFIRMED'")
    List<EventRegistration> findUpcomingRegistrationsByUser(@Param("user") User user);
}
