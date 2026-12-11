package com.mealmind.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mealmind.backend.config.SecurityConfig;
import com.mealmind.backend.dto.profile.ProfileResponse;
import com.mealmind.backend.entity.ActivityLevel;
import com.mealmind.backend.entity.DietPreference;
import com.mealmind.backend.entity.Gender;
import com.mealmind.backend.exception.GlobalExceptionHandler;
import com.mealmind.backend.exception.ProfileNotFoundException;
import com.mealmind.backend.security.JwtAuthenticationFilter;
import com.mealmind.backend.security.JwtService;
import com.mealmind.backend.service.ProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProfileController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, JwtAuthenticationFilter.class, JwtService.class})
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ProfileService profileService;

    @Test
    void getProfileWithValidJwtReturnsProfile() throws Exception {
        when(profileService.getProfile(1L)).thenReturn(profileResponse("Madhurika"));

        mockMvc.perform(get("/api/v1/profile")
                        .header("Authorization", "Bearer " + jwtService.generateToken(1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Madhurika"))
                .andExpect(jsonPath("$.activityLevel").value("MODERATE"));

        verify(profileService).getProfile(1L);
        verify(profileService, never()).getProfile(2L);
    }

    @Test
    void updateProfileWithValidJwtUpdatesOnlyAuthenticatedUsersProfile() throws Exception {
        when(profileService.updateProfile(eq(1L), any())).thenReturn(profileResponse("Madhurika"));

        mockMvc.perform(put("/api/v1/profile")
                        .header("Authorization", "Bearer " + jwtService.generateToken(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProfileRequest()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Madhurika"));

        verify(profileService).updateProfile(eq(1L), any());
        verify(profileService, never()).updateProfile(eq(2L), any());
    }

    @Test
    void getProfileWithoutJwtReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/profile"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateProfileWithoutJwtReturnsUnauthorized() throws Exception {
        mockMvc.perform(put("/api/v1/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProfileRequest()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateProfileRejectsInvalidData() throws Exception {
        mockMvc.perform(put("/api/v1/profile")
                        .header("Authorization", "Bearer " + jwtService.generateToken(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","age":0,"heightCm":20,"weightKg":5,
                                 "activityLevel":null,"dietPreference":null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.allOf(
                        org.hamcrest.Matchers.containsString("Age must be at least 1"),
                        org.hamcrest.Matchers.containsString("Height must be at least 50 cm"))));
    }

    @Test
    void getProfileReturnsNotFoundWhenProfileDoesNotExist() throws Exception {
        when(profileService.getProfile(1L)).thenThrow(new ProfileNotFoundException());

        mockMvc.perform(get("/api/v1/profile")
                        .header("Authorization", "Bearer " + jwtService.generateToken(1L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Profile not found"));
    }

    private ProfileResponse profileResponse(String name) {
        return new ProfileResponse(
                name,
                22,
                Gender.FEMALE,
                165.0,
                60.0,
                ActivityLevel.MODERATE,
                DietPreference.VEGETARIAN,
                2_000.0);
    }

    private String validProfileRequest() {
        return """
                {"name":"Madhurika","age":22,"gender":"FEMALE","heightCm":165,"weightKg":60,
                 "activityLevel":"MODERATE","dietPreference":"VEGETARIAN","dailyCalorieTarget":2000}
                """;
    }
}
