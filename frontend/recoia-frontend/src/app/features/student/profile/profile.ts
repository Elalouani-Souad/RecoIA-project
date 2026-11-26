import { Component, inject, OnInit, ChangeDetectorRef  } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Sidebar } from '../../../shared/components/sidebar/sidebar';

import { ProfileService } from './profile.service';
import { CategoryService } from '../formations/categories/category.service';

import {
  StudentProfile,
  ProfileRequest,
  Interest,
  InterestRequest
} from './profile.model';

import { Category } from '../formations/categories/category.model';

@Component({
  selector: 'app-profile',
  imports: [
    CommonModule,
    FormsModule,
    Sidebar
  ],
  templateUrl: './profile.html',
  styleUrl: './profile.scss',
})
export class Profile implements OnInit {

  private cdr = inject(ChangeDetectorRef);
  private profileService = inject(ProfileService);
  private categoryService = inject(CategoryService);

  userId = Number(sessionStorage.getItem('userId'));

  // Informations personnelles
  username = sessionStorage.getItem('username') || '';
  email = sessionStorage.getItem('email') || '';

  // Informations académiques
  profile: ProfileRequest = {
    educationLevel: '',
    fieldOfStudy: ''
  };

  // Catégories disponibles
  categories: Category[] = [];

  // Identifiants des catégories sélectionnées
  selectedCategoryIds: number[] = [];

  // États de chargement et messages
  isLoading = false;
  successMessage = '';
  errorMessage = '';

  // Champs de modification du mot de passe
  currentPassword = '';
  newPassword = '';
  confirmNewPassword = '';

  private messageTimeout?: ReturnType<typeof setTimeout>;

  ngOnInit(): void {
    this.chargerProfil();
    this.chargerCategories();
    this.chargerInterets();
  }

  // Récupérer le profil académique
  chargerProfil(): void {
    if (!this.userId) return;

    this.profileService.getProfile(this.userId).subscribe({
      next: (response) => {
        this.profile = {
          educationLevel: response.educationLevel || '',
          fieldOfStudy: response.fieldOfStudy || ''
        };
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors du chargement du profil :', error);
      }
    });
  }

  // Récupérer toutes les catégories
  chargerCategories(): void {
    this.categoryService.getAllCategories().subscribe({
      next: (response) => {
        this.categories = response;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors du chargement des catégories :', error);
      }
    });
  }

  // Récupérer les centres d'intérêt de l'étudiant
  chargerInterets(): void {
    if (!this.userId) return;

    this.profileService.getInterests(this.userId).subscribe({
      next: (response) => {
        this.selectedCategoryIds = response.map(
          (interest: Interest) => interest.categoryId
        );
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors du chargement des intérêts :', error);
      }
    });
  }

  // Sélectionner ou désélectionner une catégorie
  toggleInterest(categoryId: number): void {
    if (this.selectedCategoryIds.includes(categoryId)) {
      this.selectedCategoryIds = this.selectedCategoryIds.filter(
        id => id !== categoryId
      );
    } else {
      this.selectedCategoryIds.push(categoryId);
    }
  }

  // Enregistrer les modifications  
  enregistrerProfil(): void {

    this.successMessage = '';
    this.errorMessage = '';

    if (!this.userId) {
      this.errorMessage = 'Utilisateur non identifié.';
      return;
    }

    if (!this.profile.educationLevel || !this.profile.fieldOfStudy.trim()) {
      this.errorMessage = 'Veuillez remplir tous les champs du profil académique.';
      return;
    }

    this.isLoading = true;
    this.cdr.detectChanges();

    this.profileService.updateProfile(this.userId, this.profile).subscribe({

      next: (response) => {

        this.profile = {
          educationLevel: response.educationLevel || '',
          fieldOfStudy: response.fieldOfStudy || ''
        };

        this.successMessage = 'Votre profil académique a été mis à jour avec succès.';
        this.isLoading = false;

        this.cdr.detectChanges();
        this.afficherMessage();
      },

      error: (error) => {

        console.error('Erreur lors de la modification du profil :', error);

        this.errorMessage = 'Une erreur est survenue lors de la mise à jour du profil.';
        this.isLoading = false;

        this.cdr.detectChanges();
        this.afficherMessage();
      }

    });
  }

