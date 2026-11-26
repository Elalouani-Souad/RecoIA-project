
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  StudentProfile,
  ProfileRequest,
  Interest,
  InterestRequest
} from './profile.model';

@Injectable({
  providedIn: 'root'
})
export class ProfileService {

  private http = inject(HttpClient);

  private profileUrl = 'http://localhost:8080/api/users/profile';
  private interestUrl = 'http://localhost:8080/api/users/interests';

  // Récupérer le profil académique
  getProfile(userId: number): Observable<StudentProfile> {
    return this.http.get<StudentProfile>(
      `${this.profileUrl}/${userId}`
    );
  }

  // Modifier le profil académique
  updateProfile(
    userId: number,
    profile: ProfileRequest
  ): Observable<StudentProfile> {
    return this.http.put<StudentProfile>(
      `${this.profileUrl}/${userId}`,
      profile
    );
  }

  // Récupérer les centres d'intérêt
  getInterests(userId: number): Observable<Interest[]> {
    return this.http.get<Interest[]>(
      `${this.interestUrl}/${userId}`
    );
  }

  // Modifier les centres d'intérêt
  updateInterests(
    userId: number,
    interests: InterestRequest
  ): Observable<Interest[]> {
    return this.http.put<Interest[]>(
      `${this.interestUrl}/${userId}`,
      interests
    );
  }

  updateUser(username: string, email: string): Observable<any> {
    return this.http.put<any>(
      'http://localhost:8080/api/users/me/profile',
      {
        username: username,
        email: email
      }
    );
  }

  changePassword(
    currentPassword: string,
    newPassword: string,
    confirmNewPassword: string
  ): Observable<any> {

    return this.http.put(
      'http://localhost:8080/api/users/me/password',
      {
        currentPassword: currentPassword,
        newPassword: newPassword,
        confirmNewPassword: confirmNewPassword
      }
    );
  }
}
