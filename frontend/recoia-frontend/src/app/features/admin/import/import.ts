import {Component, OnInit, inject, ChangeDetectorRef} from '@angular/core';
import { CommonModule } from '@angular/common';
import {ImportService, ImportResponse} from './import.service';

import { AdminNavbar } from '../../../shared/admin-navbar/admin-navbar';

@Component({
  selector: 'app-import',
  imports: [CommonModule, AdminNavbar],
  templateUrl: './import.html',
  styleUrl: './import.scss'
})
export class Import implements OnInit {

  private importService = inject(ImportService);
  private cdr = inject(ChangeDetectorRef);

  // Fichier sélectionné
  selectedFile: File | null = null;

  // Résultat de l'importation
  importResult: ImportResponse | null = null;

  // Historique
  importHistory: ImportResponse[] = [];

  // États de chargement
  isImporting = false;
  isLoadingHistory = true;

  // Messages
  errorMessage = '';
  successMessage = '';

  ngOnInit(): void {
    this.loadImportHistory();
  }

  // Charger l'historique
  loadImportHistory(): void {

    this.isLoadingHistory = true;

    this.importService.getImportHistory().subscribe({
      next: (data) => {
        this.importHistory = data;
        this.isLoadingHistory = false;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors du chargement de l’historique :', error);
        this.isLoadingHistory = false;
        this.cdr.detectChanges();
      }
    });
  }

  // Sélectionner un fichier CSV
  onFileSelected(event: Event): void {

    const input = event.target as HTMLInputElement;

    if (!input.files || input.files.length === 0) {
      return;
    }

    const file = input.files[0];

    this.errorMessage = '';
    this.successMessage = '';
    this.importResult = null;

    if (!file.name.toLowerCase().endsWith('.csv')) {
      this.errorMessage = 'Veuillez sélectionner un fichier CSV.';
      input.value = '';
      this.selectedFile = null;
      return;
    }

    if (file.size === 0) {
      this.errorMessage = 'Le fichier sélectionné est vide.';
      input.value = '';
      this.selectedFile = null;
      return;
    }

    this.selectedFile = file;
  }

  // Lancer l'importation
  importFile(): void {

    if (!this.selectedFile || this.isImporting) {
      return;
    }

    this.isImporting = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.importService.importCsv(this.selectedFile).subscribe({

      next: (response) => {

        this.importResult = response;

        this.successMessage = 'Importation terminée avec succès.';

        this.isImporting = false;
        this.selectedFile = null;

        this.loadImportHistory();

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Erreur lors de l’importation :', error);

        this.errorMessage =
          error.error?.message ??
          'Une erreur est survenue lors de l’importation du fichier.';

        this.isImporting = false;

        this.cdr.detectChanges();
      }
    });
  }

  // Formater la taille du fichier
  formatFileSize(size: number): string {

    if (size < 1024) {
      return size + ' octets';
    }

    if (size < 1024 * 1024) {
      return (size / 1024).toFixed(2) + ' Ko';
    }

    return (size / (1024 * 1024)).toFixed(2) + ' Mo';
  }
}
