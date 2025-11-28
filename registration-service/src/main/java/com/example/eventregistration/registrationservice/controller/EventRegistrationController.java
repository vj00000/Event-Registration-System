package com.example.eventregistration.registrationservice.controller;

import com.example.eventregistration.registrationservice.entity.EventRegistration;
import com.example.eventregistration.registrationservice.service.EventRegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/registrations")
public class EventRegistrationController {

    @Autowired
    private EventRegistrationService eventRegistrationService;

    /**
     * Register for an event
     */
    @PostMapping("/events/{eventId}")
    public ResponseEntity<?> registerForEvent(@PathVariable Long eventId, @RequestBody(required = false) String notes) {
        try {
            // This is a temporary solution. The userId should be retrieved from the JWT claims.
            Long userId = 1L;
            EventRegistration registration = eventRegistrationService.registerForEvent(eventId, userId, notes);
            return ResponseEntity.ok(registration);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Get all registrations for current user
     */
    @GetMapping("/my-registrations")
    public ResponseEntity<List<EventRegistration>> getMyRegistrations() {
        // This is a temporary solution. The userId should be retrieved from the JWT claims.
        Long userId = 1L;
        List<EventRegistration> registrations = eventRegistrationService.getUserRegistrations(userId);
        return ResponseEntity.ok(registrations);
    }

    /**
     * Cancel registration
     */
    @DeleteMapping("/events/{eventId}")
    public ResponseEntity<?> cancelRegistration(@PathVariable Long eventId) {
        try {
            // This is a temporary solution. The userId should be retrieved from the JWT claims.
            Long userId = 1L;
            eventRegistrationService.cancelRegistration(eventId, userId);
            return ResponseEntity.ok("Registration cancelled successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Get all registrations for an event (admin only for now)
     */
    @GetMapping("/events/{eventId}")
    public ResponseEntity<List<EventRegistration>> getEventRegistrations(@PathVariable Long eventId) {
        List<EventRegistration> registrations = eventRegistrationService.getEventRegistrations(eventId);
        return ResponseEntity.ok(registrations);
    }

    // getAllRegistrations method removed - not implemented in service
}