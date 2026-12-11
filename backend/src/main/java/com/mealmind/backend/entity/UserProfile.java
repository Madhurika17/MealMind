package com.mealmind.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "user_profiles")
@Getter
public class UserProfile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String name;

    private Integer age;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    private Gender gender;

    @Column(name = "height_cm")
    private Double heightCm;

    @Column(name = "weight_kg")
    private Double weightKg;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_level")
    private ActivityLevel activityLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "diet_preference")
    private DietPreference dietPreference;

    @Column(name = "daily_calorie_target")
    private Double dailyCalorieTarget;

    protected UserProfile() {
    }

    public UserProfile(User user, String name) {
        this.user = user;
        this.name = name;
    }

    public void updateProfile(
            String name,
            Integer age,
            Gender gender,
            Double heightCm,
            Double weightKg,
            ActivityLevel activityLevel,
            DietPreference dietPreference,
            Double dailyCalorieTarget) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.activityLevel = activityLevel;
        this.dietPreference = dietPreference;

        if (dailyCalorieTarget != null) {
            this.dailyCalorieTarget = dailyCalorieTarget;
        }
    }

}
