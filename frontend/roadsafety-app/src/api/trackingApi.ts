import client from './client';
import { RescueResponse } from '../types';

export interface ResponseTimelineEventResponseData {
    event: string;
    timestamp: string;
    notes?: string;
}

export interface EmergencyTrackingResponseData {
    emergencyId: number;
    overallStatus: string;
    createdAt: string;
    activeResponses: RescueResponse[];
    timeline: ResponseTimelineEventResponseData[];
}

export const trackingApi = {
    getEmergencyTracking: async (emergencyId: number): Promise<EmergencyTrackingResponseData> => {
        const response = await client.get<EmergencyTrackingResponseData>(`/api/tracking/emergencies/${emergencyId}`);
        return response.data;
    },
};
