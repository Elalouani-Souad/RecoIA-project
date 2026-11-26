export interface Recommendation {
  id: number;
  formationId: number;
  formationTitle: string;
  formationDescription: string;
  level: string;
  durationHours: number;
  categoryName: string;
  score: number;
  explanation: string;
  createdAt: string;
}

export interface RecommendationBatch {
  id: number;
  createdAt: string;
  recommendationCount: number;
}

export interface RecommendationFeedback {
  id: number;
  userId: number;
  formationId: number;
  status: 'ACCEPTED' | 'REJECTED';
  createdAt: string;
}
