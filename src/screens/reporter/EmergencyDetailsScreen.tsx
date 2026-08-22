import React, { useEffect, useState, useRef } from 'react';
import {
    StyleSheet,
    Text,
    View,
    TouchableOpacity,
    SafeAreaView,
    ActivityIndicator,
    ScrollView,
    FlatList,
    Alert,
    Linking,
    Platform,
} from 'react-native';
import MapView, { Marker, Polyline } from 'react-native-maps';
import { Client } from '@stomp/stompjs';
import * as SecureStore from 'expo-secure-store';
import { AUTH_TOKEN_KEY } from '../../constants/auth';
import { trackingApi, EmergencyTrackingResponseData } from '../../api/trackingApi';
import { RescueResponse } from '../../types';
import { COLORS, SPACING, TYPOGRAPHY } from '../../theme/theme';

// Polyfills for TextEncoder/Decoder, which are missing in React Native but needed by @stomp/stompjs
// @ts-ignore
import { TextEncoder, TextDecoder } from 'text-encoding';
(globalThis as any).TextEncoder = TextEncoder;
(globalThis as any).TextDecoder = TextDecoder;

export default function EmergencyDetailsScreen({ route, navigation }: any) {
    const { emergencyId } = route.params || { emergencyId: 1 };

    const [loading, setLoading] = useState(true);
    const [data, setData] = useState<EmergencyTrackingResponseData | null>(null);
    const [responders, setResponders] = useState<RescueResponse[]>([]);
    const [responderLocations, setResponderLocations] = useState<Record<number, { latitude: number; longitude: number }>>({});

    const stompClientRef = useRef<Client | null>(null);

    const fetchTrackingDetails = async () => {
        try {
            const details = await trackingApi.getEmergencyTracking(emergencyId);
            setData(details);
            setResponders(details.activeResponses || []);

            // Seed initial location markers from tracking response
            const locations: Record<number, { latitude: number; longitude: number }> = {};
            details.activeResponses.forEach((res) => {
                // If responder location is provided by backend
                if ((res as any).currentLatitude && (res as any).currentLongitude) {
                    locations[res.responseId] = {
                        latitude: (res as any).currentLatitude,
                        longitude: (res as any).currentLongitude,
                    };
                }
            });
            setResponderLocations(locations);
        } catch (e: any) {
            console.log('Failed to fetch tracking data snapshot:', e);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        // 1. Fetch REST snapshot on load
        fetchTrackingDetails();

        // 2. Establish live WebSocket STOMP subscription
        const connectWebSocket = async () => {
            try {
                const token = await SecureStore.getItemAsync(AUTH_TOKEN_KEY);
                if (!token) return;

                // In emulator use local dev server URL
                const brokerURL = process.env.EXPO_PUBLIC_WS_URL || (Platform.OS === 'android' ? 'ws://10.0.2.2:8080/ws' : 'ws://localhost:8080/ws');

                const client = new Client({
                    brokerURL,
                    connectHeaders: {
                        Authorization: `Bearer ${token}`,
                    },
                    debug: (str) => {
                        console.log('STOMP Debug:', str);
                    },
                    reconnectDelay: 5000,
                    heartbeatIncoming: 4000,
                    heartbeatOutgoing: 4000,
                });

                client.onConnect = (frame) => {
                    console.log('STOMP Connected successfully!');

                    // Subscription A: Status updates for this Emergency
                    client.subscribe(`/topic/emergencies/${emergencyId}/updates`, (message) => {
                        try {
                            const body = JSON.parse(message.body) as RescueResponse;
                            console.log('WS Update received:', body);

                            // Update state list
                            setResponders((prev) => {
                                const idx = prev.findIndex((r) => r.responseId === body.responseId);
                                if (idx > -1) {
                                    const updated = [...prev];
                                    updated[idx] = { ...updated[idx], status: body.status, etaMinutes: body.etaMinutes };
                                    return updated;
                                } else {
                                    return [...prev, body];
                                }
                            });

                            // Play minor alert or notification
                            Alert.alert('Status Update', `Responder ${body.responderName || 'unit'} status changed: ${body.status}`);
                        } catch (err) {
                            console.error('Error parsing WS status msg:', err);
                        }
                    });

                    // Subscription B: Location updates for active responders mapping to emergency
                    setResponders((currentResponders) => {
                        currentResponders.forEach((resp) => {
                            client.subscribe(`/topic/responses/${resp.responseId}/location`, (locMessage) => {
                                try {
                                    const locBody = JSON.parse(locMessage.body);
                                    console.log('WS Location update:', locBody);
                                    setResponderLocations((prevLocs) => ({
                                        ...prevLocs,
                                        [locBody.responseId]: {
                                            latitude: locBody.latitude,
                                            longitude: locBody.longitude,
                                        },
                                    }));
                                } catch (err) {
                                    console.log('Error parsing location WS message:', err);
                                }
                            });
                        });
                        return currentResponders;
                    });
                };

                client.onStompError = (frame) => {
                    console.error('STOMP Error:', frame.headers['message']);
                };

                client.activate();
                stompClientRef.current = client;
            } catch (err) {
                console.error('WebSocket startup error:', err);
            }
        };

        connectWebSocket();

        return () => {
            if (stompClientRef.current) {
                stompClientRef.current.deactivate();
            }
        };
    }, [emergencyId]);

    const handleCallContact = (phone?: string) => {
        if (!phone) {
            Alert.alert('Call Unavailable', 'Contact phone number was not provided.');
            return;
        }
        Linking.openURL(`tel:${phone}`);
    };

    const getStepStatusIndex = (status?: string) => {
        switch (status) {
            case 'REPORTED':
                return 0;
            case 'ACCEPTED':
                return 1;
            case 'EN_ROUTE':
                return 2;
            case 'ARRIVED':
                return 3;
            case 'RESOLVED':
                return 4;
            default:
                return 0;
        }
    };

    if (loading) {
        return (
            <View style={styles.loadingContainer}>
                <ActivityIndicator color={COLORS.primary} size="large" />
                <Text style={styles.loadingText}>Retrieving Dispatch Status...</Text>
            </View>
        );
    }

    const overallStatus = data?.overallStatus || 'REPORTED';
    const steps = ['Reported', 'Accepted', 'En Route', 'Arrived', 'Resolved'];
    const activeStep = getStepStatusIndex(overallStatus);

    return (
        <SafeAreaView style={styles.container}>
            {/* Upper Tracking Map Panel */}
            <View style={styles.mapFrame}>
                <MapView
                    style={styles.map}
                    initialRegion={{
                        latitude: 12.9715987, // Mock regional center
                        longitude: 77.5945627,
                        latitudeDelta: 0.035,
                        longitudeDelta: 0.035,
                    }}
                >
                    {/* Incident Pin */}
                    <Marker
                        coordinate={{ latitude: 12.9715987, longitude: 77.5945627 }}
                        title="Emergency Incident Spot"
                        pinColor={COLORS.secondary}
                    />

                    {/* Responder Live WebSocket Pins */}
                    {Object.entries(responderLocations).map(([resId, loc]) => {
                        const respMeta = responders.find((r) => r.responseId === Number(resId));
                        return (
                            <Marker
                                key={resId}
                                coordinate={loc}
                                title={respMeta?.responderName || 'Emergency Responder'}
                                description={`ETA: ${respMeta?.etaMinutes || '--'} min`}
                                pinColor="#007aff"
                            />
                        );
                    })}
                </MapView>
            </View>

            {/* Details Bottom Card Panel */}
            <ScrollView style={styles.detailsCard}>
                <View style={styles.detailsHeader}>
                    <Text style={styles.detailsTitle}>Live Rescue Progress</Text>
                    <View style={styles.statusBadge}>
                        <Text style={styles.statusText}>{overallStatus}</Text>
                    </View>
                </View>

                {/* Horizontal Pipeline Steps UI */}
                <View style={styles.pipelineRow}>
                    {steps.map((step, idx) => (
                        <View key={step} style={styles.stepBubbleContainer}>
                            <View
                                style={[
                                    styles.stepBubble,
                                    idx <= activeStep ? styles.stepBubblePassed : styles.stepBubblePending,
                                ]}
                            >
                                <Text style={styles.stepNum}>{idx + 1}</Text>
                            </View>
                            <Text style={styles.stepLabel}>{step}</Text>
                        </View>
                    ))}
                </View>

                <Text style={styles.sectionTitle}>Assigned Emergency Responders</Text>

                {responders.length === 0 ? (
                    <View style={styles.waitingCard}>
                        <Text style={styles.waitingText}>Awaiting Authority Dispatch Acceptance...</Text>
                        <Text style={styles.waitingSub}>
                            Nearby responders will highlight here as soon as nearby safety units accept control assignment.
                        </Text>
                    </View>
                ) : (
                    responders.map((item) => (
                        <View key={item.responseId} style={styles.responderBox}>
                            <View style={styles.resUpper}>
                                <Text style={styles.resName}>{item.responderName || 'Triage Unit'}</Text>
                                <Text style={styles.resPlate}>{item.vehicleNumber || 'AMBULANCE'}</Text>
                            </View>
                            <Text style={styles.resStatus}>
                                Status: <Text style={{ color: COLORS.secondary, fontWeight: '700' }}>{item.status}</Text>
                            </Text>
                            <Text style={styles.resEta}>
                                ETA: {item.etaMinutes ? `${item.etaMinutes} mins` : 'Calculating route...'}
                            </Text>
                            <TouchableOpacity
                                style={styles.callBtn}
                                onPress={() => handleCallContact(item.responderContact)}
                            >
                                <Text style={styles.callBtnText}>📞 Contact Dispatcher</Text>
                            </TouchableOpacity>
                        </View>
                    ))
                )}

                <TouchableOpacity style={styles.closeBtn} onPress={() => navigation.navigate('Home')}>
                    <Text style={styles.closeBtnText}>Return to Dashboard</Text>
                </TouchableOpacity>
                <View style={{ height: 40 }} />
            </ScrollView>
        </SafeAreaView>
    );
}

