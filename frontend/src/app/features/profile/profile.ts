import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ProfileService, UserProfile } from '../../core/services/profile.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './profile.html',
  styleUrl: './profile.css'
})
export class ProfileComponent implements OnInit {

  private profileService = inject(ProfileService);
  // The app is zoneless: async callbacks must request a re-render explicitly.
  private cdr = inject(ChangeDetectorRef);

  profile: UserProfile = {
    name: '',
    age: null,
    gender: null,
    heightCm: null,
    weightKg: null,
    dietPreference: null,
    activityLevel: null,
    dailyCalorieTarget: null
  };

  loading = true;
  saving = false;
  successMessage = '';
  errorMessage = '';

  ngOnInit(): void {
    this.loadProfile();
  }

  loadProfile(): void {
    this.loading = true;
    this.errorMessage = '';

    this.profileService.getProfile().subscribe({
      next: (profile) => {
        this.profile = profile;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Failed to load profile:', error);
        this.errorMessage = 'Failed to load your profile.';
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  saveProfile(): void {
    this.saving = true;
    this.successMessage = '';
    this.errorMessage = '';

    this.profileService.updateProfile(this.profile).subscribe({
      next: (updatedProfile) => {
        this.profile = updatedProfile;
        this.successMessage = 'Profile updated successfully.';
        this.saving = false;
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Failed to update profile:', error);
        this.errorMessage = error.error?.message || 'Failed to update your profile.';
        this.saving = false;
        this.cdr.markForCheck();
      }
    });
  }
}