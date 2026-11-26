import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Sidebar } from '../../../shared/components/sidebar/sidebar';
import { RecommendationService } from './recommendation.service';
import { Recommendation, RecommendationFeedback  } from './recommendation.model';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-recommendations',
  standalone: true,
  imports: [CommonModule, Sidebar, RouterLink],
  templateUrl: './recommendations.html',
  styleUrl: './recommendations.scss'
})
export class Recommendations implements OnInit {

  private recommendationService = inject(RecommendationService);
  private cdr = inject(ChangeDetectorRef);

  recommendations: Recommendation[] = [];

  feedbacks: RecommendationFeedback[] = [];
  feedbackEnCours: number | null = null;
  messageFeedbackErreur: string = '';

  chargement: boolean = false;
  generationEnCours: boolean = false;
  messageErreur: string = '';

  ngOnInit(): void {
    this.chargerRecommandations();
    this.chargerFeedbacks();
  }

  // Charger les dernières recommandations
  chargerRecommandations(): void {
    this.chargement = true;
    this.messageErreur = '';

    this.recommendationService.getRecommendations().subscribe({
      next: (data) => {
        this.recommendations = data;
        this.chargement = false;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors du chargement des recommandations :', error);
        this.messageErreur = 'Impossible de charger les recommandations.';
        this.chargement = false;
        this.cdr.detectChanges();
      }
    });
  }

  // Générer de nouvelles recommandations
  genererRecommandations(): void {
    this.generationEnCours = true;
    this.messageErreur = '';

    this.recommendationService.generateRecommendations().subscribe({
      next: (data) => {
        this.recommendations = data;
        this.generationEnCours = false;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors de la génération :', error);
        this.messageErreur = 'Une erreur est survenue lors de la génération des recommandations.';
        this.generationEnCours = false;
        this.cdr.detectChanges();
      }
    });
  }

  // Charger les feedbacks de l'étudiant connecté
  chargerFeedbacks(): void {

    const userId = Number(sessionStorage.getItem('userId'));

    if (!userId) {
      return;
    }

    this.recommendationService.getFeedbacks(userId).subscribe({
      next: (data) => {
        this.feedbacks = data;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors du chargement des feedbacks :', error);
        this.messageFeedbackErreur = 'Impossible de charger vos réactions.';
        this.cdr.detectChanges();
      }
    });
  }

  // Enregistrer ou modifier le feedback d'une recommandation
  donnerFeedback(
    formationId: number,
    status: 'ACCEPTED' | 'REJECTED'
  ): void {

    const userId = Number(sessionStorage.getItem('userId'));

    if (!userId) {
      this.messageFeedbackErreur = 'Utilisateur non identifié.';
      return;
    }

    this.feedbackEnCours = formationId;
    this.messageFeedbackErreur = '';

    this.recommendationService.addFeedback(
      userId,
      formationId,
      status
    ).subscribe({
      next: (data) => {

        const index = this.feedbacks.findIndex(
          feedback => feedback.formationId === formationId
        );

        if (index !== -1) {
          this.feedbacks[index] = data;
        } else {
          this.feedbacks.push(data);
        }

        this.feedbackEnCours = null;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors de l-enregistrement du feedback :', error);
        this.messageFeedbackErreur = 'Impossible d-enregistrer votre réaction.';
        this.feedbackEnCours = null;
        this.cdr.detectChanges();
      }
    });
  }
}

