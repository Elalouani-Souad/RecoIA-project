import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map  } from 'rxjs';
import { Recommendation, RecommendationBatch, RecommendationFeedback  } from './recommendation.model';

@Injectable({
  providedIn: 'root'
})
export class RecommendationService {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/recommendations';

  // Générer de nouvelles recommandations
  generateRecommendations(): Observable<Recommendation[]> {
    return this.http.post<Recommendation[]>(`${this.apiUrl}/generate`, {});
  }

  // Récupérer les dernières recommandations
  getRecommendations(): Observable<Recommendation[]> {
    return this.http.get<Recommendation[]>(this.apiUrl);
  }

  // Récupérer l'historique des générations
  getRecommendationHistory(): Observable<RecommendationBatch[]> {
    return this.http.get<RecommendationBatch[]>(`${this.apiUrl}/history`);
  }

  // Récupérer les recommandations d'une ancienne génération
  getRecommendationsByBatch(batchId: number): Observable<Recommendation[]> {
    return this.http.get<Recommendation[]>(`${this.apiUrl}/history/${batchId}`);
  }


  // Récupérer les feedbacks de l'étudiant connecté
  getFeedbacks(userId: number): Observable<RecommendationFeedback[]> {
    return this.http.get<RecommendationFeedback[]>(
      `http://localhost:8080/api/activity/feedback/${userId}`
    );
  }

  // Enregistrer ou mettre à jour le feedback
  addFeedback(
    userId: number,
    formationId: number,
    status: 'ACCEPTED' | 'REJECTED'
  ): Observable<RecommendationFeedback> {

    return this.http.post<RecommendationFeedback>(
      `http://localhost:8080/api/activity/feedback/${userId}/${formationId}`,
      null,
      {
        params: { status }
      }
    );
  }

  // Compter le nombre total de recommandations reçues
  getTotalRecommendations(): Observable<number> {

    return this.getRecommendationHistory().pipe(
      map(batches =>
        batches.reduce(
          (total, batch) => total + batch.recommendationCount,
          0
        )
      )
    );
  }

}
