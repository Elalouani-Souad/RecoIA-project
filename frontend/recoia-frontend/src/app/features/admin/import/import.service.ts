
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// Résultat retourné après une importation
export interface ImportResponse {
  id: number;
  fileName: string;
  importedAt: string;
  importedCount: number;
  rejectedCount: number;
}

@Injectable({
  providedIn: 'root'
})
export class ImportService {

  private http = inject(HttpClient);

  private importUrl = 'http://localhost:8080/api/catalog/import';

  // Importer un fichier CSV
  importCsv(file: File): Observable<ImportResponse> {

    const formData = new FormData();
    formData.append('file', file);

    return this.http.post<ImportResponse>(
      this.importUrl,
      formData
    );
  }

  // Récupérer l'historique des importations
  getImportHistory(): Observable<ImportResponse[]> {

    return this.http.get<ImportResponse[]>(
      `${this.importUrl}/history`
    );
  }
}
