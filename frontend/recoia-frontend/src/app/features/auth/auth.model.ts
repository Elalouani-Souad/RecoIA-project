export interface LoginRequest {
  email: string;
  password: string;
}

export interface AuthResponse {
  message: string;
  userId: number;
  username: string;
  email: string;
  role: string;
  token: string;
}


export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  confirmPassword: string;
}

