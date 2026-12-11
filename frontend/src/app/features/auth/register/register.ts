import { Component, inject, ChangeDetectorRef } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css'
})
export class Register {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);
  // The app is zoneless: async callbacks must request a re-render explicitly.
  private cdr = inject(ChangeDetectorRef);

  loading = false;
  errorMessage = '';
  showPassword = false;
  showConfirmPassword = false;

  registerForm = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    username: ['', [Validators.required, Validators.maxLength(255)]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
    confirmPassword: ['', [Validators.required]]
  });

  onSubmit(): void {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    const details = this.registerForm.getRawValue();

    if (details.password !== details.confirmPassword) {
      this.errorMessage = 'Passwords do not match.';
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    this.authService.register({
      name: details.name.trim(),
      username: details.username.trim(),
      password: details.password
    }).subscribe({
      next: () => {
        this.authService.login({
          username: details.username.trim(),
          password: details.password
        }).subscribe({
          next: () => {
            this.router.navigate(['/onboarding']);
          },
          error: () => {
            this.loading = false;
            this.errorMessage =
              'Your account was created, but automatic login failed. Please log in.';
            this.router.navigate(['/login']);
          }
        });
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage =
          error.error?.message || 'Unable to create your account. Please try again.';
        this.cdr.markForCheck();
      }
    });
  }
}