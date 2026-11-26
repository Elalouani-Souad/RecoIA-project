import { Component, inject, OnInit, ChangeDetectorRef   } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Sidebar } from '../../../shared/components/sidebar/sidebar';
import { HistoryService } from '../formations/history/history.service';
import { RecommendationService } from '../recommendations/recommendation.service';
import { FavoriteService } from '../favorites/favorite.service';
import { FormationService } from '../formations/formation.service';
import { Formation } from '../formations/formation.model';
import { CommonModule } from '@angular/common';
import { ProfileService } from '../profile/profile.service';
import { CategoryService } from '../formations/categories/category.service';

import {
  ProfileRequest,
  Interest,
  InterestRequest
} from '../profile/profile.model';

import { Category } from '../formations/categories/category.model';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, Sidebar, CommonModule, FormsModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard implements OnInit {

  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);
  private historyService = inject(HistoryService);
  private recommendationService = inject(RecommendationService);
  private favoriteService = inject(FavoriteService);
  private formationService = inject(FormationService);
  private profileService = inject(ProfileService);
  private categoryService = inject(CategoryService);

  // Informations de l'étudiant
  username = sessionStorage.getItem('username') || 'Étudiant';

  // Nombre de formations différentes consultées
  nombreFormationsConsultees: number = 0;

  // Nombre total de recommandations reçues
  nombreRecommandations: number = 0;
  nombreFavoris: number = 0;
  // Les trois dernières formations différentes consultées
  formationsRecentes: Formation[] = [];

  // Formulaire obligatoire de complétion du profil
  afficherFormulaireProfil = false;

  userId = Number(sessionStorage.getItem('userId'));

  // Informations académiques
  profile: ProfileRequest = {
    educationLevel: '',
    fieldOfStudy: ''
  };

  // Centres d'intérêt
  categories: Category[] = [];
  selectedCategoryIds: number[] = [];

  // État du formulaire
  isLoadingProfile = false;
  successProfileMessage = '';
  errorProfileMessage = '';

  ngOnInit(): void {
    this.chargerNombreFormationsConsultees();
    this.chargerNombreRecommandations();
    this.chargerNombreFavoris();
    this.chargerFormationsRecentes();
    this.verifierCompletionProfil();
  }

  // Charger le nombre de formations différentes consultées
  chargerNombreFormationsConsultees(): void {

    const userId = Number(sessionStorage.getItem('userId'));

    if (userId) {
      this.historyService.compterFormationsDifferentes(userId)
        .subscribe({
          next: (nombre) => {
            this.nombreFormationsConsultees = nombre;
          },
          error: (error) => {
            console.error(
              'Erreur lors du chargement du nombre de formations consultées :',
              error
            );
          }
        });
    }
  }

  // Charger le nombre total de recommandations reçues
  chargerNombreRecommandations(): void {

    this.recommendationService.getTotalRecommendations().subscribe({
      next: (nombre) => {
        this.nombreRecommandations = nombre;
      },
      error: (error) => {
        console.error(
          'Erreur lors du chargement des recommandations :',
          error
        );
      }
    });
  }

  // Récupérer le nombre de formations favorites
  chargerNombreFavoris(): void {

    const userId = Number(sessionStorage.getItem('userId'));

    if (userId) {
      this.favoriteService.getFavorites(userId).subscribe({

        next: (data) => {
          this.nombreFavoris = data.length;
        },

        error: (error) => {
          console.error('Erreur lors du chargement des favoris :', error);
        }

      });
    }
  }

  // Charger les trois dernières formations différentes consultées
  chargerFormationsRecentes(): void {

    const userId = Number(sessionStorage.getItem('userId'));

    if (userId) {

      // 1. Récupérer l'historique des consultations
      this.historyService.getHistory(userId).subscribe({

        next: (historique) => {
          console.log('Historique récupéré :', historique);
          // 2. Éliminer les doublons en conservant l'ordre
          const idsFormations = [...new Set(
            historique.map(consultation => consultation.formationId)
          )];
          console.log('IDs des formations :', idsFormations);

          // 3. Garder uniquement les trois dernières formations différentes
          const troisDerniersIds = idsFormations.slice(0, 3);

          // 4. Récupérer les informations des formations
          this.formationService.getAllFormations().subscribe({

            next: (formations) => {
              console.log('Formations du catalogue :', formations);
              console.log(
                'IDs du catalogue :',
                formations.map(f => f.id)
              );
              // 5. Associer les identifiants aux formations
              this.formationsRecentes = troisDerniersIds
                .map(id => formations.find(f => f.id === id))
                .filter((formation): formation is Formation => formation !== undefined);
              
              console.log('Formations récentes finales :', this.formationsRecentes);
              // Déclencher la détection des changements
              this.cdr.detectChanges();
            },

            error: (error) => {
              console.error(
                'Erreur lors du chargement des formations :',
                error
              );
            }

          });

        },

        error: (error) => {
          console.error(
            'Erreur lors du chargement de l’historique :',
            error
          );
        }

      });

    }
  }

  verifierCompletionProfil(): void {
    if (!this.userId) {
      return;
    }

    // Récupérer les informations académiques
    this.profileService.getProfile(this.userId).subscribe({

      next: (profil) => {

        // Récupérer les centres d'intérêt
        this.profileService.getInterests(this.userId).subscribe({

          next: (interets) => {

            // Préremplir les informations existantes
            this.profile = {
              educationLevel: profil.educationLevel || '',
              fieldOfStudy: profil.fieldOfStudy || ''
            };

            this.selectedCategoryIds = interets.map(
              interest => interest.categoryId
            );

            // Vérifier si toutes les informations sont renseignées
            const profilComplet =
              this.profile.educationLevel.trim() !== '' &&
              this.profile.fieldOfStudy.trim() !== '' &&
              this.selectedCategoryIds.length > 0;

            // Afficher le formulaire uniquement si le profil est incomplet
            if (!profilComplet) {
              this.afficherFormulaireProfil = true;
              this.chargerCategories();
            }

            this.cdr.detectChanges();
          },

          error: (error) => {
            console.error('Erreur lors du chargement des centres d’intérêt :', error);
          }

        });

      },

      error: (error) => {
        console.error('Erreur lors du chargement du profil :', error);

        // Si le profil n'existe pas encore
        if (
          error.status === 400 &&
          error.error?.message === 'Profil introuvable.'
        ) {

          // Préparer un formulaire vide
          this.profile = {
            educationLevel: '',
            fieldOfStudy: ''
          };

          this.selectedCategoryIds = [];

          // Afficher la fenêtre obligatoire
          this.afficherFormulaireProfil = true;

          // Charger les catégories disponibles
          this.chargerCategories();

          this.cdr.detectChanges();
        }

      }

    });
  }

  chargerCategories(): void {
    this.categoryService.getAllCategories().subscribe({

      next: (categories) => {
        this.categories = categories;
        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Erreur lors du chargement des catégories :', error);
      }

    });

  }

  // Gérer la sélection des centres d'intérêt
  toggleInterest(categoryId: number): void {
    if (this.selectedCategoryIds.includes(categoryId)) {

      this.selectedCategoryIds = this.selectedCategoryIds.filter(
        id => id !== categoryId
      );

    } else {

      this.selectedCategoryIds.push(categoryId);

    }

  }

  //Enregistrer le profil obligatoire
  enregistrerProfilInitial(): void {
    this.errorProfileMessage = '';
    this.successProfileMessage = '';

    // Vérifier le niveau d'études
    if (!this.profile.educationLevel) {
      this.errorProfileMessage = 'Veuillez sélectionner votre niveau d’études.';
      return;
    }

    // Vérifier la filière
    if (!this.profile.fieldOfStudy.trim()) {
      this.errorProfileMessage = 'Veuillez renseigner votre filière d’études.';
      return;
    }

    // Vérifier les centres d'intérêt
    if (this.selectedCategoryIds.length === 0) {
      this.errorProfileMessage = 'Veuillez sélectionner au moins un centre d’intérêt.';
      return;
    }

    this.isLoadingProfile = true;
    this.cdr.detectChanges();

    // Enregistrer les informations académiques
    this.profileService.updateProfile(this.userId, this.profile).subscribe({

      next: () => {

        const request: InterestRequest = {
          categoryIds: this.selectedCategoryIds
        };

        // Enregistrer les centres d'intérêt
        this.profileService.updateInterests(this.userId, request).subscribe({
          next: () => {
            this.successProfileMessage = 'Votre profil a été complété avec succès !';

            // Réactiver le bouton
            this.isLoadingProfile = false;

            // Fermer la fenêtre
            this.afficherFormulaireProfil = false;

            // Actualiser l'affichage
            this.cdr.detectChanges();
          },
          error: (error) => {
            console.error('Erreur lors de l’enregistrement des centres d’intérêt :', error);

            this.errorProfileMessage =
              error.error?.message || 'Erreur lors de l’enregistrement des centres d’intérêt.';

            this.isLoadingProfile = false;
            this.cdr.detectChanges();
          }

        });

      },

      error: (error) => {
        console.error('Erreur lors de l’enregistrement du profil académique :', error);

        this.errorProfileMessage =
          error.error?.message || 'Erreur lors de l’enregistrement du profil académique.';

        this.isLoadingProfile = false;
        this.cdr.detectChanges();
      }

    });

  }
}