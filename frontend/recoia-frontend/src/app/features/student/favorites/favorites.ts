import { Component, inject, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

import { Sidebar } from '../../../shared/components/sidebar/sidebar';

import { FavoriteService } from './favorite.service';
import { FormationService } from '../formations/formation.service';

import { Favorite } from './favorite.model';
import { Formation } from '../formations/formation.model';

@Component({
  selector: 'app-favorites',
  imports: [CommonModule, Sidebar],
  templateUrl: './favorites.html',
  styleUrl: './favorites.scss',
})
export class Favorites implements OnInit {

  private favoriteService = inject(FavoriteService);
  private formationService = inject(FormationService);
  private cdr = inject(ChangeDetectorRef);
  private router = inject(Router);

  afficherConfirmation = false;
  formationASupprimer: Formation | null = null;

  favorites: Favorite[] = [];
  formationsFavorites: Formation[] = [];

  ngOnInit(): void {
    this.chargerFavoris();
  }

  chargerFavoris(): void {
    const userId = sessionStorage.getItem('userId');

    if (!userId) {
      return;
    }

    this.favoriteService.getFavorites(Number(userId)).subscribe({
      next: (data) => {
        this.favorites = data;

        this.formationService.getAllFormations().subscribe({
          next: (formations) => {
            this.formationsFavorites = formations.filter(
              formation => this.favorites.some(
                favorite => favorite.formationId === formation.id
              )
            );
            this.cdr.detectChanges();
          },
          error: (error) => {
            console.error('Erreur lors du chargement des formations :', error);
          }
        });
        
      },
      error: (error) => {
        console.error('Erreur lors du chargement des favoris :', error);
      }
    });
  }

  consulterFormation(formation: Formation): void {
    this.router.navigate(
      ['/student/formations'],
      {
        queryParams: { id: formation.id }
      }
    );
  }

  confirmerSuppression(): void {
    if (this.formationASupprimer) {
      this.retirerDesFavoris(this.formationASupprimer);
      this.fermerConfirmation();
    }
  }

  ouvrirConfirmation(formation: Formation): void {
    this.formationASupprimer = formation;
    this.afficherConfirmation = true;
  }

  fermerConfirmation(): void {
    this.afficherConfirmation = false;
    this.formationASupprimer = null;
  }

  retirerDesFavoris(formation: Formation): void {
    const userId = sessionStorage.getItem('userId');

    if (!userId) {
      return;
    }
    

    this.favoriteService.removeFavorite(
      Number(userId),
      formation.id
    ).subscribe({
      next: () => {
        // Supprimer la formation de la liste affichée
        this.formationsFavorites = this.formationsFavorites.filter(
          f => f.id !== formation.id
        );

        // Supprimer également le favori du tableau favorites
        this.favorites = this.favorites.filter(
          favorite => favorite.formationId !== formation.id
        );

        this.cdr.detectChanges();

        console.log('Formation retirée des favoris !');
      },
      error: (error) => {
        console.error('Erreur lors de la suppression du favori :', error);
      }
    });
  }
}