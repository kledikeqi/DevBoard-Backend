package com.imtech.devboard.service;

import com.imtech.devboard.dto.request.AuthRequest;
import com.imtech.devboard.dto.request.RegisterRequest;
import com.imtech.devboard.dto.response.AuthResponse;
import com.imtech.devboard.dto.response.UserResponse;
import com.imtech.devboard.entity.Team;
import com.imtech.devboard.entity.TeamMember;
import com.imtech.devboard.entity.User;
import com.imtech.devboard.entity.enums.MemberRole;
import com.imtech.devboard.exception.DuplicateResourceException;
import com.imtech.devboard.exception.InvalidCredentialsException;
import com.imtech.devboard.repository.TeamMemberRepository;
import com.imtech.devboard.repository.TeamRepository;
import com.imtech.devboard.repository.UserRepository;
import com.imtech.devboard.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already registered: " + request.email());
        }

        User user = User.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .firstName(request.firstName())
                .lastName(request.lastName())
                .build();

        User savedUser = userRepository.save(user);

        Team personalTeam = teamRepository.save(Team.builder()
                .name(savedUser.getFirstName() + "'s Team")
                .description("Personal DevBoard workspace")
                .build());
        teamMemberRepository.save(TeamMember.builder()
                .team(personalTeam)
                .user(savedUser)
                .role(MemberRole.ADMIN)
                .build());

        log.info("Registered new user: {}", savedUser.getEmail());

        String token = jwtUtils.generateToken(savedUser.getEmail());
        return new AuthResponse(token, UserResponse.from(savedUser));
    }

    public AuthResponse login(AuthRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));

            String email = authentication.getName();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new InvalidCredentialsException("User not found"));

            String token = jwtUtils.generateToken(email);
            log.info("User logged in: {}", email);

            return new AuthResponse(token, UserResponse.from(user));

        } catch (AuthenticationException e) {
            log.warn("Login failed for email: {}", request.email());
            throw new InvalidCredentialsException("Invalid email or password");
        }
    }
}
