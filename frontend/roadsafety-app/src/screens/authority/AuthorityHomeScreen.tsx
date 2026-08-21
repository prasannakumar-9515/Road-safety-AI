import React, { useEffect, useState } from 'react';
import {
    StyleSheet,
    Text,
    View,
    TouchableOpacity,
    FlatList,
    ActivityIndicator,
    SafeAreaView,
    Alert,
} from 'react-native';
import { useAuth } from '../../context/AuthContext';
import { authorityApi, AuthorityEmergencySummaryResponse } from '../../api/authorityApi';
import { COLORS, SPACING, TYPOGRAPHY } from '../../theme/theme';

export default function AuthorityHomeScreen({ navigation }: any) {
    const { user, logout } = useAuth();
    const [inbox, setInbox] = useState<AuthorityEmergencySummaryResponse[]>([]);
    const [loading, setLoading] = useState(false);
    const [refreshing, setRefreshing] = useState(false);

    const fetchInbox = async () => {
        try {
            const data = await authorityApi.getInbox();
            setInbox(data.sort((a, b) => b.emergencyId - a.emergencyId));
        } catch (e: any) {
            console.log('Failed to fetch authority inbox:', e);
        }
    };

    const loadData = async () => {
        setLoading(true);
        await fetchInbox();
        setLoading(false);
    };

    useEffect(() => {
        loadData();
    }, []);

    const handleRefresh = async () => {
        setRefreshing(true);
        await fetchInbox();
        setRefreshing(false);
    };

    const getSeverityBadge = (level?: string) => {
        switch (level) {
            case 'CRITICAL':
                return { bg: '#ffd6d6', text: COLORS.severity.critical };
            case 'HIGH':
                return { bg: '#ffe5cc', text: COLORS.severity.high };
            case 'MEDIUM':
                return { bg: '#fff2cc', text: '#e69900' };
            default:
                return { bg: '#e2f0d9', text: COLORS.severity.low };
        }
    };

    const renderInboxItem = ({ item }: { item: AuthorityEmergencySummaryResponse }) => {
        const badge = getSeverityBadge(item.severity);
        const dateObj = new Date(item.createdAt);
        const formattedDate = dateObj.toLocaleDateString() + ' ' + dateObj.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

        return (
            <TouchableOpacity
                style={styles.card}
                onPress={() => navigation.navigate('AuthorityEmergencyDetails', { emergencyId: item.emergencyId })}
            >
                <View style={styles.cardHeader}>
                    <Text style={styles.emergencyNum}>Emergency #{item.emergencyId}</Text>
                    <View style={[styles.badge, { backgroundColor: badge.bg }]}>
                        <Text style={[styles.badgeText, { color: badge.text }]}>{item.severity}</Text>
                    </View>
                </View>

                <Text style={styles.typeText}>{item.emergencyType}</Text>
                <Text style={styles.plateText}>Vehicle Plate: {item.vehicleNumber}</Text>
                <Text style={styles.statusText}>
                    Status: <Text style={{ fontWeight: '700', color: COLORS.secondary }}>{item.status}</Text>
                </Text>
                <Text style={styles.timeText}>{formattedDate}</Text>
            </TouchableOpacity>
        );
    };

    return (
        <SafeAreaView style={styles.container}>
            {/* Dark Theme Header */}
            <View style={styles.header}>
                <View>
                    <Text style={styles.roleLabel}>Control Center Authority</Text>
                    <Text style={styles.userName}>{user?.fullName || 'Operator'}</Text>
                </View>
                <View style={styles.headerActions}>
                    <TouchableOpacity style={styles.switchModeBtn} onPress={() => navigation.navigate('ResponderHome')}>
                        <Text style={styles.switchModeBtnText}>Field Response</Text>
                    </TouchableOpacity>
                    <TouchableOpacity style={styles.logoutBtn} onPress={logout}>
                        <Text style={styles.logoutBtnText}>Logout</Text>
                    </TouchableOpacity>
                </View>
            </View>

            <Text style={styles.sectionTitle}>Incoming Emergency Inbox</Text>

            {loading ? (
                <ActivityIndicator color={COLORS.secondary} size="large" style={styles.loader} />
            ) : (
                <FlatList
                    data={inbox}
                    keyExtractor={(item) => item.emergencyId.toString()}
                    renderItem={renderInboxItem}
                    refreshing={refreshing}
                    onRefresh={handleRefresh}
                    contentContainerStyle={styles.listContainer}
                    ListEmptyComponent={
                        <View style={styles.emptyContainer}>
                            <Text style={styles.emptyText}>No active emergencies in queue.</Text>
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
        backgroundColor: '#121212', // Premium dark operational theme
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
        color: '#ff453a', // Red accent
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
    sectionTitle: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineLg,
        fontWeight: '700',
        color: '#ffffff',
        paddingHorizontal: SPACING.marginPage,
        paddingTop: SPACING.stackLg,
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
    emergencyNum: {
        color: '#ffffff',
        fontWeight: '700',
        fontSize: 14,
    },
    badge: {
        paddingVertical: 2,
        paddingHorizontal: 8,
        borderRadius: SPACING.borderRadiusSm,
    },
    badgeText: {
        fontSize: 9,
        fontWeight: '800',
    },
    typeText: {
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '700',
        color: '#ffffff',
        marginBottom: 4,
    },
    plateText: {
        color: '#a9a9b3',
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        marginBottom: 2,
    },
    statusText: {
        color: '#a9a9b3',
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        marginBottom: 8,
    },
    timeText: {
        color: '#7c7c80',
        fontSize: TYPOGRAPHY.fontSize.labelSm,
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
