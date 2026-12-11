import { Component, inject, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ProfileService, UserProfile } from '../../core/services/profile.service';

@Component({
  selector: 'app-onboarding',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './onboarding.html',
  styleUrl: './onboarding.css'
})
export class OnboardingComponent {
  private profileService = inject(ProfileService);
  private router = inject(Router);
  // The app is zoneless: async callbacks must request a re-render explicitly.
  private cdr = inject(ChangeDetectorRef);

  currentStep = 1;
  loading = true;
  saving = false;
  errorMessage = '';

  profile: UserProfile = {
    name: '',
    age: null,
    heightCm: null,
    weightKg: null,
    activityLevel: null,
    dietPreference: null,
    dailyCalorieTarget: null
  };

  constructor() {
    this.profileService.getProfile().subscribe({
      next: (profile) => {
        this.profile = {
          ...this.profile,
          ...profile
        };
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.loading = false;
        this.errorMessage = 'Could not load your account details. Please try again.';
        this.cdr.markForCheck();
      }
    });
  }

  nextStep(): void {
    if (this.currentStep < 3) {
      this.currentStep++;
    }
  }

  previousStep(): void {
    if (this.currentStep > 1) {
      this.currentStep--;
    }
  }

  finishOnboarding(): void {
    this.saving = true;
    this.errorMessage = '';

    this.profileService.updateProfile(this.profile).subscribe({
      next: () => {
        this.router.navigate(['/dashboard']);
      },
      error: (error) => {
        console.error('Onboarding save failed:', error);
        this.errorMessage =
          error.error?.message || 'We could not save your details. Please try again.';
        this.saving = false;
        this.cdr.markForCheck();
      }
    });
  }

  skipOnboarding(): void {
    // Name was already saved during registration.
    // Saving here also ensures the profile API is reached consistently.
    this.finishOnboarding();
  }
}