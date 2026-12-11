import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, convertToParamMap, provideRouter } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Observable, of, throwError } from 'rxjs';

import { Login } from './login';
import { AuthService } from '../../../core/services/auth.service';

describe('Login', () => {
  let fixture: ComponentFixture<Login>;
  let component: Login;
  let loginResult: Observable<unknown>;
  let navigatedTo: string | null;

  async function setup(queryParams: Record<string, string> = {}): Promise<void> {
    navigatedTo = null;
    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { login: () => loginResult } },
        { provide: ActivatedRoute, useValue: { snapshot: { queryParamMap: convertToParamMap(queryParams) } } }
      ]
    }).compileComponents();

    const router = TestBed.inject(Router);
    router.navigateByUrl = ((url: string) => {
      navigatedTo = url;
      return Promise.resolve(true);
    }) as Router['navigateByUrl'];

    fixture = TestBed.createComponent(Login);
    component = fixture.componentInstance;
    await fixture.whenStable();
  }

  function submit(): void {
    component.loginForm.setValue({ username: 'asha@example.com', password: 'secret123' });
    component.onSubmit();
  }

  it('shows the backend message when credentials are wrong', async () => {
    await setup();
    loginResult = throwError(() => new HttpErrorResponse({
      status: 401, error: { message: 'Invalid username or password' }
    }));

    submit();

    expect(component.errorMessage).toBe('Invalid username or password');
    expect(component.isLoading).toBe(false);
    expect(navigatedTo).toBeNull();
  });

  it('explains when the server cannot be reached', async () => {
    await setup();
    loginResult = throwError(() => new HttpErrorResponse({ status: 0 }));

    submit();

    expect(component.errorMessage).toContain('Cannot reach the server');
  });

  it('returns to the requested in-app page after login', async () => {
    await setup({ returnUrl: '/meal-history' });
    loginResult = of({ accessToken: 'token' });

    submit();

    expect(navigatedTo).toBe('/meal-history');
  });

  it('ignores external return URLs', async () => {
    await setup({ returnUrl: '//evil.example.com' });
    loginResult = of({ accessToken: 'token' });

    submit();

    expect(navigatedTo).toBe('/dashboard');
  });

  it('shows the session-expired notice', async () => {
    await setup({ sessionExpired: 'true' });
    expect(component.sessionExpired).toBe(true);
  });
});
