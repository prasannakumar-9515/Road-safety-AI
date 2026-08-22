import client from './client';
import { Emergency, EmergencyRequest } from '../types';

export interface IncidentType {
    id: number;
    name: string;
    description?: string;
    severityLevel?: string;
    isActive?: boolean;
}

export const emergencyApi = {
    createEmergency: async (data: EmergencyRequest): Promise<Emergency> => {
        const response = await client.post<Emergency>('/api/emergencies', data);
        return response.data;
    },

    getMyEmergencies: async (): Promise<Emergency[]> => {
        const response = await client.get<Emergency[]>('/api/emergencies');
        return response.data;
    },

    getEmergencyById: async (id: number): Promise<Emergency> => {
        const response = await client.get<Emergency>(`/api/emergencies/${id}`);
        return response.data;
    },

    updateEmergencyStatus: async (id: number, status: string): Promise<Emergency> => {
        const response = await client.put<Emergency>(`/api/emergencies/${id}/status`, { status });
        return response.data;
    },

    getIncidentTypes: async (): Promise<IncidentType[]> => {
        const response = await client.get<IncidentType[]>('/api/incident-types');
        return response.data;
    },
};
