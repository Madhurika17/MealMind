package com.mealmind.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.mealmind.backend.dto.profile.ProfileUpdateRequest;
import com.mealmind.backend.entity.ActivityLevel;
import com.mealmind.backend.entity.DietPreference;
import com.mealmind.backend.entity.Gender;
import com.mealmind.backend.entity.User;
import com.mealmind.backend.entity.UserProfile;
import com.mealmind.backend.exception.ProfileNotFoundException;
import com.mealmind.backend.repository.UserProfileRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    private ProfileService profileService;

    @BeforeEach
    void setUp() {
        profileService = new ProfileService(userProfileRepository);
    }

    @Test
    void getProfileReturnsOnlyRequestedUsersProfile() {
        var user = new User("user-a", "password-hash");
        var profile = new UserProfile(user, "Asha Sharma");
        when(userProfileRepository.findByUserId(1L)).thenReturn(Optional.of(profile));

        var response = profileService.getProfile(1L);

        assertThat(response.name()).isEqualTo("Asha Sharma");
    }

    @Test
    void updateProfileUpdatesExistingProfile() {
        var user = new User("user-a", "password-hash");
        var profile = new UserProfile(user, "Asha Sharma");
        when(userProfileRepository.findByUserId(1L)).thenReturn(Optional.of(profile));
        var request = new ProfileUpdateRequest(
                "Madhurika",
                22,
                Gender.FEMALE,
                165.0,
                60.0,
                ActivityLevel.MODERATE,
                DietPreference.VEGETARIAN,
                2_000.0);

        var response = profileService.updateProfile(1L, request);

        assertThat(response.name()).isEqualTo("Madhurika");
        assertThat(response.age()).isEqualTo(22);
        assertThat(response.gender()).isEqualTo(Gender.FEMALE);
        assertThat(response.heightCm()).isEqualTo(165.0);
        assertThat(response.weightKg()).isEqualTo(60.0);
        assertThat(response.activityLevel()).isEqualTo(ActivityLevel.MODERATE);
        assertThat(response.dietPreference()).isEqualTo(DietPreference.VEGETARIAN);
        assertThat(response.dailyCalorieTarget()).isEqualTo(2_000.0);
    }

    @Test
    void getProfileRejectsMissingProfile() {
        when(userProfileRepository.findByUserId(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> profileService.getProfile(1L))
                .isInstanceOf(ProfileNotFoundException.class)
                .hasMessage("Profile not found");
    }
}
