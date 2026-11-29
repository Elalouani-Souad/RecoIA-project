import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map  } from 'rxjs';

import { Formation } from './formation.model';

@Injectable({
  providedIn: 'root'
})
export class FormationService {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/catalog/formations';

  getAllFormations(): Observable<Formation[]> {
    return this.http.get<Formation[]>(this.apiUrl);
  }

  getFormationByIdGraphQL(id: number): Observable<Formation> {
    const query = `
      query {
        formationById(id: ${id}) {
          id
          title
          description
          imageUrl
          level
          durationHours
          categoryId
          categoryName
          createdAt
        }
      }
    `;

    return this.http.post<{ data: { formationById: Formation } }>(
      'http://localhost:8080/graphql',
      { query }
    ).pipe(
      map(response => response.data.formationById)
    );
  }

  searchFormations(
    keyword?: string,
    categoryId?: number,
    level?: string
  ): Observable<Formation[]> {

    let params = new HttpParams();

    if (keyword && keyword.trim()) {
      params = params.set('keyword', keyword.trim());
    }

    if (categoryId !== undefined) {
      params = params.set('categoryId', categoryId);
    }

    if (level) {
      params = params.set('level', level);
    }

    return this.http.get<Formation[]>(
      `${this.apiUrl}/search`,
      { params }
    );
  }
}
