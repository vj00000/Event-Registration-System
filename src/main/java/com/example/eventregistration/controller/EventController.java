package com.example.eventregistration.controller;

import com.example.eventregistration.dto.EventDto;
import com.example.eventregistration.service.EventService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/events")
public class EventController {
    
    @Autowired
    private EventService eventService;
    
    /**
     * Get all active events
     */
    @GetMapping
    public ResponseEntity<List<EventDto>> getAllEvents() {
        List<EventDto> events = eventService.getAllActiveEvents();
        return ResponseEntity.ok(events);
    }
    
    /**
     * Get all active events with pagination
     */
    @GetMapping("/paginated")
    public ResponseEntity<Page<EventDto>> getAllEventsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "eventDate") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<EventDto> events = eventService.getAllActiveEvents(pageable);
        return ResponseEntity.ok(events);
    }
    
    /**
     * Get event by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getEventById(@PathVariable Long id) {
        try {
            EventDto event = eventService.getEventById(id);
            return ResponseEntity.ok(event);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Create new event
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    public ResponseEntity<?> createEvent(@Valid @RequestBody EventDto eventDto, Authentication authentication) {
        try {
            String username = authentication.getName();
            EventDto createdEvent = eventService.createEvent(eventDto, username);
            return ResponseEntity.ok(createdEvent);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    /**
     * Update event
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateEvent(@PathVariable Long id, 
                                       @Valid @RequestBody EventDto eventDto, 
                                       Authentication authentication) {
        try {
            String username = authentication.getName();
            EventDto updatedEvent = eventService.updateEvent(id, eventDto, username);
            return ResponseEntity.ok(updatedEvent);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    /**
     * Delete event (soft delete)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEvent(@PathVariable Long id) {
        try {
            String username = "admin"; // Default user for now
            eventService.deleteEvent(id, username);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Event deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    /**
     * Get events created by current user
     */
    @GetMapping("/my-events")
    public ResponseEntity<List<EventDto>> getMyEvents() {
        String username = "admin"; // Default user for now
        List<EventDto> events = eventService.getEventsByUser(username);
        return ResponseEntity.ok(events);
    }
    
    /**
     * Search events
     */
    @GetMapping("/search")
    public ResponseEntity<List<EventDto>> searchEvents(@RequestParam String q) {
        List<EventDto> events = eventService.searchEvents(q);
        return ResponseEntity.ok(events);
    }
    
    /**
     * Get upcoming events
     */
    @GetMapping("/upcoming")
    public ResponseEntity<List<EventDto>> getUpcomingEvents() {
        List<EventDto> events = eventService.getUpcomingEvents();
        return ResponseEntity.ok(events);
    }
    
    /**
     * Get events with available capacity
     */
    @GetMapping("/available")
    public ResponseEntity<List<EventDto>> getEventsWithAvailableCapacity() {
        List<EventDto> events = eventService.getEventsWithAvailableCapacity();
        return ResponseEntity.ok(events);
    }
}
