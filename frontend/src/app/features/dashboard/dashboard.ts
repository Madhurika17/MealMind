import {Component,OnInit,inject,DestroyRef,ChangeDetectorRef} from '@angular/core';
import { ProfileService, UserProfile } from '../../core/services/profile.service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink, RouterLinkActive, Router } from '@angular/router';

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
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  profile: UserProfile | null = null;
  loading = true;
  error = '';
  isSidebarOpen = false;

  ngOnInit(): void {
    this.loadProfile();
  }

  toggleSidebar(): void {
    this.isSidebarOpen = !this.isSidebarOpen;
  }

  closeSidebar(): void {
    this.isSidebarOpen = false;
  }

  onLogout(): void {
    localStorage.removeItem('token'); 
    this.router.navigate(['/login']);
  }

  private loadProfile(): void {
    console.log('[Dashboard] Starting profile request...');
    console.log('[Dashboard] Component loading:', this.loading);

    this.profileService.getProfile()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (profile) => {
          this.profile = profile;
          this.loading = false;

          this.cdr.markForCheck();
        },

        error: (error) => {
            console.error('Failed to load profile:', error);
            this.error = 'Unable to load your profile.';
            this.loading = false;

            this.cdr.markForCheck();
          },

        complete: () => {
          console.log('[Dashboard] Request completed.');
        }
      });
  }
}