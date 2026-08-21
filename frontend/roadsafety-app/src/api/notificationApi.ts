import client from './client';
import { Notification } from '../types';

export interface DeviceTokenRequestData {
    token: string;
    platform: 'IOS' | 'ANDROID' | 'WEB';
}

export interface DeviceTokenData {
    id: number;
    userId: number;
    token: string;
    platform: string;
    active: boolean;
    createdAt: string;
    updatedAt: string;
    lastUsedAt: string;
}

export interface EmergencyNotificationSendResponseData {
    success: boolean;
    sentCount: number;
    results: {
        recipientName: string;
        recipientType: string;
        success: boolean;
        errorReason?: string;
    }[];
}

export const notificationApi = {
    registerDeviceToken: async (data: DeviceTokenRequestData): Promise<DeviceTokenData> => {
        const response = await client.post<DeviceTokenData>('/api/device-tokens', data);
        return response.data;
    },

    deleteDeviceToken: async (id: number): Promise<void> => {
        await client.delete(`/api/device-tokens/${id}`);
    },

    sendEmergencyNotifications: async (emergencyId: number): Promise<EmergencyNotificationSendResponseData> => {
        const response = await client.post<EmergencyNotificationSendResponseData>(
            `/api/emergencies/${emergencyId}/notifications/send`
        );
        return response.data;
    },

    getNotificationsByEmergency: async (emergencyId: number): Promise<Notification[]> => {
        const response = await client.get<Notification[]>(`/api/emergencies/${emergencyId}/notifications`);
        return response.data;
    },

    markAsRead: async (notificationId: number): Promise<Notification> => {
        const response = await client.patch<Notification>(`/api/notifications/${notificationId}/read`);
        return response.data;
    },
};
