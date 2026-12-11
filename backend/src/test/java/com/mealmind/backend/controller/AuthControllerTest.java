package com.mealmind.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mealmind.backend.config.SecurityConfig;
import com.mealmind.backend.dto.auth.LoginResponse;
import com.mealmind.backend.dto.auth.RegisterResponse;
import com.mealmind.backend.exception.GlobalExceptionHandler;
import com.mealmind.backend.exception.InvalidCredentialsException;
import com.mealmind.backend.exception.UsernameAlreadyExistsException;
import com.mealmind.backend.service.AuthService;
import com.mealmind.backend.security.JwtAuthenticationFilter;
import com.mealmind.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({AuthController.class, ProtectedEndpointTestController.class})
@Import({SecurityConfig.class, GlobalExceptionHandler.class, JwtAuthenticationFilter.class, JwtService.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @Autowired
    private JwtService jwtService;

    @Test
    void registerAllowsUnauthenticatedRequestAndReturnsCreated() throws Exception {
        when(authService.register(any())).thenReturn(new RegisterResponse(1L, "9876543210", "Asha Sharma", null));

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(anonymous())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"9876543210","password":"securePassword","name":"Asha Sharma"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("9876543210"))
                .andExpect(jsonPath("$.name").value("Asha Sharma"));
    }

    @Test
    void registerRejectsInvalidRequest() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .with(anonymous())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"","password":"short","name":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.allOf(
                        org.hamcrest.Matchers.containsString("Username is required"),
                        org.hamcrest.Matchers.containsString("Password must be between 8 and 72 characters"),
                        org.hamcrest.Matchers.containsString("Name is required"))));
    }

    @Test
    void registerReturnsConflictForDuplicateUsername() throws Exception {
        when(authService.register(any())).thenThrow(new UsernameAlreadyExistsException());

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(anonymous())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"existing-user","password":"securePassword","name":"Asha Sharma"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Username is already in use"));
    }

    @Test
    void loginAllowsUnauthenticatedRequestAndReturnsToken() throws Exception {
        when(authService.login(any())).thenReturn(new LoginResponse("signed.jwt.token", "Bearer", 3_600L));

        mockMvc.perform(post("/api/v1/auth/login")
                        .with(anonymous())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"test@example.com","password":"securePassword"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("signed.jwt.token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3_600));
    }

    @Test
    void loginReturnsUnauthorizedForInvalidCredentials() throws Exception {
        when(authService.login(any())).thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/v1/auth/login")
                        .with(anonymous())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"test@example.com","password":"incorrectPassword"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void protectedEndpointReturnsUnauthorizedWithoutJwt() throws Exception {
        mockMvc.perform(get("/api/v1/test/protected"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointAcceptsValidJwt() throws Exception {
        var token = jwtService.generateToken(42L);

        mockMvc.perform(get("/api/v1/test/protected")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(result -> org.assertj.core.api.Assertions.assertThat(result.getResponse().getContentAsString())
                        .isEqualTo("42"));
    }

    @Test
    void protectedEndpointRejectsInvalidJwt() throws Exception {
        mockMvc.perform(get("/api/v1/test/protected")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }
}
