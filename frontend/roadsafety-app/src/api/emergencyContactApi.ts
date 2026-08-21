import client from './client';
import { EmergencyContact } from '../types';

export const emergencyContactApi = {
    getAllContacts: async (): Promise<EmergencyContact[]> => {
        const response = await client.get<EmergencyContact[]>('/api/emergency-contacts');
        return response.data;
    },

    getContactById: async (id: number): Promise<EmergencyContact> => {
        const response = await client.get<EmergencyContact>(`/api/emergency-contacts/${id}`);
        return response.data;
    },

    createContact: async (data: EmergencyContact): Promise<EmergencyContact> => {
        const response = await client.post<EmergencyContact>('/api/emergency-contacts', data);
        return response.data;
    },

    updateContact: async (id: number, data: EmergencyContact): Promise<EmergencyContact> => {
        const response = await client.put<EmergencyContact>(`/api/emergency-contacts/${id}`, data);
        return response.data;
    },

    deleteContact: async (id: number): Promise<void> => {
        await client.delete(`/api/emergency-contacts/${id}`);
    },
};
