import axios from 'axios';
import * as SecureStore from 'expo-secure-store';
import { AUTH_TOKEN_KEY } from '../constants/auth';

const API_BASE_URL = process.env.EXPO_PUBLIC_API_BASE_URL || 'http://localhost:8080';

const client = axios.create({
    baseURL: API_BASE_URL,
    timeout: 15000,
    headers: {
        'Content-Type': 'application/json',
    },
});

// Request interceptor to automatically attach stored JWT
client.interceptors.request.use(
    async (config) => {
        try {
            const token = await SecureStore.getItemAsync(AUTH_TOKEN_KEY);
            if (token) {
                config.headers.Authorization = `Bearer ${token}`;
            }
        } catch (e) {
            console.error('Error fetching token from SecureStore:', e);
        }
        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

// Response interceptor to normalize error handling
client.interceptors.response.use(
    (response) => response,
    async (error) => {
        let normalizedError = {
            message: 'An unexpected connection error occurred.',
            status: 500,
            errors: null as any,
        };

        if (error.response) {
            normalizedError.status = error.response.status;
            normalizedError.message = error.response.data?.message || normalizedError.message;
            if (error.response.data?.errors) {
                normalizedError.errors = error.response.data.errors;
            }
        } else if (error.request) {
            normalizedError.message = 'Service is unreachable. Please check your network connection.';
        }

        return Promise.reject(normalizedError);
    }
);

export default client;
export { API_BASE_URL };
