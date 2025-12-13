package com.example.eventregistration.userservice.config;

import com.example.eventregistration.userservice.entity.Authority;
import com.example.eventregistration.userservice.entity.Role;
import com.example.eventregistration.userservice.entity.User;
import com.example.eventregistration.userservice.repository.AuthorityRepository;
import com.example.eventregistration.userservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Data initialization configuration that creates a default admin user on
 * startup.
 * This solves the bootstrap problem where no initial admin exists to promote
 * other users.
 */
@Configuration
public class DataLoader {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthorityRepository authorityRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Creates a default admin user on application startup if no admin exists.
     * 
     * Default credentials:
     * Username: admin
     * Password: admin123
     * Roles: ROLE_USER, ROLE_ADMIN
     * 
     * WARNING: These are development credentials. In production, change the default
     * password immediately or use environment variables for admin credentials.
     */
    @Bean
    public CommandLineRunner initializeAdminUser() {
        return args -> {
            // Check if any admin user already exists
            boolean adminExists = userRepository.findAll().stream()
                    .anyMatch(user -> authorityRepository.findByUser(user).stream()
                            .anyMatch(auth -> auth.getAuthority() == Role.ROLE_ADMIN));

            if (adminExists) {
                logger.info("Admin user already exists. Skipping admin creation.");
                return;
            }

            // Check if admin username is already taken (by a non-admin user)
            Optional<User> existingUser = userRepository.findByUsername("admin");
            if (existingUser.isPresent()) {
                logger.warn("Username 'admin' exists but user is not an admin. Please promote this user manually.");
                return;
            }

            // Create default admin user
            logger.info("No admin user found. Creating default admin user...");

            User adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setEmail("admin@eventregistration.com");
            adminUser.setPassword(passwordEncoder.encode("admin123"));
            adminUser.setFirstName("Admin");
            adminUser.setLastName("User");
            adminUser.setEnabled(true);
            adminUser.setCreatedAt(LocalDateTime.now());
            adminUser.setUpdatedAt(LocalDateTime.now());

            User savedAdmin = userRepository.save(adminUser);

            // Assign ROLE_USER
            Authority userAuthority = new Authority();
            userAuthority.setUser(savedAdmin);
            userAuthority.setAuthority(Role.ROLE_USER);
            authorityRepository.save(userAuthority);

            // Assign ROLE_ADMIN
            Authority adminAuthority = new Authority();
            adminAuthority.setUser(savedAdmin);
            adminAuthority.setAuthority(Role.ROLE_ADMIN);
            authorityRepository.save(adminAuthority);

            logger.info("✓ Default admin user created successfully!");
            logger.info("  Username: admin");
            logger.info("  Password: admin123");
            logger.warn("⚠ WARNING: Change the default password in production!");
        };
    }
}
