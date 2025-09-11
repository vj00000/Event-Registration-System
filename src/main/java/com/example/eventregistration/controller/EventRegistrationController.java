package com.example.eventregistration.controller;

import com.example.eventregistration.entity.EventRegistration;
import com.example.eventregistration.service.EventRegistrationService;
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
    public ResponseEntity<?> registerForEvent(@PathVariable Long eventId) {
        try {
            // For now, use admin as default user
            String username = "admin";
            EventRegistration registration = eventRegistrationService.registerForEvent(eventId, username, "");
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
        String username = "admin"; // Default user for now
        List<EventRegistration> registrations = eventRegistrationService.getUserRegistrations(username);
        return ResponseEntity.ok(registrations);
    }

    /**
     * Cancel registration
     */
    @DeleteMapping("/{registrationId}")
    public ResponseEntity<?> cancelRegistration(@PathVariable Long registrationId) {
        try {
            String username = "admin"; // Default user for now
            eventRegistrationService.cancelRegistration(registrationId, username);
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