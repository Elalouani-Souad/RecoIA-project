
export interface StudentProfile {
  id: number;
  userId: number;
  educationLevel: string;
  fieldOfStudy: string;
}

export interface ProfileRequest {
  educationLevel: string;
  fieldOfStudy: string;
}

export interface Interest {
  id: number;
  studentId: number;
  categoryId: number;
}

export interface InterestRequest {
  categoryIds: number[];
}
