import client from './client';
import { RescueResponse } from '../types';

export interface AuthorityEmergencySummaryResponse {
    emergencyId: number;
    vehicleNumber: string;
    emergencyType: string;
    severity: string;
    status: string;
    createdAt: string;
}

export interface AuthorityEmergencyDetailResponse {
    emergencyId: number;
    reporterName: string;
    reporterPhone: string;
    vehicleNumber: string;
    vehicleType: string;
    vehicleModel: string;
    vehicleMake: string;
    emergencyType: string;
    description?: string;
    latitude: number;
    longitude: number;
    status: string;
    createdAt: string;
    aiClassification?: string;
    aiSeverity?: string;
    aiConfidence?: number;
    aiSummary?: string;
    activeResponses: RescueResponse[];
}

export interface EmergencyRejectRequest {
    reason: string;
    comments?: string;
}

export interface ResponderAssignmentRequest {
    responderName: string;
    responderContact: string;
    vehicleNumber: string;
    etaMinutes: number;
}

export const authorityApi = {
    getInbox: async (): Promise<AuthorityEmergencySummaryResponse[]> => {
        const response = await client.get<AuthorityEmergencySummaryResponse[]>('/api/authority/inbox');
        return response.data;
    },

    getEmergencyDetail: async (emergencyId: number): Promise<AuthorityEmergencyDetailResponse> => {
        const response = await client.get<AuthorityEmergencyDetailResponse>(`/api/authority/emergencies/${emergencyId}`);
        return response.data;
    },

    acceptEmergency: async (emergencyId: number): Promise<RescueResponse> => {
        const response = await client.post<RescueResponse>(`/api/authority/emergencies/${emergencyId}/accept`);
        return response.data;
    },

    rejectEmergency: async (emergencyId: number, data: EmergencyRejectRequest): Promise<void> => {
        await client.post(`/api/authority/emergencies/${emergencyId}/reject`, data);
    },

    assignResponder: async (emergencyId: number, data: ResponderAssignmentRequest): Promise<RescueResponse> => {
        const response = await client.post<RescueResponse>(
            `/api/authority/emergencies/${emergencyId}/assign-responder`,
            data
        );
        return response.data;
    },

    updateResponseStatus: async (responseId: number, status: string): Promise<RescueResponse> => {
        const response = await client.patch<RescueResponse>(
            `/api/authority/responses/${responseId}/status`,
            null, // No body
            { params: { status } }
        );
        return response.data;
    },
};
