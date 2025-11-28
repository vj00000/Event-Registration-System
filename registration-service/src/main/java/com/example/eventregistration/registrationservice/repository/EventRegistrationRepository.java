package com.example.eventregistration.registrationservice.repository;

import com.example.eventregistration.registrationservice.entity.EventRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {

    /**
     * Find registration by event ID and user ID
     */
    Optional<EventRegistration> findByEventIdAndUserId(Long eventId, Long userId);

    /**
     * Find all registrations for a specific event ID
     */
    List<EventRegistration> findByEventId(Long eventId);

    /**
     * Find all registrations for a specific user ID
     */
    List<EventRegistration> findByUserId(Long userId);

    /**
     * Check if user is registered for an event by IDs
     */
    boolean existsByEventIdAndUserId(Long eventId, Long userId);

}
