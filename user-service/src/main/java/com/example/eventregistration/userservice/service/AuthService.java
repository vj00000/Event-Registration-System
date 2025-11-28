package com.example.eventregistration.userservice.service;

import com.example.eventregistration.userservice.dto.JwtResponse;
import com.example.eventregistration.userservice.dto.LoginRequest;
import com.example.eventregistration.userservice.dto.UserRegistrationDto;
import com.example.eventregistration.userservice.entity.Authority;
import com.example.eventregistration.userservice.entity.Role;
import com.example.eventregistration.userservice.entity.User;
import com.example.eventregistration.userservice.repository.AuthorityRepository;
import com.example.eventregistration.userservice.repository.UserRepository;
import com.example.eventregistration.userservice.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthorityRepository authorityRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public JwtResponse login(LoginRequest loginRequest) {
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
                )
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Generate JWT token with user roles
            Map<String, Object> claims = new HashMap<>();
            List<String> roles = user.getUserAuthorities().stream()
                    .map(auth -> auth.getAuthority().name())
                    .collect(Collectors.toList());
            claims.put("roles", roles);
            claims.put("userId", user.getId());
            claims.put("email", user.getEmail());
            claims.put("fullName", user.getFirstName() + " " + user.getLastName());

            String token = jwtUtil.generateToken(userDetails.getUsername(), claims);

            return new JwtResponse(
                token,
                "Bearer",
                jwtUtil.getExpirationTime(),
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                roles
            );

        } catch (BadCredentialsException e) {
            throw new RuntimeException("Invalid username or password");
        }
    }

    public JwtResponse register(UserRegistrationDto registrationDto) {
        // Check if username already exists
        if (userRepository.findByUsername(registrationDto.getUsername()).isPresent()) {
            throw new RuntimeException("Username is already taken");
        }

        // Check if email already exists
        if (userRepository.findByEmail(registrationDto.getEmail()).isPresent()) {
            throw new RuntimeException("Email is already registered");
        }

        // Create new user
        User user = new User();
        user.setUsername(registrationDto.getUsername());
        user.setEmail(registrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        user.setFirstName(registrationDto.getFirstName());
        user.setLastName(registrationDto.getLastName());
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        // Save user
        User savedUser = userRepository.save(user);

        // Assign default role (USER)
        Authority userAuthority = new Authority();
        userAuthority.setUser(savedUser);
        userAuthority.setAuthority(Role.ROLE_USER);
        authorityRepository.save(userAuthority);

        // Generate JWT token
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", List.of(Role.ROLE_USER.name()));
        claims.put("userId", savedUser.getId());
        claims.put("email", savedUser.getEmail());
        claims.put("fullName", savedUser.getFirstName() + " " + savedUser.getLastName());

        String token = jwtUtil.generateToken(savedUser.getUsername(), claims);

        return new JwtResponse(
            token,
            "Bearer",
            jwtUtil.getExpirationTime(),
            savedUser.getId(),
            savedUser.getUsername(),
            savedUser.getEmail(),
            List.of(Role.ROLE_USER.name())
        );
    }

    public boolean isUsernameAvailable(String username) {
        return !userRepository.findByUsername(username).isPresent();
    }

    public boolean isEmailAvailable(String email) {
        return !userRepository.findByEmail(email).isPresent();
    }

    /**
     * Promote a user to admin role
     * @param userId The ID of the user to promote
     * @return Map with promotion details
     */
    public Map<String, Object> promoteUserToAdmin(Long userId) {
        // Find the user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        // Check if user already has admin role
        boolean hasAdminRole = user.getUserAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority() == Role.ROLE_ADMIN);

        if (hasAdminRole) {
            throw new RuntimeException("User '" + user.getUsername() + "' is already an admin");
        }

        // Add admin role
        Authority adminAuthority = new Authority();
        adminAuthority.setUser(user);
        adminAuthority.setAuthority(Role.ROLE_ADMIN);
        authorityRepository.save(adminAuthority);

        // Update user's updated timestamp
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Return promotion details
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "User '" + user.getUsername() + "' has been promoted to admin");
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("email", user.getEmail());
        
        // Get updated roles
        List<String> updatedRoles = user.getUserAuthorities().stream()
                .map(auth -> auth.getAuthority().name())
                .collect(Collectors.toList());
        result.put("roles", updatedRoles);
        result.put("promotedAt", LocalDateTime.now());

        return result;
    }

    /**
     * Demote a user from admin role (remove admin role but keep user role)
     * @param userId The ID of the user to demote
     * @return Map with demotion details
     */
    public Map<String, Object> demoteUserFromAdmin(Long userId) {
        // Find the user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        // Check if user has admin role
        Authority adminAuthority = user.getUserAuthorities().stream()
                .filter(auth -> auth.getAuthority() == Role.ROLE_ADMIN)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("User '" + user.getUsername() + "' is not an admin"));

        // Remove admin role
        authorityRepository.delete(adminAuthority);

        // Refresh user to get updated authorities and update timestamp
        User updatedUser = userRepository.findById(userId).orElse(user);
        updatedUser.setUpdatedAt(LocalDateTime.now());
        userRepository.save(updatedUser);

        // Return demotion details
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "User '" + updatedUser.getUsername() + "' has been demoted from admin");
        result.put("userId", updatedUser.getId());
        result.put("username", updatedUser.getUsername());
        result.put("email", updatedUser.getEmail());
        
        // Get updated roles
        List<String> updatedRoles = updatedUser.getUserAuthorities().stream()
                .map(auth -> auth.getAuthority().name())
                .collect(Collectors.toList());
        result.put("roles", updatedRoles);
        result.put("demotedAt", LocalDateTime.now());

        return result;
    }
}