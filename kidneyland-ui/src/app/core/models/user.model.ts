export interface User {
  id: number;
  username: string;
  email: string;
  role: string;
  accessToken?: string;
  tokenType?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  role: string;
}
