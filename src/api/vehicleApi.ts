import client from './client';
import { Vehicle, VehicleRequest } from '../types';

export const vehicleApi = {
    getMyVehicles: async (): Promise<Vehicle[]> => {
        const response = await client.get<Vehicle[]>('/api/vehicles');
        return response.data;
    },

    getVehicleById: async (id: number): Promise<Vehicle> => {
        const response = await client.get<Vehicle>(`/api/vehicles/${id}`);
        return response.data;
    },

    registerVehicle: async (data: VehicleRequest): Promise<Vehicle> => {
        const response = await client.post<Vehicle>('/api/vehicles', data);
        return response.data;
    },

    updateVehicle: async (id: number, data: VehicleRequest): Promise<Vehicle> => {
        const response = await client.put<Vehicle>(`/api/vehicles/${id}`, data);
        return response.data;
    },

    deleteVehicle: async (id: number): Promise<void> => {
        await client.delete(`/api/vehicles/${id}`);
    },
};
