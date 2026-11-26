import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { LoginRequest, RegisterRequest, AuthResponse } from './auth.model';

@Injectable({
  providedIn: 'root'
})
export class Auth {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/users/auth';

  // Connexion d'un utilisateur
  login(credentials: LoginRequest): Observable<AuthResponse> {

    return this.http.post<AuthResponse>( //Cette instruction envoie une requête POST vers url
      `${this.apiUrl}/login`,
      credentials
    );

  }

  // Inscription d'un nouvel utilisateur
  register(userData: RegisterRequest): Observable<AuthResponse> {

    return this.http.post<AuthResponse>(
      `${this.apiUrl}/register`,
      userData
    );

  }

}