  // 
  enregistrerInterets(): void {

    this.successMessage = '';
    this.errorMessage = '';

    if (!this.userId) {
      this.errorMessage = 'Utilisateur non identifié.';
      return;
    }

    if (this.selectedCategoryIds.length === 0) {
      this.errorMessage = 'Veuillez sélectionner au moins un centre d’intérêt.';
      return;
    }

    this.isLoading = true;
    this.cdr.detectChanges();

    const request: InterestRequest = {
      categoryIds: this.selectedCategoryIds
    };

    this.profileService.updateInterests(this.userId, request).subscribe({

      next: (response) => {

        this.selectedCategoryIds = response.map(
          interest => interest.categoryId
        );

        this.successMessage = 'Vos centres d’intérêt ont été mis à jour avec succès.';
        this.isLoading = false;

        this.cdr.detectChanges();
        this.afficherMessage();
      },

      error: (error) => {

        console.error('Erreur lors de la modification des intérêts :', error);

        this.errorMessage = 'Une erreur est survenue lors de la mise à jour de vos centres d’intérêt.';
        this.isLoading = false;

        this.cdr.detectChanges();
        this.afficherMessage();
      }

    });
  }

  enregistrerInformationsPersonnelles(): void {

    this.successMessage = '';
    this.errorMessage = '';

    // Vérifier les champs obligatoires
    if (!this.username.trim() || !this.email.trim()) {
      this.errorMessage = 'Tous les champs sont obligatoires.';
      return;
    }

    this.isLoading = true;
    this.cdr.detectChanges();

    this.profileService.updateUser(
      this.username.trim(),
      this.email.trim()
    ).subscribe({

      next: (response) => {

        // Mettre à jour les informations locales
        this.username = response.username;
        this.email = response.email;

        // Mettre à jour les informations dans sessionStorage
        sessionStorage.setItem('username', response.username);
        sessionStorage.setItem('email', response.email);
        // Enregistrer le nouveau JWT
        sessionStorage.setItem('token', response.token);

        this.successMessage = response.message;

        this.isLoading = false;
        this.cdr.detectChanges();
        this.afficherMessage();
      },

      error: (error) => {

        console.error('Erreur lors de la modification :', error);

        this.errorMessage =
          error.error?.message ||
          `Erreur lors de la modification (HTTP ${error.status}).`;

        this.isLoading = false;
        this.cdr.detectChanges();
        this.afficherMessage();
      }
    });
  }

  enregistrerMotDePasse(): void {
    this.successMessage = '';
    this.errorMessage = '';

    // Vérifier les champs obligatoires
    if (
      !this.currentPassword.trim() ||
      !this.newPassword.trim() ||
      !this.confirmNewPassword.trim()
    ) {
      this.errorMessage = 'Tous les champs sont obligatoires.';
      return;
    }

    // Vérifier la longueur minimale
    if (this.newPassword.length < 8) {
      this.errorMessage =
        'Le nouveau mot de passe doit contenir au moins 8 caractères.';
      return;
    }

    // Vérifier la confirmation
    if (this.newPassword !== this.confirmNewPassword) {
      this.errorMessage =
        'Les nouveaux mots de passe ne correspondent pas.';
      return;
    }

    this.isLoading = true;
    this.cdr.detectChanges();

    this.profileService.changePassword(
      this.currentPassword,
      this.newPassword,
      this.confirmNewPassword
    ).subscribe({

      next: (response) => {

        // Vider les champs après la modification
        this.currentPassword = '';
        this.newPassword = '';
        this.confirmNewPassword = '';

        this.successMessage = response.message;

        this.isLoading = false;
        this.cdr.detectChanges();
        this.afficherMessage();
      },

      error: (error) => {

        console.error(
          'Erreur lors de la modification du mot de passe :',
          error
        );

        this.errorMessage =
          error.error?.message ||
          `Erreur lors de la modification (HTTP ${error.status}).`;

        this.isLoading = false;
        this.cdr.detectChanges();
        this.afficherMessage();
      }
    });
  }

  afficherMessage(): void {
    window.scrollTo({
      top: 0,
      behavior: 'smooth'
    });

    if (this.messageTimeout) {
      clearTimeout(this.messageTimeout);
    }

    this.messageTimeout = setTimeout(() => {
      this.successMessage = '';
      this.errorMessage = '';

      this.cdr.detectChanges();
    }, 3000);
  }

}
