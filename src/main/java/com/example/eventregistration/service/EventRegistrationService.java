package com.example.eventregistration.service;

import com.example.eventregistration.entity.Event;
import com.example.eventregistration.entity.EventRegistration;
import com.example.eventregistration.entity.User;
import com.example.eventregistration.repository.EventRegistrationRepository;
import com.example.eventregistration.repository.EventRepository;
import com.example.eventregistration.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EventRegistrationService {
    
    @Autowired
    private EventRegistrationRepository registrationRepository;
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Register user for an event
     */
    public EventRegistration registerForEvent(Long eventId, String username, String notes) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        Event event = eventRepository.findByIdAndIsActiveTrue(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found with id: " + eventId));
        
        // Check if user is already registered
        if (registrationRepository.existsByEventAndUser(event, user)) {
            throw new RuntimeException("User is already registered for this event");
        }
        
        // Check if event can accept registrations
        if (!event.canRegister()) {
            throw new RuntimeException("Event registration is not available");
        }
        
        // Create registration
        EventRegistration registration = new EventRegistration(event, user, notes);
        registration = registrationRepository.save(registration);
        
        // Update event registration count
        event.incrementRegistrations();
        eventRepository.save(event);
        
        return registration;
    }
    
    /**
     * Cancel registration
     */
    public void cancelRegistration(Long eventId, String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found with id: " + eventId));
        
        EventRegistration registration = registrationRepository.findByEventAndUser(event, user)
            .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        // Update registration status
        registration.setStatus(EventRegistration.RegistrationStatus.CANCELLED);
        registrationRepository.save(registration);
        
        // Update event registration count
        event.decrementRegistrations();
        eventRepository.save(event);
    }
    
    /**
     * Get user's registrations
     */
    @Transactional(readOnly = true)
    public List<EventRegistration> getUserRegistrations(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        return registrationRepository.findByUser(user);
    }
    
    /**
     * Get user's upcoming registrations
     */
    @Transactional(readOnly = true)
    public List<EventRegistration> getUserUpcomingRegistrations(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        return registrationRepository.findUpcomingRegistrationsByUser(user);
    }
    
    /**
     * Get event registrations
     */
    @Transactional(readOnly = true)
    public List<EventRegistration> getEventRegistrations(Long eventId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found with id: " + eventId));
        
        return registrationRepository.findByEvent(event);
    }
    
    /**
     * Get confirmed event registrations
     */
    @Transactional(readOnly = true)
    public List<EventRegistration> getConfirmedEventRegistrations(Long eventId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found with id: " + eventId));
        
        return registrationRepository.findConfirmedRegistrationsByEvent(event);
    }
    
    /**
     * Check if user is registered for event
     */
    @Transactional(readOnly = true)
    public boolean isUserRegistered(Long eventId, String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found with id: " + eventId));
        
        return registrationRepository.existsByEventAndUser(event, user);
    }
    
    /**
     * Update registration status (admin only)
     */
    public EventRegistration updateRegistrationStatus(Long registrationId, 
                                                    EventRegistration.RegistrationStatus status) {
        EventRegistration registration = registrationRepository.findById(registrationId)
            .orElseThrow(() -> new RuntimeException("Registration not found with id: " + registrationId));
        
        EventRegistration.RegistrationStatus oldStatus = registration.getStatus();
        registration.setStatus(status);
        registration = registrationRepository.save(registration);
        
        // Update event registration count if status changed
        if (oldStatus != status) {
            Event event = registration.getEvent();
            if (status == EventRegistration.RegistrationStatus.CONFIRMED && 
                oldStatus != EventRegistration.RegistrationStatus.CONFIRMED) {
                event.incrementRegistrations();
            } else if (oldStatus == EventRegistration.RegistrationStatus.CONFIRMED && 
                      status != EventRegistration.RegistrationStatus.CONFIRMED) {
                event.decrementRegistrations();
            }
            eventRepository.save(event);
        }
        
        return registration;
    }
}
