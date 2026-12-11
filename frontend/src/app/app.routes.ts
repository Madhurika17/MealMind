import { Routes } from '@angular/router';
import { Login } from './features/auth/login/login';
import { Register } from './features/auth/register/register';
import { DashboardComponent } from './features/dashboard/dashboard';
import { ProfileComponent } from './features/profile/profile';
import { OnboardingComponent } from './features/onboarding/onboarding';
import { MealLogComponent } from './features/meals/meal-log/meal-log';
import { MealHistory } from './features/meals/meal-history/meal-history';
import { AppShellComponent } from './layout/app-shell/app-shell';
import { authGuard, guestGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },

  // Full-screen pages (no sidebar)
  { path: 'login', component: Login, canActivate: [guestGuard] },
  { path: 'register', component: Register, canActivate: [guestGuard] },
  { path: 'onboarding', component: OnboardingComponent, canActivate: [authGuard] },

  // Signed-in pages share the sidebar layout
  {
    path: '',
    component: AppShellComponent,
    canActivate: [authGuard],
    children: [
      { path: 'dashboard', component: DashboardComponent },
      { path: 'meal-log', component: MealLogComponent },
      { path: 'meal-history', component: MealHistory },
      { path: 'profile', component: ProfileComponent }
    ]
  },

  {
    path: '**',
    redirectTo: 'dashboard'
  }
];
