package com.example.eventregistration.userservice.controller;

import com.example.eventregistration.userservice.dto.JwtResponse;
import com.example.eventregistration.userservice.dto.LoginRequest;
import com.example.eventregistration.userservice.dto.UserRegistrationDto;
import com.example.eventregistration.userservice.entity.User;
import com.example.eventregistration.userservice.repository.UserRepository;
import com.example.eventregistration.userservice.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            JwtResponse jwtResponse = authService.login(loginRequest);
            return ResponseEntity.ok(jwtResponse);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserRegistrationDto registrationDto) {
        try {
            JwtResponse jwtResponse = authService.register(registrationDto);
            return ResponseEntity.ok(jwtResponse);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/check-username")
    public ResponseEntity<Map<String, Boolean>> checkUsername(@RequestParam String username) {
        boolean exists = userRepository.existsByUsername(username);
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-email")
    public ResponseEntity<Map<String, Boolean>> checkEmail(@RequestParam String email) {
        boolean exists = userRepository.existsByEmail(email);
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(Authentication authentication) {
        // Manual role check for debugging
        if (authentication == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        
        // Debug: Log the authorities
        System.out.println("User: " + authentication.getName());
        System.out.println("Authorities: " + authentication.getAuthorities());
        
        boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
            
        if (!isAdmin) {
            return ResponseEntity.status(403).body(Map.of("error", "Admin access required. Your roles: " + 
                authentication.getAuthorities().stream().map(a -> a.getAuthority()).toList()));
        }
        
        // Return users without sensitive data
        List<User> users = userRepository.findAll();
        List<Map<String, Object>> safeUsers = users.stream()
            .map(user -> {
                Map<String, Object> safeUser = new HashMap<>();
                safeUser.put("id", user.getId());
                safeUser.put("username", user.getUsername());
                safeUser.put("email", user.getEmail());
                safeUser.put("firstName", user.getFirstName());
                safeUser.put("lastName", user.getLastName());
                safeUser.put("enabled", user.isEnabled());
                safeUser.put("createdAt", user.getCreatedAt());
                safeUser.put("roles", user.getAuthorities().stream()
                    .map(auth -> auth.getAuthority()).toList());
                return safeUser;
            }).toList();
            
        return ResponseEntity.ok(safeUsers);
    }

    /**
     * Promote a user to admin role (Admin only)
     */
    @PutMapping("/users/{userId}/promote")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> promoteUserToAdmin(@PathVariable Long userId, Authentication authentication) {
        try {
            // Debug: Log the promotion attempt
            System.out.println("Admin '" + authentication.getName() + "' attempting to promote user ID: " + userId);
            
            Map<String, Object> result = authService.promoteUserToAdmin(userId);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Demote a user from admin role (Admin only)
     */
    @PutMapping("/users/{userId}/demote")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> demoteUserFromAdmin(@PathVariable Long userId, Authentication authentication) {
        try {
            // Debug: Log the demotion attempt
            System.out.println("Admin '" + authentication.getName() + "' attempting to demote user ID: " + userId);
            
            Map<String, Object> result = authService.demoteUserFromAdmin(userId);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Get user by ID (Admin only) - Useful for verifying user before promotion/demotion
     */
    @GetMapping("/users/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> getUserById(@PathVariable Long userId, Authentication authentication) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

            // Return user without sensitive data
            Map<String, Object> safeUser = new HashMap<>();
            safeUser.put("id", user.getId());
            safeUser.put("username", user.getUsername());
            safeUser.put("email", user.getEmail());
            safeUser.put("firstName", user.getFirstName());
            safeUser.put("lastName", user.getLastName());
            safeUser.put("enabled", user.isEnabled());
            safeUser.put("createdAt", user.getCreatedAt());
            safeUser.put("updatedAt", user.getUpdatedAt());
            safeUser.put("roles", user.getAuthorities().stream()
                    .map(auth -> auth.getAuthority()).toList());

            return ResponseEntity.ok(safeUser);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}