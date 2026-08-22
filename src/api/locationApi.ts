import client from './client';
import { NearbyAuthority } from '../types';

export interface EmergencyLocationRequestData {
    latitude: number;
    longitude: number;
    address?: string;
}

export interface EmergencyLocationResponseData {
    id: number;
    emergencyId: number;
    latitude: number;
    longitude: number;
    address?: string;
    createdAt: string;
}

export interface EmergencyNearbyAuthoritiesResponseData {
    emergencyId: number;
    location: EmergencyLocationResponseData;
    severity: string;
    requiredServiceTypes: string[];
    nearbyAuthorities: NearbyAuthority[];
    warnings?: string[];
}

export const locationApi = {
    saveLocation: async (emergencyId: number, data: EmergencyLocationRequestData): Promise<EmergencyLocationResponseData> => {
        const response = await client.post<EmergencyLocationResponseData>(`/api/emergencies/${emergencyId}/location`, data);
        return response.data;
    },

    getLocation: async (emergencyId: number): Promise<EmergencyLocationResponseData> => {
        const response = await client.get<EmergencyLocationResponseData>(`/api/emergencies/${emergencyId}/location`);
        return response.data;
    },

    getNearbyAuthorities: async (emergencyId: number, radiusKm?: number): Promise<EmergencyNearbyAuthoritiesResponseData> => {
        const params = radiusKm ? { radiusKm } : {};
        const response = await client.get<EmergencyNearbyAuthoritiesResponseData>(
            `/api/emergencies/${emergencyId}/nearby-authorities`,
            { params }
        );
        return response.data;
    },
};
