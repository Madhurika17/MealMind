package com.mealmind.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mealmind.backend.dto.auth.RegisterRequest;
import com.mealmind.backend.dto.auth.LoginRequest;
import com.mealmind.backend.entity.Role;
import com.mealmind.backend.entity.User;
import com.mealmind.backend.entity.UserProfile;
import com.mealmind.backend.exception.InvalidCredentialsException;
import com.mealmind.backend.exception.UsernameAlreadyExistsException;
import com.mealmind.backend.repository.UserProfileRepository;
import com.mealmind.backend.repository.UserRepository;
import com.mealmind.backend.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private JwtService jwtService;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    @Captor
    private ArgumentCaptor<UserProfile> userProfileCaptor;

    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthService(userRepository, userProfileRepository, passwordEncoder, jwtService);
    }

    @Test
    void registerCreatesUserAndProfileWithHashedPassword() {
        var request = new RegisterRequest("9876543210", "securePassword", "Asha Sharma");
        when(userRepository.existsByUsername(request.username())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = authService.register(request);

        verify(userRepository).save(userCaptor.capture());
        verify(userProfileRepository).save(userProfileCaptor.capture());
        assertThat(userCaptor.getValue().getUsername()).isEqualTo(request.username());
        assertThat(userCaptor.getValue().getPasswordHash()).isNotEqualTo(request.password());
        assertThat(passwordEncoder.matches(request.password(), userCaptor.getValue().getPasswordHash())).isTrue();
        assertThat(userProfileCaptor.getValue().getUser()).isSameAs(userCaptor.getValue());
        assertThat(userProfileCaptor.getValue().getName()).isEqualTo(request.name());
        assertThat(response.username()).isEqualTo(request.username());
        assertThat(response.name()).isEqualTo(request.name());
    }

    @Test
    void registerRejectsDuplicateUsername() {
        var request = new RegisterRequest("existing-user", "securePassword", "Asha Sharma");
        when(userRepository.existsByUsername(request.username())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(UsernameAlreadyExistsException.class);
    }

    @Test
    void loginReturnsJwtForValidCredentials() {
        var password = "securePassword";
        var user = new User("test@example.com", passwordEncoder.encode(password));
        ReflectionTestUtils.setField(user, "id", 1L);
        when(userRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
        when(jwtService.generateToken(1L, Role.USER)).thenReturn("signed.jwt.token");
        when(jwtService.getExpirationSeconds()).thenReturn(3_600L);

        var response = authService.login(new LoginRequest(user.getUsername(), password));

        assertThat(response.accessToken()).isEqualTo("signed.jwt.token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresIn()).isEqualTo(3_600L);
    }

    @Test
    void loginRejectsUnknownUsername() {
        when(userRepository.findByUsername("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("missing@example.com", "securePassword")))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid username or password");
    }

    @Test
    void loginRejectsInvalidPassword() {
        var user = new User("test@example.com", passwordEncoder.encode("correctPassword"));
        when(userRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(new LoginRequest(user.getUsername(), "incorrectPassword")))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid username or password");
    }
}
