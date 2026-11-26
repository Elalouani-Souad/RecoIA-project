
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Rating } from './rating.model';

@Injectable({
  providedIn: 'root'
})
export class RatingService {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/activity/ratings';

  // Récupérer les évaluations d'un étudiant
  getRatingsByUser(userId: number): Observable<Rating[]> {
    return this.http.get<Rating[]>(
      `${this.apiUrl}/user/${userId}`
    );
  }

  // Ajouter ou modifier la note d'une formation
  addOrUpdateRating(
    userId: number,
    formationId: number,
    score: number
  ): Observable<Rating> {

    return this.http.post<Rating>(
      `${this.apiUrl}/${userId}/${formationId}`,
      { score }
    );
  }
}
