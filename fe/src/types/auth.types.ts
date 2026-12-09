export type UserRole = 'ADMIN' | 'USER';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
  fullName: string;
  email: string;
  phone: string;
  transferPin: string;
}

export interface AuthResponse {
  token: string;
  username: string;
  role: UserRole;
}

export interface JwtPayload {
  sub: string;   // username
  role: UserRole;
  exp: number;
}