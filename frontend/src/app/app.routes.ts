import { Routes } from '@angular/router';
import { Login } from './features/auth/login/login';
import { Register } from './features/auth/register/register';
import { DashboardComponent } from './features/dashboard/dashboard';
import { ProfileComponent } from './features/profile/profile';
import { OnboardingComponent } from './features/onboarding/onboarding';
import { MealLogComponent } from './features/meals/meal-log/meal-log';
import { MealHistory } from './features/meals/meal-history/meal-history';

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
  },
  {
  path: 'meal-log',
    component: MealLogComponent
  },
  {
  path: 'meal-history',
    component: MealHistory
  },
  {
  path: '**',
    redirectTo: 'dashboard'
  }
];