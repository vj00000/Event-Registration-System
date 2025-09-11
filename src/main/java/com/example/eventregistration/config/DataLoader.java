package com.example.eventregistration.config;

import com.example.eventregistration.entity.Authority;
import com.example.eventregistration.entity.Event;
import com.example.eventregistration.entity.Role;
import com.example.eventregistration.entity.User;
import com.example.eventregistration.repository.AuthorityRepository;
import com.example.eventregistration.repository.EventRepository;
import com.example.eventregistration.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@Profile("dev")
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AuthorityRepository authorityRepository;
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Check if data already exists
        if (userRepository.count() > 0) {
            return; // Data already loaded
        }

        // Create admin user
        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@example.com");
        admin.setPassword(passwordEncoder.encode("admin123")); // Encoded password
        admin.setFirstName("Admin");
        admin.setLastName("User");
        admin.setEnabled(true);
        admin.setCreatedAt(LocalDateTime.now());
        admin.setUpdatedAt(LocalDateTime.now());
        admin = userRepository.save(admin);

        // Create regular user
        User user = new User();
        user.setUsername("john_doe");
        user.setEmail("john@example.com");
        user.setPassword(passwordEncoder.encode("user123")); // Encoded password
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user = userRepository.save(user);

        // Create authorities
        Authority adminAuth1 = new Authority();
        adminAuth1.setUser(admin);
        adminAuth1.setAuthority(Role.ROLE_ADMIN);
        authorityRepository.save(adminAuth1);

        Authority adminAuth2 = new Authority();
        adminAuth2.setUser(admin);
        adminAuth2.setAuthority(Role.ROLE_USER);
        authorityRepository.save(adminAuth2);

        Authority userAuth = new Authority();
        userAuth.setUser(user);
        userAuth.setAuthority(Role.ROLE_USER);
        authorityRepository.save(userAuth);

        // Create sample events
        Event event1 = new Event();
        event1.setName("Spring Boot Workshop");
        event1.setDescription("Learn the fundamentals of Spring Boot development");
        event1.setEventDate(LocalDateTime.parse("2025-12-15T10:00:00"));
        event1.setLocation("Tech Center, Room 101");
        event1.setMaxCapacity(50);
        event1.setCurrentRegistrations(0);
        event1.setRegistrationFee(new BigDecimal("25.00"));
        event1.setCreatedBy(admin);
        event1.setCreatedAt(LocalDateTime.now());
        event1.setUpdatedAt(LocalDateTime.now());
        event1.setIsActive(true);
        eventRepository.save(event1);

        Event event2 = new Event();
        event2.setName("Java Microservices Conference");
        event2.setDescription("Explore microservices architecture with Java");
        event2.setEventDate(LocalDateTime.parse("2025-12-20T09:00:00"));
        event2.setLocation("Convention Center, Hall A");
        event2.setMaxCapacity(200);
        event2.setCurrentRegistrations(0);
        event2.setRegistrationFee(new BigDecimal("75.00"));
        event2.setCreatedBy(admin);
        event2.setCreatedAt(LocalDateTime.now());
        event2.setUpdatedAt(LocalDateTime.now());
        event2.setIsActive(true);
        eventRepository.save(event2);

        Event event3 = new Event();
        event3.setName("React Frontend Bootcamp");
        event3.setDescription("Master React for modern web development");
        event3.setEventDate(LocalDateTime.parse("2025-12-25T14:00:00"));
        event3.setLocation("Innovation Hub, Lab 2");
        event3.setMaxCapacity(30);
        event3.setCurrentRegistrations(0);
        event3.setRegistrationFee(new BigDecimal("50.00"));
        event3.setCreatedBy(user);
        event3.setCreatedAt(LocalDateTime.now());
        event3.setUpdatedAt(LocalDateTime.now());
        event3.setIsActive(true);
        eventRepository.save(event3);

        System.out.println("Sample data loaded successfully!");
    }
}
