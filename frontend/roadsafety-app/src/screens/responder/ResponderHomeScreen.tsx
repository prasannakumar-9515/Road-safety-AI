import React, { useEffect, useState, useRef } from 'react';
import {
    StyleSheet,
    Text,
    View,
    TouchableOpacity,
    FlatList,
    ActivityIndicator,
    SafeAreaView,
    Alert,
    Switch,
} from 'react-native';
import * as Location from 'expo-location';
import { useAuth } from '../../context/AuthContext';
import { responderApi } from '../../api/responderApi';
import { RescueResponse } from '../../types';
import { COLORS, SPACING, TYPOGRAPHY } from '../../theme/theme';

export default function ResponderHomeScreen({ navigation }: any) {
    const { user, logout } = useAuth();
    const [tasks, setTasks] = useState<RescueResponse[]>([]);
    const [loading, setLoading] = useState(false);
    const [isBroadcasting, setIsBroadcasting] = useState(false);
    const broadcastIntervalRef = useRef<any>(null);

    const fetchTasks = async () => {
        try {
            const data = await responderApi.getAssignedResponses();
            setTasks(data);
        } catch (e: any) {
            console.log('Failed to fetch assigned responder responses:', e);
        }
    };

    const loadData = async () => {
        setLoading(true);
        await fetchTasks();
        setLoading(false);
    };

    useEffect(() => {
        loadData();
        return () => {
            stopBroadcasting();
        };
    }, []);

    const startBroadcasting = async () => {
        let { status } = await Location.requestForegroundPermissionsAsync();
        if (status !== 'granted') {
            Alert.alert('Permission Denied', 'Location permissions are required to broadcast route tracking.');
            setIsBroadcasting(false);
            return;
        }

        setIsBroadcasting(true);
        // Broadcast coordinates every 6 seconds to the server and WebSocket subscribers
        broadcastIntervalRef.current = setInterval(async () => {
            try {
                let loc = await Location.getCurrentPositionAsync({ accuracy: Location.Accuracy.Balanced });
                // Send updates for all active en-route tasks
                const activeTasks = tasks.filter((t) => t.status === 'EN_ROUTE');
                for (const task of activeTasks) {
                    await responderApi.updateLocation(task.responseId, {
                        latitude: loc.coords.latitude,
                        longitude: loc.coords.longitude,
                    });
                }
            } catch (err) {
                console.log('GPS broadcast signal error:', err);
            }
        }, 6000);
    };

    const stopBroadcasting = () => {
        if (broadcastIntervalRef.current) {
            clearInterval(broadcastIntervalRef.current);
            broadcastIntervalRef.current = null;
        }
        setIsBroadcasting(false);
    };

    const handleToggleBroadcast = (value: boolean) => {
        if (value) {
            startBroadcasting();
        } else {
            stopBroadcasting();
        }
    };

    const handleUpdateStatus = async (responseId: number, nextStatus: 'EN_ROUTE' | 'ARRIVED' | 'RESOLVED') => {
        try {
            if (nextStatus === 'EN_ROUTE') {
                // Prompt for ETA
                Alert.prompt(
                    'Set ETA',
                    'Enter estimated minutes until survival spot arrival:',
                    [
                        {
                            text: 'Cancel',
                            style: 'cancel',
                        },
                        {
                            text: 'Set ETA',
                            onPress: async (text?: string) => {
                                const eta = parseInt(text || '10', 10);
                                await responderApi.updateStatus(responseId, nextStatus, eta);
                                Alert.alert('Status Updated', 'Unit is now en-route.');
                                fetchTasks();
                            },
                        },
                    ],
                    'plain-text',
                    '10'
                );
            } else {
                await responderApi.updateStatus(responseId, nextStatus);
                Alert.alert('Status Saved', `Response flagged as ${nextStatus.replace('_', ' ')}.`);
                fetchTasks();
            }
        } catch (e: any) {
            Alert.alert('Update Failed', e.message || 'Error saving task status.');
        }
    };

    const renderTaskCard = ({ item }: { item: RescueResponse }) => {
        return (
            <View style={styles.card}>
                <View style={styles.cardHeader}>
                    <Text style={styles.taskTitle}>Rescue Ticket #{item.responseId}</Text>
                    <View style={styles.statusBadge}>
                        <Text style={styles.statusText}>{item.status}</Text>
                    </View>
                </View>

                <Text style={styles.detailText}>Incident ID: #{item.emergencyId}</Text>
                <Text style={styles.detailText}>License Plate: {item.vehicleNumber || 'Unknown'}</Text>
                {item.etaMinutes && (
                    <Text style={styles.detailText}>Current ETA: {item.etaMinutes} mins</Text>
                )}

                <View style={styles.actionGrid}>
                    {item.status === 'ACCEPTED' && (
                        <TouchableOpacity
                            style={[styles.actionBtn, styles.routeBtn]}
                            onPress={() => handleUpdateStatus(item.responseId, 'EN_ROUTE')}
                        >
                            <Text style={styles.actionBtnText}>Start En-Route</Text>
                        </TouchableOpacity>
                    )}

                    {item.status === 'EN_ROUTE' && (
                        <TouchableOpacity
                            style={[styles.actionBtn, styles.arriveBtn]}
                            onPress={() => handleUpdateStatus(item.responseId, 'ARRIVED')}
                        >
                            <Text style={styles.actionBtnText}>Arrive at Spot</Text>
                        </TouchableOpacity>
                    )}

                    {item.status === 'ARRIVED' && (
                        <TouchableOpacity
                            style={[styles.actionBtn, styles.resolveBtn]}
                            onPress={() => handleUpdateStatus(item.responseId, 'RESOLVED')}
                        >
                            <Text style={styles.actionBtnText}>Resolve Emergency</Text>
                        </TouchableOpacity>
                    )}
                </View>
            </View>
        );
    };

    return (
        <SafeAreaView style={styles.container}>
            <View style={styles.header}>
                <View>
                    <Text style={styles.roleLabel}>Survival Response Unit</Text>
                    <Text style={styles.userName}>{user?.fullName || 'Rescue Officer'}</Text>
                </View>
                <View style={styles.headerActions}>
                    {user?.experience === 'AUTHORITY' && (
                        <TouchableOpacity style={styles.switchModeBtn} onPress={() => navigation.navigate('AuthorityHome')}>
                            <Text style={styles.switchModeBtnText}>Dispatch</Text>
                        </TouchableOpacity>
                    )}
                    <TouchableOpacity style={styles.logoutBtn} onPress={logout}>
                        <Text style={styles.logoutBtnText}>Logout</Text>
                    </TouchableOpacity>
                </View>
            </View>

            <View style={styles.broadcastBox}>
                <View style={{ flex: 1 }}>
                    <Text style={styles.broadcastTitle}>GPS Beacon Broadcast</Text>
                    <Text style={styles.broadcastSub}>Code Red live route tracking to victims & control room</Text>
                </View>
                <Switch
                    value={isBroadcasting}
                    onValueChange={handleToggleBroadcast}
                    trackColor={{ false: '#3a3a3c', true: '#30d158' }}
                />
            </View>

            <Text style={styles.sectionTitle}>Assigned Deployments</Text>

            {loading ? (
                <ActivityIndicator color="#ff9f0a" size="large" style={styles.loader} />
            ) : (
                <FlatList
                    data={tasks}
                    keyExtractor={(item) => item.responseId.toString()}
                    renderItem={renderTaskCard}
                    contentContainerStyle={styles.listContainer}
                    ListEmptyComponent={
                        <View style={styles.emptyContainer}>
                            <Text style={styles.emptyText}>No emergency response tasks assigned.</Text>
                        </View>
                    }
                />
            )}
        </SafeAreaView>
    );
}

