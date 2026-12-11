import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  // The app is zoneless: async callbacks must request a re-render explicitly.
  private cdr = inject(ChangeDetectorRef);

  showPassword = false;
  isLoading = false;
  errorMessage = '';
  readonly sessionExpired = this.route.snapshot.queryParamMap.has('sessionExpired');

  loginForm = this.fb.nonNullable.group({
    username: ['', [Validators.required]],
    password: ['', [Validators.required]]
  });

  togglePasswordVisibility(): void {
    this.showPassword = !this.showPassword;
  }

  onSubmit(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';
    const credentials = this.loginForm.getRawValue();

    this.authService.login(credentials).subscribe({
      next: () => {
        this.isLoading = false;
        this.router.navigateByUrl(this.safeReturnUrl());
      },
      error: (error: HttpErrorResponse) => {
        console.error('Login failed:', error);
        this.isLoading = false;
        this.errorMessage = error.status === 0
          ? 'Cannot reach the server. Please check your connection and try again.'
          : error.error?.message || 'Invalid username or password.';
        this.cdr.markForCheck();
      }
    });
  }

  /** Only allow in-app paths so a crafted link cannot redirect elsewhere after login. */
  private safeReturnUrl(): string {
    const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
    return returnUrl && returnUrl.startsWith('/') && !returnUrl.startsWith('//') ? returnUrl : '/dashboard';
  }
}
