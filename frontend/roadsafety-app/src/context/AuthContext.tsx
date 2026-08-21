import React, { createContext, useState, useEffect, useContext } from 'react';
import * as SecureStore from 'expo-secure-store';
import { authApi, LoginRequestData, RegisterRequestData } from '../api/authApi';
import { profileApi } from '../api/profileApi';
import client from '../api/client';
import { User, AuthResponse } from '../types';
import { AUTH_TOKEN_KEY, AUTH_USER_KEY } from '../constants/auth';

interface AuthContextType {
    user: User | null;
    token: string | null;
    loading: boolean;
    login: (data: LoginRequestData) => Promise<void>;
    register: (data: RegisterRequestData) => Promise<void>;
    logout: () => Promise<void>;
    updateUser: (updatedUser: User) => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export type AppExperience = 'REPORTER' | 'AUTHORITY' | 'RESPONDER' | 'ADMIN';

export function normalizeRole(role: string): string {
    let clean = (role || '').trim().toUpperCase();
    if (clean.startsWith('ROLE_')) { clean = clean.slice(5); }
    return clean;
}

export function mapRoleToExperience(role: string): AppExperience {
    const norm = normalizeRole(role);
    if (norm === 'AUTHORITY') { return 'AUTHORITY'; }
    if (norm === 'ADMIN') { return 'ADMIN'; }
    return 'REPORTER';
}

const enrichUserExperience = (usr: User | null): User | null => {
    if (!usr) return null;
    const normRole = normalizeRole(usr.role);
    return {
        ...usr,
        role: normRole,
        backendRole: normRole,
        experience: mapRoleToExperience(normRole),
    };
};

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
    const [user, setUser] = useState<User | null>(null);
    const [token, setToken] = useState<string | null>(null);
    const [loading, setLoading] = useState<boolean>(true);

    const logoutHelper = async (reason?: string) => {
        if (__DEV__) {
            console.log('[AUTH] CLEAR SESSION reason:', reason || 'Manual logout');
        }
        try {
            await SecureStore.deleteItemAsync(AUTH_TOKEN_KEY);
            await SecureStore.deleteItemAsync(AUTH_USER_KEY);
        } catch (e) {
            console.error('[AUTH] Error clearing secure store keys:', e);
        } finally {
            setToken(null);
            setUser(null);
        }
    };

    useEffect(() => {
        // Restore session on app boot
        const bootstrapAsync = async () => {
            try {
                const storedToken = await SecureStore.getItemAsync(AUTH_TOKEN_KEY);
                const storedUserStr = await SecureStore.getItemAsync(AUTH_USER_KEY);

                if (storedToken) {
                    console.log('[AUTH] Found stored session token');
                    setToken(storedToken);

                    if (storedUserStr) {
                        try {
                            const parsedUser = JSON.parse(storedUserStr);
                            console.log('[AUTH] Restoring session from cached user:', parsedUser.email);
                            setUser(enrichUserExperience(parsedUser));
                        } catch (parseErr) {
                            console.log('[AUTH] Failed to parse cached user settings:', parseErr);
                        }
                    }

                    // Render main experience immediately using cached data (prevents screen redirect flicker)
                    setLoading(false);

                    // Fetch profile in the background to verify the session remains valid
                    try {
                        const profile = await profileApi.getProfile();
                        console.log('[AUTH] Background profile validation succeeded.');
                        const enriched = enrichUserExperience(profile);
                        if (enriched) {
                            setUser(enriched);
                            await SecureStore.setItemAsync(AUTH_USER_KEY, JSON.stringify(enriched));
                        }
                    } catch (e: any) {
                        console.log('[AUTH] Background session verification failed:', e.message || e);
                        // Wipe stored session ONLY if we get a confirmed 401 Unauthorized
                        if (e.status === 401) {
                            console.log('[AUTH] Stored token has expired. Requesting logout.');
                            await logoutHelper('Background session verification got 401 Unauthorized');
                        }
                    }
                } else {
                    console.log('[AUTH] No stored session token found.');
                    setLoading(false);
                }
            } catch (e: any) {
                console.log('[AUTH] Bootstrapping failed:', e);
                await logoutHelper('Bootstrap exception: ' + (e?.message || e));
                setLoading(false);
            }
        };

        bootstrapAsync();
    }, []);

