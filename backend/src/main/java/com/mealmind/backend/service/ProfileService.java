package com.mealmind.backend.service;

import com.mealmind.backend.dto.profile.ProfileResponse;
import com.mealmind.backend.dto.profile.ProfileUpdateRequest;
import com.mealmind.backend.entity.UserProfile;
import com.mealmind.backend.exception.ProfileNotFoundException;
import com.mealmind.backend.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final UserProfileRepository userProfileRepository;

    public ProfileService(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(Long userId) {
        return toResponse(findProfile(userId));
    }

    @Transactional
    public ProfileResponse updateProfile(Long userId, ProfileUpdateRequest request) {
        var profile = findProfile(userId);
        profile.updateProfile(
                request.name(),
                request.age(),
                request.gender(),
                request.heightCm(),
                request.weightKg(),
                request.activityLevel(),
                request.dietPreference(),
                request.dailyCalorieTarget());

        return toResponse(profile);
    }

    private UserProfile findProfile(Long userId) {
        return userProfileRepository.findByUserId(userId)
                .orElseThrow(ProfileNotFoundException::new);
    }

    private ProfileResponse toResponse(UserProfile profile) {
        return new ProfileResponse(
                profile.getName(),
                profile.getAge(),
                profile.getGender(),
                profile.getHeightCm(),
                profile.getWeightKg(),
                profile.getActivityLevel(),
                profile.getDietPreference(),
                profile.getDailyCalorieTarget());
    }
}
