import client from './client';
import { RescueResponse } from '../types';

export interface LocationUpdateRequestData {
    latitude: number;
    longitude: number;
}

export interface EtaUpdateRequestData {
    etaMinutes: number;
}

export const responderApi = {
    getAssignedResponses: async (): Promise<RescueResponse[]> => {
        const response = await client.get<RescueResponse[]>('/api/rescue-responses');
        return response.data;
    },

    updateLocation: async (responseId: number, data: LocationUpdateRequestData): Promise<RescueResponse> => {
        const response = await client.patch<RescueResponse>(`/api/responses/${responseId}/location`, data);
        return response.data;
    },

    updateEta: async (responseId: number, data: EtaUpdateRequestData): Promise<RescueResponse> => {
        const response = await client.patch<RescueResponse>(`/api/responses/${responseId}/eta`, data);
        return response.data;
    },

    updateStatus: async (responseId: number, status: 'EN_ROUTE' | 'ARRIVED' | 'RESOLVED', etaMinutes?: number): Promise<RescueResponse> => {
        // First retrieve the response record to preserve existing structure parameters
        const original = await client.get<RescueResponse>(`/api/rescue-responses/${responseId}`);
        const rescueObject = {
            ...original.data,
            status,
            ...(etaMinutes !== undefined ? { etaMinutes } : {})
        };
        const response = await client.put<RescueResponse>(`/api/rescue-responses/${responseId}`, rescueObject);
        return response.data;
    }
};
