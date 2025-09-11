package com.example.eventregistration.service;

import com.example.eventregistration.dto.EventDto;
import com.example.eventregistration.entity.Event;
import com.example.eventregistration.entity.User;
import com.example.eventregistration.repository.EventRepository;
import com.example.eventregistration.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class EventService {
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Create a new event
     */
    public EventDto createEvent(EventDto eventDto, String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        Event event = new Event();
        event.setName(eventDto.getName());
        event.setDescription(eventDto.getDescription());
        event.setEventDate(eventDto.getEventDate());
        event.setLocation(eventDto.getLocation());
        event.setMaxCapacity(eventDto.getMaxCapacity());
        event.setRegistrationFee(eventDto.getRegistrationFee());
        event.setCreatedBy(user);
        
        event = eventRepository.save(event);
        return convertToDto(event);
    }
    
    /**
     * Get all active events
     */
    @Transactional(readOnly = true)
    public List<EventDto> getAllActiveEvents() {
        return eventRepository.findByIsActiveTrue().stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get all active events with pagination
     */
    @Transactional(readOnly = true)
    public Page<EventDto> getAllActiveEvents(Pageable pageable) {
        return eventRepository.findByIsActiveTrue(pageable)
            .map(this::convertToDto);
    }
    
    /**
     * Get event by ID
     */
    @Transactional(readOnly = true)
    public EventDto getEventById(Long id) {
        Event event = eventRepository.findByIdAndIsActiveTrue(id)
            .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
        return convertToDto(event);
    }
    
    /**
     * Update event
     */
    public EventDto updateEvent(Long id, EventDto eventDto, String username) {
        Event event = eventRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
        
        // Check if user is the creator or admin
        if (!event.getCreatedBy().getUsername().equals(username)) {
            // Check if user is admin (this would be handled by security annotations in controller)
            throw new RuntimeException("You don't have permission to update this event");
        }
        
        event.setName(eventDto.getName());
        event.setDescription(eventDto.getDescription());
        event.setEventDate(eventDto.getEventDate());
        event.setLocation(eventDto.getLocation());
        event.setMaxCapacity(eventDto.getMaxCapacity());
        event.setRegistrationFee(eventDto.getRegistrationFee());
        
        event = eventRepository.save(event);
        return convertToDto(event);
    }
    
    /**
     * Delete event (soft delete)
     */
    public void deleteEvent(Long id, String username) {
        Event event = eventRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
        
        // Check if user is the creator or admin
        if (!event.getCreatedBy().getUsername().equals(username)) {
            throw new RuntimeException("You don't have permission to delete this event");
        }
        
        event.setIsActive(false);
        eventRepository.save(event);
    }
    
    /**
     * Get events created by user
     */
    @Transactional(readOnly = true)
    public List<EventDto> getEventsByUser(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        return eventRepository.findByCreatedBy(user).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Search events
     */
    @Transactional(readOnly = true)
    public List<EventDto> searchEvents(String searchTerm) {
        return eventRepository.searchEvents(searchTerm).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get upcoming events
     */
    @Transactional(readOnly = true)
    public List<EventDto> getUpcomingEvents() {
        return eventRepository.findUpcomingActiveEvents(LocalDateTime.now()).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get events with available capacity
     */
    @Transactional(readOnly = true)
    public List<EventDto> getEventsWithAvailableCapacity() {
        return eventRepository.findEventsWithAvailableCapacity().stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Convert Event entity to DTO
     */
    private EventDto convertToDto(Event event) {
        EventDto dto = new EventDto();
        dto.setId(event.getId());
        dto.setName(event.getName());
        dto.setDescription(event.getDescription());
        dto.setEventDate(event.getEventDate());
        dto.setLocation(event.getLocation());
        dto.setMaxCapacity(event.getMaxCapacity());
        dto.setCurrentRegistrations(event.getCurrentRegistrations());
        dto.setRegistrationFee(event.getRegistrationFee());
        dto.setCreatedById(event.getCreatedBy().getId());
        dto.setCreatedByUsername(event.getCreatedBy().getUsername());
        dto.setCreatedAt(event.getCreatedAt());
        dto.setUpdatedAt(event.getUpdatedAt());
        dto.setIsActive(event.getIsActive());
        return dto;
    }
}
