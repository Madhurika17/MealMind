import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

import { Register } from './register';

describe('Register', () => {
  let component: Register;
  let fixture: ComponentFixture<Register>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Register],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()]
    }).compileComponents();

    fixture = TestBed.createComponent(Register);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should reject mismatched passwords without calling the API', () => {
    component.registerForm.setValue({
      name: 'Asha',
      username: 'asha@example.com',
      password: 'password123',
      confirmPassword: 'different123'
    });

    component.onSubmit();

    expect(component.errorMessage).toBe('Passwords do not match.');
    expect(component.loading).toBe(false);
  });
});
