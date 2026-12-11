import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from './auth.service';

/** Builds an unsigned JWT-shaped string with the given exp (seconds since epoch). */
function tokenWithExp(exp: number): string {
  const encode = (value: object) => btoa(JSON.stringify(value)).replace(/=+$/, '');
  return `${encode({ alg: 'HS256' })}.${encode({ sub: '1', exp })}.signature`;
}

/** In-memory Storage so tests don't depend on the test environment's localStorage. */
function memoryStorage(): Storage {
  const data = new Map<string, string>();
  return {
    get length() { return data.size; },
    clear: () => data.clear(),
    getItem: (key: string) => data.get(key) ?? null,
    key: (index: number) => [...data.keys()][index] ?? null,
    removeItem: (key: string) => { data.delete(key); },
    setItem: (key: string, value: string) => { data.set(key, String(value)); }
  };
}

describe('AuthService', () => {
  let service: AuthService;
  const originalStorage = Object.getOwnPropertyDescriptor(globalThis, 'localStorage');

  beforeEach(() => {
    Object.defineProperty(globalThis, 'localStorage', { value: memoryStorage(), configurable: true });
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(AuthService);
  });

  afterEach(() => {
    if (originalStorage) {
      Object.defineProperty(globalThis, 'localStorage', originalStorage);
    }
  });

  it('is not authenticated without a token', () => {
    expect(service.isAuthenticated()).toBe(false);
  });

  it('is authenticated with an unexpired token', () => {
    localStorage.setItem('mealmind_access_token', tokenWithExp(Date.now() / 1000 + 3600));
    expect(service.isAuthenticated()).toBe(true);
  });

  it('treats expired or malformed tokens as signed out', () => {
    localStorage.setItem('mealmind_access_token', tokenWithExp(Date.now() / 1000 - 60));
    expect(service.isAuthenticated()).toBe(false);

    localStorage.setItem('mealmind_access_token', 'not-a-jwt');
    expect(service.isAuthenticated()).toBe(false);
  });

  it('logout removes the token', () => {
    localStorage.setItem('mealmind_access_token', tokenWithExp(Date.now() / 1000 + 3600));
    service.logout();
    expect(service.getToken()).toBeNull();
  });
});
