import { Component, inject, OnInit, AfterViewInit, ChangeDetectorRef   } from '@angular/core';
import { FormationService } from './formation.service';
import { Formation } from './formation.model';
import { Router, RouterLink, ActivatedRoute  } from '@angular/router';
import { Sidebar } from '../../../shared/components/sidebar/sidebar';
import { CommonModule } from '@angular/common';
import { FavoriteService } from '../favorites/favorite.service';
import { Favorite } from '../favorites/favorite.model';
import { FormsModule } from '@angular/forms';
import { CategoryService } from './categories/category.service';
import { Category } from './categories/category.model';
import { RatingService } from './ratings/rating.service';
import { Rating } from './ratings/rating.model';
import { HistoryService } from './history/history.service';

@Component({
  selector: 'app-formations',
  imports: [ Sidebar, CommonModule, FormsModule],
  templateUrl: './formations.html',
  styleUrl: './formations.scss',
})
export class Formations implements OnInit, AfterViewInit  {

  private formationService = inject(FormationService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);
  private route = inject(ActivatedRoute);
  private categoryService = inject(CategoryService);
  private ratingService = inject(RatingService);
  private historyService = inject(HistoryService);

  motRecherche: string = '';
  categorieSelectionnee: number | null = null;
  niveauSelectionne: string = '';

  formations: Formation[] = [];
  formationSelectionnee: Formation | null = null;

  private favoriteService = inject(FavoriteService);
  favorites: Favorite[] = [];
  categories: Category[] = [];

  ratings: Rating[] = [];
  noteSelectionnee: number = 0;
  maNote: number = 0;
  

  ngOnInit(): void {
    this.chargerFavoris();
    console.log('Chargement des formations...');
    this.chargerCategories();
    console.log('Chargement des categories...');

    this.formationService.getAllFormations().subscribe({
      next: (data) => {
        this.formations = data;

        const formationId = Number(this.route.snapshot.queryParamMap.get('id'));

        if (formationId) {
          const formation = this.formations.find(
            f => f.id === formationId
          );

          if (formation) {
            this.consulterFormation(formation);
          }
        }

        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur HTTP :', error);
      }
    });
  }

  ngAfterViewInit(): void {
    console.log('Vue Formations initialisée');
  }

  // lorsqu'on clique sur le bouton en enregistre les infos de cette  formation dans notre variable.
  consulterFormation(formation: Formation): void {
        // Récupérer les détails de la formation via GraphQL
    this.formationService.getFormationByIdGraphQL(formation.id).subscribe({
      next: (formationGraphQL) => {
        this.formationSelectionnee = formationGraphQL;
        this.cdr.detectChanges();

        console.log('Formation récupérée via GraphQL :', formationGraphQL);
      },
      error: (error) => {
        console.error('Erreur GraphQL :', error);

        // En cas d'erreur, conserver les données déjà récupérées via REST
        this.formationSelectionnee = formation;
        this.cdr.detectChanges();
      }
    });

    // Réinitialiser les notes avant de charger la nouvelle formation
    this.maNote = 0;
    this.noteSelectionnee = 0;

    // Charger la note personnelle de l'étudiant
    this.chargerMaNote(formation.id);

    // Enregistrer la consultation
    const userId = Number(sessionStorage.getItem('userId'));

    if (userId) {
      this.historyService.ajouterConsultation(userId, formation.id)
        .subscribe({
          next: () => {
            console.log('Consultation enregistrée avec succès.');
          },
          error: (err) => {
            console.error('Erreur lors de l’enregistrement de la consultation :', err);
          }
        });
    }
  }
  // Lorsque l'étudiant clique sur « Retour aux formations », cette méthode remet formationSelectionnee à null.
  retourFormations(): void {
    this.formationSelectionnee = null;
  }

