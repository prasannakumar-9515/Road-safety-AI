export interface User {
    id: number;
    fullName: string;
    email: string;
    phone: string;
    role: string; // e.g. 'USER', 'AUTHORITY', 'RESPONDER', 'ADMIN'
    backendRole?: string;
    experience?: 'REPORTER' | 'AUTHORITY' | 'RESPONDER' | 'ADMIN';
    bloodGroup?: string;
    medicalInfo?: string;
    preferredLanguage?: string;
    createdAt?: string;
    updatedAt?: string;
}

export interface AuthResponse {
    token: string;
    userId: number;
    fullName: string;
    email: string;
    phone: string;
    role: string;
}

export interface Vehicle {
    id: number;
    ownerId: number;
    ownerName: string;
    vehicleNumber: string;
    vehicleType: string;
    vehicleModel: string;
    vehicleMake: string;
    registrationDate?: string;
    createdAt?: string;
}

export interface VehicleRequest {
    vehicleNumber: string;
    vehicleType: string;
    vehicleModel: string;
    vehicleMake: string;
    registrationDate?: string;
}

export interface Emergency {
    id: number;
    userId: number;
    vehicleId: number;
    vehicleNumber: string;
    emergencyType: string;
    description: string;
    latitude: number;
    longitude: number;
    status: string; // e.g. 'REPORTED', 'AI_ASSESSED', 'RESPONDER_ASSIGNED', 'EN_ROUTE', 'ARRIVED', 'RESOLVED'
    createdAt: string;
    updatedAt?: string;
}

export interface EmergencyRequest {
    vehicleId: number;
    emergencyType: string;
    description: string;
    latitude: number;
    longitude: number;
}

export interface RescueResponse {
    responseId: number;
    emergencyId: number;
    authorityId: number;
    authorityName: string;
    authorityType: string;
    responderName?: string;
    responderContact?: string;
    vehicleNumber?: string;
    status: string; // e.g. 'ACCEPTED', 'RESPONDER_ASSIGNED', 'EN_ROUTE', 'ARRIVED', 'RESOLVED'
    assignedAt?: string;
    acceptedAt?: string;
    departedAt?: string;
    arrivedAt?: string;
    completedAt?: string;
    etaMinutes?: number;
    dispatchLatencySeconds?: number;
    travelDurationSeconds?: number;
    totalResolutionTimeSeconds?: number;
}

export interface NearbyAuthority {
    name: string;
    serviceType: string;
    phone: string;
    address: string;
    latitude: number;
    longitude: number;
    distanceKm: number;
    navigationUrl?: string;
    callAvailable?: boolean;
}

export interface EmergencyContact {
    id?: number;
    name: string;
    relationship: string;
    phone: string;
    isPrimary?: boolean;
}

export interface Notification {
    id: number;
    title: string;
    message: string;
    read: boolean;
    createdAt: string;
}

export interface TrackingEvent {
    responseId: number;
    status: string;
    latitude?: number;
    longitude?: number;
    etaMinutes?: number;
    updatedAt: string;
}
