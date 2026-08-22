import client from './client';

export interface AiAnalysisResponse {
    analysisId: number;
    emergencyId: number;
    incidentDetected: boolean;
    incidentTypes: string[];
    severity: string;
    severityScore: number;
    confidenceScore: number;
    vehicleCount: number;
    personsDetected: number;
    vehicleDamage?: string;
    fireDetected: boolean;
    smokeDetected: boolean;
    roadObstructionDetected: boolean;
    possibleInjury: boolean;
    hazards: string[];
    recommendedServices: string[];
    aiSummary: string;
    recommendedAction?: string;
    status: string;
    modelName?: string;
    processingTimeMs?: number;
    analyzedAt: string;
    warnings?: string[];
}

export const aiAnalysisApi = {
    analyzeEmergency: async (emergencyId: number): Promise<AiAnalysisResponse> => {
        const response = await client.post<AiAnalysisResponse>(`/api/ai-analysis/emergency/${emergencyId}`);
        return response.data;
    },

    getLatestAnalysis: async (emergencyId: number): Promise<AiAnalysisResponse> => {
        const response = await client.get<AiAnalysisResponse>(`/api/ai-analysis/emergency/${emergencyId}`);
        return response.data;
    },
};
