import client from './client';
import { User } from '../types';

export interface UpdateProfileRequestData {
    fullName: string;
    phone: string;
    bloodGroup?: string;
    medicalInfo?: string;
    preferredLanguage?: string;
}

export const profileApi = {
    getProfile: async (): Promise<User> => {
        const response = await client.get<User>('/api/users/profile');
        return response.data;
    },

    updateProfile: async (data: UpdateProfileRequestData): Promise<User> => {
        const response = await client.put<User>('/api/users/profile', data);
        return response.data;
    },
};
