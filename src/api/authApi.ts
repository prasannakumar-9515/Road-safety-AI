import client from './client';
import { AuthResponse, User } from '../types';

export interface LoginRequestData {
    email: string;
    password: string;
}

export interface RegisterRequestData {
    fullName: string;
    email: string;
    phone: string;
    password: string;
    role: string;
    bloodGroup?: string;
    medicalInfo?: string;
    preferredLanguage?: string;
}

export const authApi = {
    login: async (data: LoginRequestData): Promise<AuthResponse> => {
        const response = await client.post<AuthResponse>('/api/auth/login', data);
        return response.data;
    },

    register: async (data: RegisterRequestData): Promise<AuthResponse> => {
        const response = await client.post<AuthResponse>('/api/auth/register', data);
        return response.data;
    },
};
