import React, { useEffect, useState } from 'react';
import {
    StyleSheet,
    Text,
    View,
    TouchableOpacity,
    FlatList,
    ActivityIndicator,
    SafeAreaView,
} from 'react-native';
import { useAuth } from '../../context/AuthContext';
import { emergencyApi } from '../../api/emergencyApi';
import { Emergency } from '../../types';
import { COLORS, SPACING, TYPOGRAPHY } from '../../theme/theme';

export default function HomeScreen({ navigation }: any) {
    const { user, logout } = useAuth();
    const [emergencies, setEmergencies] = useState<Emergency[]>([]);
    const [loading, setLoading] = useState(false);
    const [refreshing, setRefreshing] = useState(false);

    const fetchHistory = async () => {
        try {
            const data = await emergencyApi.getMyEmergencies();
            // Sort newest first
            setEmergencies(data.sort((a, b) => b.id - a.id));
        } catch (e) {
            console.log('Failed to fetch emergency history:', e);
        }
    };

    const loadData = async () => {
        setLoading(true);
        await fetchHistory();
        setLoading(false);
    };

    useEffect(() => {
        loadData();
    }, []);

    const handleRefresh = async () => {
        setRefreshing(true);
        await fetchHistory();
        setRefreshing(false);
    };

    const getStatusStyle = (status: string) => {
        switch (status) {
            case 'REPORTED':
                return { bg: COLORS.surfaceContainerHighest, text: COLORS.primary };
            case 'AI_ASSESSED':
                return { bg: COLORS.tertiaryContainer, text: COLORS.onTertiaryContainer };
            case 'RESPONDER_ASSIGNED':
            case 'EN_ROUTE':
                return { bg: COLORS.primaryContainer, text: COLORS.onPrimaryContainer };
            case 'ARRIVED':
                return { bg: '#cbe6ff', text: '#005cb3' };
            case 'RESOLVED':
                return { bg: '#d4edda', text: COLORS.severity.low };
            default:
                return { bg: COLORS.surfaceContainerLow, text: COLORS.outline };
        }
    };

    const renderHistoryItem = ({ item }: { item: Emergency }) => {
        const statusTheme = getStatusStyle(item.status);
        const dateObj = new Date(item.createdAt);
        const formattedDate = dateObj.toLocaleDateString() + ' ' + dateObj.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

        return (
            <TouchableOpacity
                style={styles.historyCard}
                onPress={() => navigation.navigate('EmergencyDetails', { emergencyId: item.id })}
            >
                <View style={styles.historyHeader}>
                    <Text style={styles.historyType}>{item.emergencyType}</Text>
                    <View style={[styles.statusBadge, { backgroundColor: statusTheme.bg }]}>
                        <Text style={[styles.statusText, { color: statusTheme.text }]}>{item.status}</Text>
                    </View>
                </View>
                <Text style={styles.historyMeta}>Vehicle: {item.vehicleNumber}</Text>
                <Text style={styles.historyTime}>{formattedDate}</Text>
            </TouchableOpacity>
        );
    };

    return (
        <SafeAreaView style={styles.container}>
            {/* Top Header Card */}
            <View style={styles.header}>
                <View>
                    <Text style={styles.welcomeText}>Hello,</Text>
                    <Text style={styles.userName}>{user?.fullName || 'User'}</Text>
                </View>
                <TouchableOpacity style={styles.logoutBtn} onPress={logout}>
                    <Text style={styles.logoutBtnText}>Logout</Text>
                </TouchableOpacity>
            </View>

            <ScrollViewContainer
                loading={loading}
                refreshing={refreshing}
                onRefresh={handleRefresh}
                navigation={navigation}
                emergencies={emergencies}
                renderItem={renderHistoryItem}
            />
        </SafeAreaView>
    );
}

// Separate view structure to help cleaner layouts
function ScrollViewContainer({ loading, refreshing, onRefresh, navigation, emergencies, renderItem }: any) {
    return (
        <FlatList
            data={emergencies}
            keyExtractor={(item) => item.id.toString()}
            renderItem={renderItem}
            refreshing={refreshing}
            onRefresh={onRefresh}
            ListHeaderComponent={
                <View style={{ padding: SPACING.marginPage }}>
                    {/* Giant RED SOS Panic button */}
                    <View style={styles.sosContainer}>
                        <TouchableOpacity
                            style={styles.sosButton}
                            activeOpacity={0.8}
                            onPress={() => navigation.navigate('VehicleIdentification')}
                        >
                            <View style={styles.sosPulseRing}>
                                <Text style={styles.sosButtonBigText}>SOS</Text>
                            </View>
                        </TouchableOpacity>
                        <Text style={styles.sosSubText}>Tap to Report Safety Emergency</Text>
                    </View>

                    {/* Quick Shortcuts */}
                    <View style={styles.shortcutRow}>
                        <TouchableOpacity
                            style={styles.shortcutCard}
                            onPress={() => navigation.navigate('MyVehicles')}
                        >
                            <Text style={styles.shortcutIcon}>🚗</Text>
                            <Text style={styles.shortcutTitle}>My Vehicles</Text>
                        </TouchableOpacity>

                        <TouchableOpacity
                            style={styles.shortcutCard}
                            onPress={() => navigation.navigate('EmergencyContacts')}
                        >
                            <Text style={styles.shortcutIcon}>📞</Text>
                            <Text style={styles.shortcutTitle}>Emergency Contacts</Text>
                        </TouchableOpacity>

                        <TouchableOpacity
                            style={styles.shortcutCard}
                            onPress={() => navigation.navigate('Profile')}
                        >
                            <Text style={styles.shortcutIcon}>👤</Text>
                            <Text style={styles.shortcutTitle}>My Profile</Text>
                        </TouchableOpacity>
                    </View>

                    <Text style={styles.sectionHeader}>Recent Alerts & History</Text>
                    {loading && <ActivityIndicator color={COLORS.primary} size="large" />}
                </View>
            }
            ListEmptyComponent={
                !loading ? (
                    <View style={styles.emptyContainer}>
                        <Text style={styles.emptyText}>No emergency logs recorded yet.</Text>
                    </View>
                ) : null
            }
        />
    );
}