  //méthode pour ajouter une formation aux favoris si la formation n'est pas auncours dans le favorite, sinon si exist dans favorit on la supprime de liste favorit
  ajouterAuxFavoris(): void {
    const userId = sessionStorage.getItem('userId');

    if (!userId || !this.formationSelectionnee) {
      return;
    }

    const formationId = this.formationSelectionnee.id;

    // Vérifier si la formation est déjà dans les favoris
    if (this.estFavorite(formationId)) {

      // Supprimer des favoris
      this.favoriteService.removeFavorite(
        Number(userId),
        formationId
      ).subscribe({
        next: () => {
          this.favorites = this.favorites.filter(
            favorite => favorite.formationId !== formationId
          );
          this.cdr.detectChanges();

          console.log('Formation retirée des favoris !');
        },
        error: (error) => {
          console.error('Erreur lors de la suppression :', error);
        }
      });

    } else {

      // Ajouter aux favoris
      this.favoriteService.addFavorite(
        Number(userId),
        formationId
      ).subscribe({
        next: (data) => {

          this.favorites.push(data);
          this.cdr.detectChanges();
          console.log('Formation ajoutée aux favoris !');
        },
        error: (error) => {
          console.error('Erreur lors de l’ajout :', error);
        }
      });

    }
  }

  // Charger ou récupérer les favoris de l'étudiant
  chargerFavoris(): void {
    const userId = sessionStorage.getItem('userId');

    if (!userId) {
      return;
    }

    this.favoriteService.getFavorites(Number(userId)).subscribe({
      next: (data) => {
        this.favorites = data;
        console.log('Liste des favoris :', this.favorites);
      },
      error: (error) => {
        console.error('Erreur lors du chargement des favoris :', error);
      }
    });
  }

  // méthode pour savoir si le bouton doit afficher « Ajouter aux favoris » ou « Retirer des favoris ».
  estFavorite(formationId: number): boolean {
    return this.favorites.some(
      favorite => Number(favorite.formationId) === Number(formationId)
    );
  }

  rechercherFormations(): void {
    console.log('Mot recherché :', this.motRecherche);
    console.log('Catégorie sélectionnée :', this.categorieSelectionnee);
    console.log('Niveau sélectionné :', this.niveauSelectionne);
    const aucunFiltre =
      !this.motRecherche.trim() &&
      this.categorieSelectionnee === null &&
      !this.niveauSelectionne;

    if (aucunFiltre) {
      this.formationService.getAllFormations().subscribe({
        next: (data) => {
          this.formations = data;
          this.cdr.detectChanges();
        },
        error: (error) => {
          console.error('Erreur lors du chargement des formations :', error);
        }
      });

      return;
    }

    this.formationService.searchFormations(
      this.motRecherche,
      this.categorieSelectionnee ?? undefined,
      this.niveauSelectionne
    ).subscribe({
      next: (data) => {
        this.formations = data;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors de la recherche :', error);
      }
    });
  }

  chargerCategories(): void {
    this.categoryService.getAllCategories().subscribe({
      next: (data) => {
        this.categories = data;
        this.cdr.detectChanges();

        console.log('Catégories récupérées :', this.categories);
      },
      error: (error) => {
        console.error('Erreur lors du chargement des catégories :', error);
      }
    });
  }

  chargerMaNote(formationId: number): void {

    const userId = Number(sessionStorage.getItem('userId'));

    this.ratingService.getRatingsByUser(userId).subscribe({

      next: (data) => {

        this.ratings = data;

        const rating = this.ratings.find(
          r => r.formationId === formationId
        );

        if (rating) {
          this.maNote = rating.score;
          this.noteSelectionnee = rating.score;
        } else {
          this.maNote = 0;
          this.noteSelectionnee = 0;
        }

        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Erreur lors du chargement de la note :', error);
      }

    });
  }

  noterFormation(score: number): void {

    if (!this.formationSelectionnee) {
      return;
    }

    const userId = Number(sessionStorage.getItem('userId'));

    if (!userId) {
      console.error("Identifiant de l'utilisateur introuvable.");
      return;
    }

    this.ratingService.addOrUpdateRating(
      userId,
      this.formationSelectionnee.id,
      score
    ).subscribe({

      next: (rating) => {

        this.maNote = rating.score;
        this.noteSelectionnee = rating.score;

        console.log("Évaluation enregistrée avec succès.");

        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error("Erreur lors de l'enregistrement de la note :", error);
      }

    });
  }

}
