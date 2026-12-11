import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { authGuard, guestGuard } from './auth.guard';

describe('auth guards', () => {
  let authenticated: boolean;
  let loggedOut: boolean;

  beforeEach(() => {
    loggedOut = false;
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: { isAuthenticated: () => authenticated, logout: () => (loggedOut = true) }
        }
      ]
    });
  });

  const run = (guard: typeof authGuard, url = '/dashboard') =>
    TestBed.runInInjectionContext(() =>
      guard({} as ActivatedRouteSnapshot, { url } as RouterStateSnapshot));

  it('authGuard lets signed-in users through', () => {
    authenticated = true;
    expect(run(authGuard)).toBe(true);
  });

  it('authGuard sends signed-out users to login with a return URL', () => {
    authenticated = false;
    const result = run(authGuard, '/meal-history') as UrlTree;

    expect(TestBed.inject(Router).serializeUrl(result)).toBe('/login?returnUrl=%2Fmeal-history');
    expect(loggedOut).toBe(true);
  });

  it('guestGuard redirects signed-in users to the dashboard', () => {
    authenticated = true;
    expect(TestBed.inject(Router).serializeUrl(run(guestGuard) as UrlTree)).toBe('/dashboard');
  });

  it('guestGuard lets signed-out users see login', () => {
    authenticated = false;
    expect(run(guestGuard)).toBe(true);
  });
});
