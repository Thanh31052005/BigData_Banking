import axiosClient from '../config/axiosClient';
import type { AuthResponse, LoginRequest, RegisterRequest } from '../types/auth.types';

export const authApi = {
  login: async (data: LoginRequest): Promise<AuthResponse> => {
    const res = await axiosClient.post<AuthResponse>('/auth/login', data);
    return res.data;
  },

  register: async (data: RegisterRequest): Promise<void> => {
    await axiosClient.post('/auth/register', data);
  },
};