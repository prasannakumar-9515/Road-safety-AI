import client from './client';

export interface EvidenceResponseData {
    id: number;
    emergencyId: number;
    fileUrl: string;
    fileType: string;
    createdAt: string;
}

export const evidenceApi = {
    uploadEvidence: async (emergencyId: number, fileUri: string, mimeType: string, fileName: string): Promise<EvidenceResponseData> => {
        const formData = new FormData();
        // In React Native, FormData needs an object that looks like this
        formData.append('file', {
            uri: fileUri,
            type: mimeType,
            name: fileName,
        } as any);

        const response = await client.post<EvidenceResponseData>(
            `/api/evidence/${emergencyId}`,
            formData,
            {
                headers: {
                    'Content-Type': 'multipart/form-data',
                },
            }
        );
        return response.data;
    },

    getEvidence: async (emergencyId: number): Promise<EvidenceResponseData[]> => {
        const response = await client.get<EvidenceResponseData[]>(`/api/evidence/${emergencyId}`);
        return response.data;
    },
};
