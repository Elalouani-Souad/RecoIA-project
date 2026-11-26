import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Favorite } from './favorite.model';

@Injectable({
  providedIn: 'root'
})
export class FavoriteService {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/activity/favorites';

  // Récupérer les favoris d'un étudiant
  getFavorites(userId: number): Observable<Favorite[]> {
    return this.http.get<Favorite[]>(
      `${this.apiUrl}/${userId}`
    );
  }

  // Ajouter une formation aux favoris
  addFavorite(userId: number, formationId: number): Observable<Favorite> {
    return this.http.post<Favorite>(
      `${this.apiUrl}/${userId}/${formationId}`,
      {}
    );
  }

  // Supprimer une formation des favoris
  removeFavorite(userId: number, formationId: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/${userId}/${formationId}`
    );
  }

}
