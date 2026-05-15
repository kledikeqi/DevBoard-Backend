package com.imtech.devboard.service;

import com.imtech.devboard.dto.request.RegisterRequest;
import com.imtech.devboard.entity.Team;
import com.imtech.devboard.entity.User;
import com.imtech.devboard.exception.DuplicateResourceException;
import com.imtech.devboard.repository.TeamMemberRepository;
import com.imtech.devboard.repository.TeamRepository;
import com.imtech.devboard.repository.UserRepository;
import com.imtech.devboard.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtUtils jwtUtils;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TeamRepository teamRepository;
    @Mock
    private TeamMemberRepository teamMemberRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private User testUser;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest("test@example.com", "password123", "John", "Doe");
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .passwordHash("encoded-password")
                .firstName("John")
                .lastName("Doe")
                .build();
    }

    @Test
    void register_shouldCreateUserAndReturnToken() {
        when(userRepository.existsByEmail(registerRequest.email())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.password())).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> {
            Team team = invocation.getArgument(0);
            team.setId(UUID.randomUUID());
            return team;
        });
        when(jwtUtils.generateToken(testUser.getEmail())).thenReturn("mock-token");

        var response = authService.register(registerRequest);

        assertNotNull(response);
        assertEquals("mock-token", response.token());
        assertEquals(testUser.getEmail(), response.user().email());
        verify(userRepository).save(any(User.class));
        verify(teamRepository).save(any(Team.class));
        verify(teamMemberRepository).save(any());
    }

    @Test
    void register_shouldThrowExceptionWhenEmailExists() {
        when(userRepository.existsByEmail(registerRequest.email())).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(registerRequest));

        verify(userRepository, never()).save(any());
    }
}
