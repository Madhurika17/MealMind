import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface UserProfile {
  name: string;
  age: number | null;
  heightCm: number | null;
  weightKg: number | null;
  activityLevel?: string | null;
  dietPreference: string | null;
  dailyCalorieTarget?: number | null;

  // Kept temporarily because the existing Profile page still references it.
  // The current backend does not save gender yet.
  gender?: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class ProfileService {

  private http = inject(HttpClient);

  private readonly apiUrl = `${environment.apiUrl}/profile`;

  getProfile(): Observable<UserProfile> {
    return this.http.get<UserProfile>(this.apiUrl);
  }

  updateProfile(profile: UserProfile): Observable<UserProfile> {
    return this.http.put<UserProfile>(this.apiUrl, profile);
  }
}