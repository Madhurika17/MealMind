import { Component, OnInit, inject, DestroyRef } from '@angular/core';
import { ProfileService, UserProfile } from '../../core/services/profile.service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit {

  private profileService = inject(ProfileService);
  private destroyRef = inject(DestroyRef);

  profile: UserProfile | null = null;
  loading = true;
  error = '';

  ngOnInit(): void {
    this.loadProfile();
  }

  private loadProfile(): void {
    this.profileService.getProfile().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (profile) => {
        this.profile = profile;
        this.loading = false;
      },
      error: (error) => {
        console.error('Failed to load profile:', error);
        this.error = 'Unable to load your profile.';
        this.loading = false;
      }
    });
  }
}