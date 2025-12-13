package com.example.eventregistration.registrationservice.service;

import com.example.eventregistration.registrationservice.entity.EventRegistration;
import com.example.eventregistration.registrationservice.repository.EventRegistrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@Transactional
public class EventRegistrationService {

    @Autowired
    private EventRegistrationRepository registrationRepository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    /**
     * Register user for an event
     */
    public EventRegistration registerForEvent(Long eventId, Long userId, String notes) {
        // Check if user is already registered
        if (registrationRepository.existsByEventIdAndUserId(eventId, userId)) {
            throw new RuntimeException("User is already registered for this event");
        }

        // Create registration
        EventRegistration registration = new EventRegistration(eventId, userId, notes);
        registration = registrationRepository.save(registration);

        // Update event registration count via API call
        webClientBuilder.build().put()
            .uri("http://event-service/api/events/{eventId}/increment-registrations", eventId)
            .retrieve()
            .bodyToMono(Void.class)
            .block(); // Using block() for simplicity, consider reactive approach in real-world scenario

        return registration;
    }

    /**
     * Cancel registration
     */
    public void cancelRegistration(Long eventId, Long userId) {
        EventRegistration registration = registrationRepository.findByEventIdAndUserId(eventId, userId)
            .orElseThrow(() -> new RuntimeException("Registration not found"));

        // Update registration status
        registration.setStatus(EventRegistration.RegistrationStatus.CANCELLED);
        registrationRepository.save(registration);

        // Update event registration count via API call
        webClientBuilder.build().put()
            .uri("http://event-service/api/events/{eventId}/decrement-registrations", eventId)
            .retrieve()
            .bodyToMono(Void.class)
            .block();
    }

    /**
     * Get user's registrations
     */
    @Transactional(readOnly = true)
    public List<EventRegistration> getUserRegistrations(Long userId) {
        return registrationRepository.findByUserId(userId);
    }

    /**
     * Get event registrations
     */
    @Transactional(readOnly = true)
    public List<EventRegistration> getEventRegistrations(Long eventId) {
        return registrationRepository.findByEventId(eventId);
    }

    /**
     * Check if user is registered for event
     */
    @Transactional(readOnly = true)
    public boolean isUserRegistered(Long eventId, Long userId) {
        return registrationRepository.existsByEventIdAndUserId(eventId, userId);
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
            if (status == EventRegistration.RegistrationStatus.CONFIRMED &&
                oldStatus != EventRegistration.RegistrationStatus.CONFIRMED) {
                webClientBuilder.build().put()
                    .uri("http://event-service/api/events/{eventId}/increment-registrations", registration.getEventId())
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            } else if (oldStatus == EventRegistration.RegistrationStatus.CONFIRMED &&
                      status != EventRegistration.RegistrationStatus.CONFIRMED) {
                webClientBuilder.build().put()
                    .uri("http://event-service/api/events/{eventId}/decrement-registrations", registration.getEventId())
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            }
        }

        return registration;
    }
}
