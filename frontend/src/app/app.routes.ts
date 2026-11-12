import { Routes } from '@angular/router';
import { Login } from './features/auth/login/login';
import { Register } from './features/auth/register/register';
import { DashboardComponent } from './features/dashboard/dashboard';
import { ProfileComponent } from './features/profile/profile';
import { OnboardingComponent } from './features/onboarding/onboarding';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },
  {
    path: 'login',
    component: Login
  },
  {
    path: 'register',
    component: Register
  },
  {
  path: 'onboarding',
    component: OnboardingComponent
  },
  {
    path: 'dashboard',
    component: DashboardComponent
  },
  {
  path: 'profile',
    component: ProfileComponent
  }
];