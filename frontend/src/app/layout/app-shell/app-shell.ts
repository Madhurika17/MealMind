import { Component, OnInit, inject, DestroyRef, ChangeDetectorRef } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { filter } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import { ProfileService } from '../../core/services/profile.service';

/**
 * Layout for signed-in pages: shared sidebar navigation plus a <router-outlet>
 * for the active page (dashboard, meal log, meal history, profile).
 */
@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app-shell.html',
  styleUrl: './app-shell.css'
})
export class AppShellComponent implements OnInit {

  private authService = inject(AuthService);
  private profileService = inject(ProfileService);
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);

  userName = '';
  isSidebarOpen = false;

  ngOnInit(): void {
    this.loadUserName();

    // Close the mobile drawer after any navigation.
    this.router.events
      .pipe(filter(event => event instanceof NavigationEnd), takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.isSidebarOpen = false;
        this.cdr.markForCheck();
      });
  }

  private loadUserName(): void {
    this.profileService.getProfile()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (profile) => {
          this.userName = profile?.name ?? '';
          this.cdr.markForCheck();
        },
        error: () => {
          // A missing profile is fine here; the sidebar falls back to a generic avatar.
          this.userName = '';
          this.cdr.markForCheck();
        }
      });
  }

  get userInitial(): string {
    return this.userName ? this.userName[0].toUpperCase() : 'U';
  }

  toggleSidebar(): void {
    this.isSidebarOpen = !this.isSidebarOpen;
  }

  closeSidebar(): void {
    this.isSidebarOpen = false;
  }

  onLogout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