const styles = StyleSheet.create({
    container: {
        flex: 1,
        backgroundColor: COLORS.background,
    },
    header: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        alignItems: 'center',
        paddingHorizontal: SPACING.marginPage,
        paddingVertical: SPACING.stackMd,
        borderBottomWidth: 1,
        borderBottomColor: COLORS.outlineVariant,
        backgroundColor: '#ffffff',
    },
    welcomeText: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurfaceVariant,
    },
    userName: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineMd,
        fontWeight: '700',
        color: COLORS.primary,
    },
    logoutBtn: {
        paddingVertical: 6,
        paddingHorizontal: 12,
        borderRadius: SPACING.borderRadiusLg,
        borderWidth: 1,
        borderColor: COLORS.outlineVariant,
        backgroundColor: COLORS.surfaceContainerLow,
    },
    logoutBtnText: {
        color: COLORS.onSurfaceVariant,
        fontWeight: '600',
        fontSize: TYPOGRAPHY.fontSize.labelSm,
    },
    sosContainer: {
        alignItems: 'center',
        marginVertical: SPACING.stackLg,
    },
    sosButton: {
        width: 160,
        height: 160,
        borderRadius: 80,
        backgroundColor: COLORS.secondary,
        alignItems: 'center',
        justifyContent: 'center',
        shadowColor: COLORS.secondary,
        shadowOffset: { width: 0, height: 10 },
        shadowOpacity: 0.4,
        shadowRadius: 15,
        elevation: 8,
    },
    sosPulseRing: {
        width: 140,
        height: 140,
        borderRadius: 70,
        borderWidth: 2,
        borderColor: '#ffffff',
        alignItems: 'center',
        justifyContent: 'center',
    },
    sosButtonBigText: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.emergencyCallout,
        fontWeight: '900',
        color: '#ffffff',
        letterSpacing: 2,
    },
    sosSubText: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        fontWeight: '700',
        color: COLORS.secondary,
        marginTop: SPACING.stackMd,
        letterSpacing: 0.5,
    },
    shortcutRow: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        marginBottom: SPACING.stackLg,
    },
    shortcutCard: {
        width: '30%',
        backgroundColor: '#ffffff',
        borderRadius: SPACING.borderRadiusLg,
        padding: SPACING.stackSm,
        alignItems: 'center',
        shadowColor: '#000',
        shadowOpacity: 0.05,
        shadowRadius: 5,
        elevation: 1,
    },
    shortcutIcon: {
        fontSize: 28,
        marginBottom: 4,
    },
    shortcutTitle: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        fontWeight: '600',
        color: COLORS.onSurface,
        textAlign: 'center',
    },
    sectionHeader: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '700',
        color: COLORS.primary,
        marginBottom: SPACING.stackSm,
    },
    historyCard: {
        backgroundColor: '#ffffff',
        marginHorizontal: SPACING.marginPage,
        marginBottom: SPACING.stackSm,
        borderRadius: SPACING.borderRadiusLg,
        padding: SPACING.stackMd,
        shadowColor: '#000',
        shadowOpacity: 0.03,
        shadowRadius: 5,
        elevation: 1,
    },
    historyHeader: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: 4,
    },
    historyType: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        fontWeight: '600',
        color: COLORS.primary,
    },
    statusBadge: {
        paddingVertical: 2,
        paddingHorizontal: 8,
        borderRadius: SPACING.borderRadiusSm,
    },
    statusText: {
        fontSize: TYPOGRAPHY.fontSize.labelSm - 2,
        fontWeight: '700',
        textTransform: 'uppercase',
    },
    historyMeta: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurfaceVariant,
        marginBottom: 2,
    },
    historyTime: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        color: COLORS.outline,
    },
    emptyContainer: {
        padding: SPACING.marginPage,
        alignItems: 'center',
    },
    emptyText: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurfaceVariant,
    },
});