    // Set up a global HTTP 401 interceptor
    useEffect(() => {
        const interceptor = client.interceptors.response.use(
            (response) => response,
            async (error) => {
                if (error && error.status === 401) {
                    console.log('[AUTH] Received global HTTP 401 response. Wiping session state.');
                    await logoutHelper('Global Axios 401 responder interceptor');
                }
                return Promise.reject(error);
            }
        );
        return () => {
            client.interceptors.response.eject(interceptor);
        };
    }, []);

    const login = async (data: LoginRequestData) => {
        setLoading(true);
        if (__DEV__) {
            console.log('[AUTH] login submit', { email: data.email });
            console.log('[AUTH] API base URL', client.defaults.baseURL);
        }
        try {
            console.log('[AUTH] Attempting login: ', data.email);
            const res = await authApi.login(data);
            if (__DEV__) {
                console.log('[AUTH] login HTTP status', 200);
                console.log('[AUTH] response keys', Object.keys(res || {}));
                console.log('[AUTH] token present', !!res?.token);
                console.log('[AUTH] backend role', res?.role);
                const normRole = normalizeRole(res?.role);
                console.log('[AUTH] normalized role', normRole);
                console.log('[AUTH] experience', mapRoleToExperience(normRole));
            }
            console.log('[AUTH] Auth API success. Storing token...');

            await SecureStore.setItemAsync(AUTH_TOKEN_KEY, res.token);
            setToken(res.token);
            if (__DEV__) {
                console.log('[AUTH] SecureStore save completed');
            }

            const basicUser = {
                id: res.userId,
                fullName: res.fullName,
                email: res.email,
                phone: res.phone,
                role: res.role,
            };

            const enriched = enrichUserExperience(basicUser);
            if (enriched) {
                if (__DEV__) {
                    console.log('[AUTH] setUser called true/false', true);
                }
                setUser(enriched);
                await SecureStore.setItemAsync(AUTH_USER_KEY, JSON.stringify(enriched));
            }

            // Fetch complete profile details (enriching medical info & settings)
            if (__DEV__) {
                console.log('[AUTH] profile request started');
            }
            try {
                const profile = await profileApi.getProfile();
                if (__DEV__) {
                    console.log('[AUTH] profile HTTP status', 200);
                }
                const enrichedProfile = enrichUserExperience(profile);
                if (enrichedProfile) {
                    if (__DEV__) {
                        console.log('[AUTH] setUser called true/false', true);
                    }
                    setUser(enrichedProfile);
                    await SecureStore.setItemAsync(AUTH_USER_KEY, JSON.stringify(enrichedProfile));
                }
            } catch (pError: any) {
                if (__DEV__) {
                    console.log('[AUTH] profile HTTP status/error', pError.status || pError.message || pError);
                }
                console.log('[AUTH] Profile background update failed (non-blocking):', pError);
            }
        } catch (error) {
            setLoading(false);
            throw error;
        } finally {
            setLoading(false);
        }
    };

    const register = async (data: RegisterRequestData) => {
        setLoading(true);
        try {
            console.log('[AUTH] Attempting registration: ', data.email);
            const res = await authApi.register(data);
            console.log('[AUTH] Register API success. Storing token...');

            await SecureStore.setItemAsync(AUTH_TOKEN_KEY, res.token);
            setToken(res.token);

            const basicUser = {
                id: res.userId,
                fullName: res.fullName,
                email: res.email,
                phone: res.phone,
                role: res.role,
            };

            const enriched = enrichUserExperience(basicUser);
            if (enriched) {
                setUser(enriched);
                await SecureStore.setItemAsync(AUTH_USER_KEY, JSON.stringify(enriched));
            }

            try {
                const profile = await profileApi.getProfile();
                const enrichedProfile = enrichUserExperience(profile);
                if (enrichedProfile) {
                    setUser(enrichedProfile);
                    await SecureStore.setItemAsync(AUTH_USER_KEY, JSON.stringify(enrichedProfile));
                }
            } catch (pError) {
                console.log('[AUTH] Profile background update failed (non-blocking):', pError);
            }
        } catch (error) {
            setLoading(false);
            throw error;
        } finally {
            setLoading(false);
        }
    };

    const logout = async () => {
        setLoading(true);
        await logoutHelper('Manual user action');
        setLoading(false);
    };

    const updateUser = (updatedUser: User) => {
        setUser(enrichUserExperience(updatedUser));
    };

    return (
        <AuthContext.Provider value={{ user, token, loading, login, register, logout, updateUser }}>
            {children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => {
    const context = useContext(AuthContext);
    if (context === undefined) {
        throw new Error('useAuth must be used within an AuthProvider');
    }
    return context;
};
