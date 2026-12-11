package com.mealmind.backend.service;

import com.mealmind.backend.dto.auth.LoginRequest;
import com.mealmind.backend.dto.auth.LoginResponse;
import com.mealmind.backend.dto.auth.RegisterRequest;
import com.mealmind.backend.dto.auth.RegisterResponse;
import com.mealmind.backend.entity.User;
import com.mealmind.backend.entity.UserProfile;
import com.mealmind.backend.exception.InvalidCredentialsException;
import com.mealmind.backend.exception.UsernameAlreadyExistsException;
import com.mealmind.backend.repository.UserProfileRepository;
import com.mealmind.backend.repository.UserRepository;
import com.mealmind.backend.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            UserProfileRepository userProfileRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new UsernameAlreadyExistsException();
        }

        var user = userRepository.save(new User(
                request.username(),
                passwordEncoder.encode(request.password())));

        var userProfile = userProfileRepository.save(new UserProfile(user, request.name()));

        return new RegisterResponse(
                user.getId(),
                user.getUsername(),
                userProfile.getName(),
                user.getCreatedAt());
    }

    public LoginResponse login(LoginRequest request) {
        var user = userRepository.findByUsername(request.username())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return new LoginResponse(
                jwtService.generateToken(user.getId(), user.getRole()),
                "Bearer",
                jwtService.getExpirationSeconds());
    }
}
