
import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

// Structure d'une formation

export interface Formation {
  id: number;
  title: string;
  description: string;
  imageUrl: string;
  level: string;
  durationHours: number;
  categoryId: number;
  categoryName: string;
  createdAt: string;
}


// Données envoyées au backend
export interface FormationRequest {
  title: string;
  description: string;
  imageUrl: string;
  level: string;
  durationHours: number;
  categoryId: number;
}

// Structure d'une catégorie
export interface Category {
  id: number;
  name: string;
}

export interface ImageUploadResponse {
  imageUrl: string;
}


export interface CategoryRequest {
  name: string;
  description: string;
}

@Injectable({
  providedIn: 'root'
})
export class CatalogService {

  private http = inject(HttpClient);

  private formationUrl = 'http://localhost:8080/api/catalog/formations';
  private categoryUrl = 'http://localhost:8080/api/catalog/categories';

  // Récupérer toutes les formations
  getAllFormations(): Observable<Formation[]> {
    return this.http.get<Formation[]>(this.formationUrl);
  }

  // Récupérer toutes les catégories
  getAllCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(this.categoryUrl);
  }


  // Ajouter une catégorie
  createCategory(data: CategoryRequest): Observable<Category> {
    return this.http.post<Category>(this.categoryUrl, data);
  }

  // Ajouter une formation
  createFormation(data: FormationRequest): Observable<Formation> {
    return this.http.post<Formation>(this.formationUrl, data);
  }

  // Modifier une formation
  updateFormation(id: number, data: FormationRequest): Observable<Formation> {
    return this.http.put<Formation>(`${this.formationUrl}/${id}`, data);
  }

  // Supprimer une formation
  deleteFormation(id: number): Observable<void> {
    return this.http.delete<void>(`${this.formationUrl}/${id}`);
  }

  uploadImage(file: File): Observable<ImageUploadResponse> {
    const formData = new FormData();
    formData.append('file', file);

    return this.http.post<ImageUploadResponse>(
      'http://localhost:8080/api/catalog/images',
      formData
    );
  }
}