const styles = StyleSheet.create({
    container: {
        flex: 1,
        backgroundColor: '#121212',
    },
    header: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        alignItems: 'center',
        padding: SPACING.marginPage,
        backgroundColor: '#1c1c1e',
        borderBottomWidth: 1,
        borderBottomColor: '#2c2c2e',
    },
    roleLabel: {
        color: '#ff9f0a', // Orange operational accent
        fontSize: 10,
        fontWeight: '800',
        textTransform: 'uppercase',
        letterSpacing: 1,
    },
    userName: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '700',
        color: '#ffffff',
    },
    headerActions: {
        flexDirection: 'row',
        alignItems: 'center',
    },
    switchModeBtn: {
        paddingVertical: 6,
        paddingHorizontal: 12,
        borderRadius: SPACING.borderRadiusSm,
        backgroundColor: COLORS.primary,
        marginRight: 8,
    },
    switchModeBtnText: {
        color: COLORS.onPrimary,
        fontWeight: '700',
        fontSize: TYPOGRAPHY.fontSize.labelSm,
    },
    logoutBtn: {
        paddingVertical: 6,
        paddingHorizontal: 12,
        borderRadius: SPACING.borderRadiusSm,
        borderWidth: 1,
        borderColor: '#3a3a3c',
        backgroundColor: '#2c2c2e',
    },
    logoutBtnText: {
        color: '#eaeaea',
        fontWeight: '600',
        fontSize: TYPOGRAPHY.fontSize.labelSm,
    },
    broadcastBox: {
        flexDirection: 'row',
        alignItems: 'center',
        backgroundColor: '#1c1c1e',
        margin: SPACING.marginPage,
        padding: SPACING.stackMd,
        borderRadius: SPACING.borderRadiusLg,
        borderWidth: 1,
        borderColor: '#ff9f0a',
    },
    broadcastTitle: {
        color: '#ffffff',
        fontWeight: '700',
        fontSize: 14,
    },
    broadcastSub: {
        color: '#a9a9b3',
        fontSize: 10,
        marginTop: 2,
        paddingRight: 8,
    },
    sectionTitle: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineLg,
        fontWeight: '700',
        color: '#ffffff',
        paddingHorizontal: SPACING.marginPage,
        paddingBottom: SPACING.stackSm,
    },
    listContainer: {
        paddingHorizontal: SPACING.marginPage,
    },
    loader: {
        marginTop: 40,
    },
    card: {
        backgroundColor: '#1c1c1e',
        borderRadius: SPACING.borderRadiusLg,
        padding: SPACING.stackMd,
        marginBottom: SPACING.stackMd,
        borderColor: '#2c2c2e',
        borderWidth: 1,
    },
    cardHeader: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: 8,
    },
    taskTitle: {
        color: '#ffffff',
        fontWeight: '700',
        fontSize: 14,
    },
    statusBadge: {
        backgroundColor: '#2c2c2e',
        paddingVertical: 2,
        paddingHorizontal: 8,
        borderRadius: SPACING.borderRadiusSm,
        borderColor: '#ff9f0a',
        borderWidth: 1,
    },
    statusText: {
        fontSize: 9,
        fontWeight: '800',
        color: '#ff9f0a',
    },
    detailText: {
        color: '#eaeaea',
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        marginBottom: 4,
    },
    actionGrid: {
        marginTop: SPACING.stackMd,
    },
    actionBtn: {
        height: 40,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
    },
    routeBtn: {
        backgroundColor: '#007aff',
    },
    arriveBtn: {
        backgroundColor: '#ff9f0a',
    },
    resolveBtn: {
        backgroundColor: '#30d158',
    },
    actionBtnText: {
        color: '#ffffff',
        fontWeight: '700',
        fontSize: 13,
    },
    emptyContainer: {
        paddingVertical: 50,
        alignItems: 'center',
    },
    emptyText: {
        color: '#a9a9b3',
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
    },
});
