import { Component, OnInit, inject, ChangeDetectorRef  } from '@angular/core';
import { forkJoin } from 'rxjs';

import { AdminDashboardService } from './dashboard.service';
import { FormationService } from '../../student/formations/formation.service';
import { AdminNavbar } from '../../../shared/admin-navbar/admin-navbar';

@Component({
  imports: [AdminNavbar],
  selector: 'app-dashboard',
  styleUrl: './dashboard.scss',
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {

  private dashboardService = inject(AdminDashboardService);
  private cdr = inject(ChangeDetectorRef);
  private formationService = inject(FormationService);

  // Indicateurs statistiques
  totalUsers = 0;
  totalConsultations = 0;
  acceptedRecommendations = 0;
  rejectedRecommendations = 0;

  // Classements Top 5
  mostRecommendedFormations: any[] = [];
  mostConsultedFormations: any[] = [];

  // Gestion du chargement et des erreurs
  isLoading = true;
  errorMessage = '';

  ngOnInit(): void {
    this.loadDashboardStatistics();
  }

  // Charger toutes les statistiques
  loadDashboardStatistics(): void {
    this.isLoading = true;
    this.errorMessage = '';

    forkJoin({
      users: this.dashboardService.getTotalUsers(),
      consultations: this.dashboardService.getTotalConsultations(),
      accepted: this.dashboardService.getAcceptedRecommendations(),
      rejected: this.dashboardService.getRejectedRecommendations(),
      mostRecommended: this.dashboardService.getMostRecommendedFormations(),
      mostConsulted: this.dashboardService.getMostConsultedFormations(),
      formations: this.formationService.getAllFormations()
    }).subscribe({
      next: (data) => {

        this.totalUsers = data.users;
        this.totalConsultations = data.consultations;
        this.acceptedRecommendations = data.accepted;
        this.rejectedRecommendations = data.rejected;

        this.mostRecommendedFormations = data.mostRecommended;

        // Associer chaque formation consultée à son titre
        this.mostConsultedFormations = data.mostConsulted.map(row => {

          const formation = data.formations.find(
            f => f.id === row[0]
          );

          return {
            formationId: row[0],
            formationTitle: formation?.title ?? 'Formation inconnue',
            totalConsultations: row[1]
          };
        });

        this.isLoading = false;
        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Erreur lors du chargement du dashboard :', error);

        this.errorMessage =
          'Impossible de charger les statistiques du tableau de bord.';

        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }
}
