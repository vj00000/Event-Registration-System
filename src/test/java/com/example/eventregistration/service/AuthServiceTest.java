package com.example.eventregistration.service;

import com.example.eventregistration.dto.JwtResponse;
import com.example.eventregistration.dto.LoginRequest;
import com.example.eventregistration.dto.UserRegistrationDto;
import com.example.eventregistration.entity.Authority;
import com.example.eventregistration.entity.Role;
import com.example.eventregistration.entity.User;
import com.example.eventregistration.repository.AuthorityRepository;
import com.example.eventregistration.repository.UserRepository;
import com.example.eventregistration.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthorityRepository authorityRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private Authentication authentication;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private Authority userAuthority;
    private Authority adminAuthority;
    private LoginRequest loginRequest;
    private UserRegistrationDto registrationDto;

    @BeforeEach
    void setUp() {
        // Create test user
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("encodedPassword");
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setEnabled(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());

        // Create authorities
        userAuthority = new Authority();
        userAuthority.setId(1L);
        userAuthority.setUser(testUser);
        userAuthority.setAuthority(Role.ROLE_USER);

        adminAuthority = new Authority();
        adminAuthority.setId(2L);
        adminAuthority.setUser(testUser);
        adminAuthority.setAuthority(Role.ROLE_ADMIN);

        testUser.setAuthorities(Set.of(userAuthority));

        // Create request objects
        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password");

        registrationDto = new UserRegistrationDto();
        registrationDto.setUsername("newuser");
        registrationDto.setEmail("new@example.com");
        registrationDto.setPassword("password");
        registrationDto.setFirstName("New");
        registrationDto.setLastName("User");
    }

    @Test
    void login_Success_ReturnsJwtResponse() {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(jwtUtil.generateToken(eq("testuser"), any(Map.class))).thenReturn("jwt-token");
        when(jwtUtil.getExpirationTime()).thenReturn(86400000L);

        // Act
        JwtResponse result = authService.login(loginRequest);

        // Assert
        assertNotNull(result);
        assertEquals("jwt-token", result.getToken());
        assertEquals("Bearer", result.getType());
        assertEquals(86400000L, result.getExpirationTime());
        assertEquals(1L, result.getId());
        assertEquals("testuser", result.getUsername());
        assertEquals("test@example.com", result.getEmail());
        assertEquals(List.of("ROLE_USER"), result.getRoles());

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository).findByUsername("testuser");
        verify(jwtUtil).generateToken(eq("testuser"), any(Map.class));
    }

    @Test
    void login_InvalidCredentials_ThrowsRuntimeException() {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.login(loginRequest));
        
        assertEquals("Invalid username or password", exception.getMessage());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void register_Success_ReturnsJwtResponse() {
        // Arrange
        User newUser = new User();
        newUser.setId(2L);
        newUser.setUsername("newuser");
        newUser.setEmail("new@example.com");
        newUser.setFirstName("New");
        newUser.setLastName("User");

        when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(newUser);
        when(authorityRepository.save(any(Authority.class))).thenReturn(userAuthority);
        when(jwtUtil.generateToken(eq("newuser"), any(Map.class))).thenReturn("jwt-token");
        when(jwtUtil.getExpirationTime()).thenReturn(86400000L);

        // Act
        JwtResponse result = authService.register(registrationDto);

        // Assert
        assertNotNull(result);
        assertEquals("jwt-token", result.getToken());
        assertEquals("Bearer", result.getType());
        assertEquals(2L, result.getId());
        assertEquals("newuser", result.getUsername());
        assertEquals("new@example.com", result.getEmail());
        assertEquals(List.of("ROLE_USER"), result.getRoles());

        verify(userRepository).findByUsername("newuser");
        verify(userRepository).findByEmail("new@example.com");
        verify(passwordEncoder).encode("password");
        verify(userRepository).save(any(User.class));
        verify(authorityRepository).save(any(Authority.class));
    }

    @Test
    void promoteUserToAdmin_Success_ReturnsPromotionDetails() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(authorityRepository.save(any(Authority.class))).thenReturn(adminAuthority);
        when(userRepository.save(testUser)).thenReturn(testUser);

        // Act
        Map<String, Object> result = authService.promoteUserToAdmin(1L);

        // Assert
        assertNotNull(result);
        assertEquals(true, result.get("success"));
        assertEquals("User 'testuser' has been promoted to admin", result.get("message"));
        assertEquals(1L, result.get("userId"));
        assertEquals("testuser", result.get("username"));
        assertEquals("test@example.com", result.get("email"));
        assertNotNull(result.get("promotedAt"));

        verify(userRepository).findById(1L);
        verify(authorityRepository).save(any(Authority.class));
        verify(userRepository).save(testUser);
    }

    @Test
    void promoteUserToAdmin_UserAlreadyAdmin_ThrowsRuntimeException() {
        // Arrange
        testUser.setAuthorities(Set.of(userAuthority, adminAuthority));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.promoteUserToAdmin(1L));
        
        assertEquals("User 'testuser' is already an admin", exception.getMessage());
        verify(userRepository).findById(1L);
        verify(authorityRepository, never()).save(any(Authority.class));
    }

    @Test
    void demoteUserFromAdmin_Success_ReturnsDemotionDetails() {
        // Arrange
        testUser.setAuthorities(Set.of(userAuthority, adminAuthority));
        User updatedUser = new User();
        updatedUser.setId(1L);
        updatedUser.setUsername("testuser");
        updatedUser.setEmail("test@example.com");
        updatedUser.setAuthorities(Set.of(userAuthority)); // Only USER role left

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser))
                .thenReturn(Optional.of(updatedUser));
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);

        // Act
        Map<String, Object> result = authService.demoteUserFromAdmin(1L);

        // Assert
        assertNotNull(result);
        assertEquals(true, result.get("success"));
        assertEquals("User 'testuser' has been demoted from admin", result.get("message"));
        assertEquals(1L, result.get("userId"));
        assertEquals("testuser", result.get("username"));
        assertEquals("test@example.com", result.get("email"));
        assertEquals(List.of("ROLE_USER"), result.get("roles"));
        assertNotNull(result.get("demotedAt"));

        verify(userRepository, times(2)).findById(1L);
        verify(authorityRepository).delete(adminAuthority);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void isUsernameAvailable_Available_ReturnsTrue() {
        // Arrange
        when(userRepository.findByUsername("newusername")).thenReturn(Optional.empty());

        // Act
        boolean result = authService.isUsernameAvailable("newusername");

        // Assert
        assertTrue(result);
        verify(userRepository).findByUsername("newusername");
    }

    @Test
    void isEmailAvailable_Available_ReturnsTrue() {
        // Arrange
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());

        // Act
        boolean result = authService.isEmailAvailable("new@example.com");

        // Assert
        assertTrue(result);
        verify(userRepository).findByEmail("new@example.com");
    }
}