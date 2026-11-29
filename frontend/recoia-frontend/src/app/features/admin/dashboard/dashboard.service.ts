import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

// Structure d'une formation du Top 5 des plus recommandées
export interface MostRecommendedFormation {
  formationId: number;
  formationTitle: string;
  totalRecommendations: number;
}
export interface MostConsultedFormation {
  formationId: number;
  formationTitle: string;
  totalConsultations: number;
}

@Injectable({
  providedIn: 'root'
})
export class AdminDashboardService {

  private http = inject(HttpClient);

  private userUrl = 'http://localhost:8080/api/users/me';
  private activityUrl = 'http://localhost:8080/api/activity';
  private recommendationUrl = 'http://localhost:8080/api/recommendations';

  // Nombre total d'utilisateurs
  getTotalUsers(): Observable<number> {
    return this.http.get<number>(
      `${this.userUrl}/admin/count`
    );
  }

  // Nombre total de consultations
  getTotalConsultations(): Observable<number> {
    return this.http.get<number>(
      `${this.activityUrl}/history/admin/consultations/count`
    );
  }

  // Nombre de recommandations acceptées
  getAcceptedRecommendations(): Observable<number> {
    return this.http.get<number>(
      `${this.activityUrl}/feedback/admin/accepted/count`
    );
  }

  // Nombre de recommandations refusées
  getRejectedRecommendations(): Observable<number> {
    return this.http.get<number>(
      `${this.activityUrl}/feedback/admin/rejected/count`
    );
  }

  // Top 5 des formations les plus recommandées
  getMostRecommendedFormations(): Observable<MostRecommendedFormation[]> {
    return this.http.get<MostRecommendedFormation[]>(
      `${this.recommendationUrl}/admin/most-recommended`
    );
  }

  // Top 5 des formations les plus consultées
  getMostConsultedFormations(): Observable<number[][]> {
    return this.http.get<number[][]>(
      `${this.activityUrl}/history/admin/most-consulted`
    );
  }
}
