import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class HistoryService {

  private apiUrl = 'http://localhost:8080/api/activity/history';

  constructor(private http: HttpClient) {}

  // Enregistrer une consultation
  ajouterConsultation(
    userId: number,
    formationId: number
  ): Observable<any> {

    return this.http.post(
      `${this.apiUrl}/${userId}/${formationId}`,
      {}
    );
  }

  // Récupérer le nombre de formations différentes consultées
  compterFormationsDifferentes(userId: number): Observable<number> {

    return this.http.get<number>(
      `${this.apiUrl}/${userId}/count`
    );
  }

  // Récupérer l'historique des consultations d'un étudiant
  getHistory(userId: number): Observable<any[]> {
    return this.http.get<any[]>(
      `${this.apiUrl}/${userId}`
    );
  }
}