const styles = StyleSheet.create({
    container: {
        flex: 1,
        backgroundColor: COLORS.background,
    },
    loadingContainer: {
        flex: 1,
        alignItems: 'center',
        justifyContent: 'center',
        backgroundColor: COLORS.background,
    },
    loadingText: {
        marginTop: 12,
        fontWeight: '700',
        color: COLORS.primary,
    },
    mapFrame: {
        height: '35%',
        width: '100%',
    },
    map: {
        ...StyleSheet.absoluteFill,
    },
    detailsCard: {
        flex: 1,
        backgroundColor: '#ffffff',
        borderTopLeftRadius: SPACING.borderRadiusXl,
        borderTopRightRadius: SPACING.borderRadiusXl,
        padding: SPACING.gutter,
        marginTop: -20,
        shadowColor: '#000',
        shadowOpacity: 0.1,
        shadowRadius: 10,
        elevation: 4,
    },
    detailsHeader: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: SPACING.stackMd,
    },
    detailsTitle: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineMd,
        fontWeight: '700',
        color: COLORS.primary,
    },
    statusBadge: {
        backgroundColor: COLORS.primaryContainer,
        paddingVertical: 4,
        paddingHorizontal: 12,
        borderRadius: SPACING.borderRadiusLg,
    },
    statusText: {
        color: COLORS.onPrimaryContainer,
        fontSize: 11,
        fontWeight: '800',
    },
    pipelineRow: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        backgroundColor: COLORS.surfaceContainerLow,
        padding: SPACING.stackSm,
        borderRadius: SPACING.borderRadiusLg,
        marginBottom: SPACING.stackLg,
    },
    stepBubbleContainer: {
        alignItems: 'center',
        flex: 1,
    },
    stepBubble: {
        width: 24,
        height: 24,
        borderRadius: 12,
        alignItems: 'center',
        justifyContent: 'center',
        marginBottom: 4,
    },
    stepBubblePassed: {
        backgroundColor: COLORS.secondary,
    },
    stepBubblePending: {
        backgroundColor: COLORS.outlineVariant,
    },
    stepNum: {
        color: '#ffffff',
        fontSize: 10,
        fontWeight: '800',
    },
    stepLabel: {
        fontSize: 9,
        fontWeight: '600',
        color: COLORS.onSurfaceVariant,
        textAlign: 'center',
    },
    sectionTitle: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '700',
        color: COLORS.primary,
        marginBottom: SPACING.stackMd,
    },
    waitingCard: {
        backgroundColor: COLORS.surfaceContainerLow,
        padding: SPACING.stackMd,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        marginBottom: SPACING.stackLg,
    },
    waitingText: {
        fontWeight: '700',
        color: COLORS.outline,
        marginBottom: 4,
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
    },
    waitingSub: {
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        color: COLORS.onSurfaceVariant,
        textAlign: 'center',
        lineHeight: 16,
    },
    responderBox: {
        backgroundColor: COLORS.surfaceContainerLow,
        padding: SPACING.stackMd,
        borderRadius: SPACING.borderRadiusLg,
        marginBottom: SPACING.stackSm,
    },
    resUpper: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: 4,
    },
    resName: {
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        fontWeight: '700',
        color: COLORS.primary,
    },
    resPlate: {
        fontSize: 12,
        fontWeight: '700',
        color: COLORS.outline,
    },
    resStatus: {
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurface,
        marginBottom: 2,
    },
    resEta: {
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurfaceVariant,
        marginBottom: 8,
    },
    callBtn: {
        backgroundColor: COLORS.primaryContainer,
        paddingVertical: 6,
        borderRadius: SPACING.borderRadiusSm,
        alignItems: 'center',
    },
    callBtnText: {
        color: COLORS.onPrimaryContainer,
        fontWeight: '700',
        fontSize: TYPOGRAPHY.fontSize.labelSm,
    },
    closeBtn: {
        marginTop: SPACING.stackLg,
        backgroundColor: COLORS.primary,
        height: SPACING.touchTargetMin,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
    },
    closeBtnText: {
        color: COLORS.onPrimary,
        fontWeight: '700',
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
    },
});
