import React, { useEffect, useState } from 'react';
import {
    StyleSheet,
    Text,
    View,
    TouchableOpacity,
    SafeAreaView,
    ActivityIndicator,
    ScrollView,
    Alert,
} from 'react-native';
import { aiAnalysisApi, AiAnalysisResponse } from '../../../api/aiAnalysisApi';
import { notificationApi } from '../../../api/notificationApi';
import { COLORS, SPACING, TYPOGRAPHY } from '../../../theme/theme';

export default function SubmittedConfirmationScreen({ route, navigation }: any) {
    const { emergencyId, vehicleNumber, emergencyType } = route.params || {
        emergencyId: 1,
        vehicleNumber: 'KA03HA1234',
        emergencyType: 'Collision',
    };

    const [loading, setLoading] = useState(true);
    const [analysis, setAnalysis] = useState<AiAnalysisResponse | null>(null);
    const [notifying, setNotifying] = useState(false);
    const [notifiedCount, setNotifiedCount] = useState<number | null>(null);

    const fetchAiReport = async () => {
        try {
            const data = await aiAnalysisApi.getLatestAnalysis(emergencyId);
            setAnalysis(data);
        } catch (e) {
            console.log('AI Analysis polling error:', e);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        // Poll or fetch the AI Analysis. In real environments wait 3 seconds to represent processing latency.
        const timer = setTimeout(() => {
            fetchAiReport();
        }, 3000);

        return () => clearTimeout(timer);
    }, []);

    const handleNotifyNearbyServices = async () => {
        setNotifying(true);
        try {
            const res = await notificationApi.sendEmergencyNotifications(emergencyId);
            setNotifiedCount(res.sentCount);
            Alert.alert('Alerts Sent', `Emergency alerts successfully broadcast to ${res.sentCount} dispatch units and emergency contacts.`);
        } catch (e: any) {
            Alert.alert('Notification Error', e.message || 'Failed to dispatch alerts.');
        } finally {
            setNotifying(false);
        }
    };

    const getSeverityColor = (sev?: string) => {
        switch (sev) {
            case 'CRITICAL':
                return COLORS.severity.critical;
            case 'HIGH':
                return COLORS.severity.high;
            case 'MEDIUM':
                return '#e69900';
            default:
                return COLORS.severity.low;
        }
    };

    return (
        <SafeAreaView style={styles.container}>
            <ScrollView contentContainerStyle={styles.scrollContainer}>
                {/* Submission Confirmation Indicator */}
                <View style={styles.heroBox}>
                    <Text style={styles.heroIcon}>🚨</Text>
                    <Text style={styles.heroText}>SOS DISPATCHED</Text>
                    <Text style={styles.heroSubText}>Emergency ID: #{emergencyId}</Text>
                </View>

                {loading ? (
                    <View style={styles.card}>
                        <ActivityIndicator color={COLORS.primary} size="large" />
                        <Text style={styles.statusLoaderText}>AI System Analyzing Evidence & Damage...</Text>
                        <Text style={styles.statusLoaderSub}>Estimating triage priority & medical dispatch needs...</Text>
                    </View>
                ) : (
                    <View style={styles.card}>
                        <Text style={styles.header}>AI Diagnostic Analysis</Text>

                        {analysis?.incidentDetected ? (
                            <View style={styles.analysisResults}>
                                <View style={styles.severityRow}>
                                    <Text style={styles.fieldLabel}>Triage Severity Score</Text>
                                    <View
                                        style={[
                                            styles.severityBadge,
                                            { backgroundColor: getSeverityColor(analysis.severity) + '1c' },
                                        ]}
                                    >
                                        <Text style={[styles.severityText, { color: getSeverityColor(analysis.severity) }]}>
                                            {analysis.severity} ({analysis.severityScore?.toFixed(1) || '0.0'})
                                        </Text>
                                    </View>
                                </View>

                                <View style={styles.infoBox}>
                                    <Text style={styles.infoLabel}>AI Summary Details</Text>
                                    <Text style={styles.infoBody}>{analysis.aiSummary}</Text>
                                </View>

                                {analysis.recommendedAction && (
                                    <View style={[styles.infoBox, styles.actionBox]}>
                                        <Text style={[styles.infoLabel, { color: COLORS.secondary }]}>
                                            Recommended Victim Action
                                        </Text>
                                        <Text style={styles.infoBody}>{analysis.recommendedAction}</Text>
                                    </View>
                                )}

                                <View style={styles.metricsGrid}>
                                    <View style={styles.metricCell}>
                                        <Text style={styles.metricLabel}>Vehicles</Text>
                                        <Text style={styles.metricValue}>{analysis.vehicleCount}</Text>
                                    </View>
                                    <View style={styles.metricCell}>
                                        <Text style={styles.metricLabel}>Injury Risk</Text>
                                        <Text style={styles.metricValue}>{analysis.possibleInjury ? 'YES' : 'NO'}</Text>
                                    </View>
                                    <View style={styles.metricCell}>
                                        <Text style={styles.metricLabel}>Fire / Smoke</Text>
                                        <Text style={styles.metricValue}>
                                            {analysis.fireDetected || analysis.smokeDetected ? 'YES' : 'NO'}
                                        </Text>
                                    </View>
                                </View>
                            </View>
                        ) : (
                            <View style={styles.noIncidentBox}>
                                <Text style={styles.noIncidentText}>AI Analysis parsed. Verification completed.</Text>
                                <Text style={styles.noIncidentSub}>No critical hazards flagged.</Text>
                            </View>
                        )}

                        {/* Notification dispatch CTA */}
                        {notifiedCount === null ? (
                            <TouchableOpacity
                                style={styles.notifyBtn}
                                onPress={handleNotifyNearbyServices}
                                disabled={notifying}
                            >
                                {notifying ? (
                                    <ActivityIndicator color={COLORS.onPrimary} size="small" />
                                ) : (
                                    <Text style={styles.notifyBtnText}>Notify Control Room & Contacts</Text>
                                )}
                            </TouchableOpacity>
                        ) : (
                            <View style={styles.alertSuccessBox}>
                                <Text style={styles.alertSuccessText}>
                                    ✔ {notifiedCount} Rescue dispatch teams & primary contacts notified!
                                </Text>
                            </View>
                        )}

                        <TouchableOpacity
                            style={styles.trackBtn}
                            onPress={() =>
                                navigation.navigate('EmergencyDetails', { emergencyId })
                            }
                        >
                            <Text style={styles.trackBtnText}>Track Emergency Dispatch</Text>
                        </TouchableOpacity>
                    </View>
                )}
            </ScrollView>
        </SafeAreaView>
    );
}

const styles = StyleSheet.create({
    container: {
        flex: 1,
        backgroundColor: COLORS.background,
    },
    scrollContainer: {
        padding: SPACING.marginPage,
        justifyContent: 'center',
        flexGrow: 1,
    },
    heroBox: {
        alignItems: 'center',
        marginBottom: SPACING.stackLg,
    },
    heroIcon: {
        fontSize: 54,
    },
    heroText: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineLg,
        fontWeight: '900',
        color: COLORS.secondary,
        letterSpacing: 1,
        marginTop: 4,
    },
    heroSubText: {
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurfaceVariant,
        fontWeight: '700',
        marginTop: 2,
    },
    card: {
        backgroundColor: '#ffffff',
        borderRadius: SPACING.borderRadiusXl,
        padding: SPACING.gutter,
        shadowColor: '#000',
        shadowOpacity: 0.05,
        shadowRadius: 10,
        elevation: 2,
        alignItems: 'stretch',
    },
    statusLoaderText: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '700',
        color: COLORS.primary,
        marginTop: 16,
        textAlign: 'center',
    },
    statusLoaderSub: {
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurfaceVariant,
        textAlign: 'center',
        marginTop: 4,
    },
    header: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineMd,
        fontWeight: '700',
        color: COLORS.primary,
        textAlign: 'center',
        marginBottom: SPACING.stackMd,
    },
    analysisResults: {
        marginBottom: SPACING.stackLg,
    },
    severityRow: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        alignItems: 'center',
        paddingBottom: 8,
        borderBottomWidth: 1,
        borderBottomColor: COLORS.outlineVariant,
        marginBottom: SPACING.stackMd,
    },
    fieldLabel: {
        fontWeight: '700',
        color: COLORS.primary,
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
    },
    severityBadge: {
        paddingVertical: 4,
        paddingHorizontal: 12,
        borderRadius: SPACING.borderRadiusLg,
    },
    severityText: {
        fontWeight: '900',
        fontSize: 12,
        textTransform: 'uppercase',
    },
    infoBox: {
        backgroundColor: COLORS.surfaceContainerLow,
        padding: SPACING.stackMd,
        borderRadius: SPACING.borderRadiusLg,
        marginBottom: SPACING.stackMd,
    },
    actionBox: {
        borderLeftWidth: 4,
        borderLeftColor: COLORS.secondary,
    },
    infoLabel: {
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        fontWeight: '700',
        color: COLORS.primary,
        marginBottom: 4,
    },
    infoBody: {
        color: COLORS.onSurface,
        lineHeight: 18,
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
    },
    metricsGrid: {
        flexDirection: 'row',
        justifyContent: 'space-between',
    },
    metricCell: {
        flex: 1,
        backgroundColor: COLORS.surfaceContainerLow,
        marginHorizontal: 3,
        padding: SPACING.stackSm,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
    },
    metricLabel: {
        fontSize: 10,
        fontWeight: '700',
        color: COLORS.onSurfaceVariant,
        marginBottom: 4,
    },
    metricValue: {
        fontSize: 16,
        fontWeight: '800',
        color: COLORS.primary,
    },
    notifyBtn: {
        backgroundColor: COLORS.primary,
        height: SPACING.touchTargetMin,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
        marginBottom: SPACING.stackSm,
    },
    notifyBtnText: {
        color: COLORS.onPrimary,
        fontWeight: '700',
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
    },
    trackBtn: {
        borderWidth: 2,
        borderColor: COLORS.secondary,
        height: SPACING.touchTargetMin,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
    },
    trackBtnText: {
        color: COLORS.secondary,
        fontWeight: '800',
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
    },
    alertSuccessBox: {
        backgroundColor: '#d4edda',
        padding: SPACING.stackMd,
        borderRadius: SPACING.borderRadiusLg,
        marginBottom: SPACING.stackSm,
    },
    alertSuccessText: {
        color: '#155724',
        textAlign: 'center',
        fontWeight: '700',
        fontSize: 12,
    },
    noIncidentBox: {
        backgroundColor: COLORS.surfaceContainerLow,
        padding: SPACING.stackMd,
        borderRadius: SPACING.borderRadiusLg,
        marginBottom: SPACING.stackLg,
    },
    noIncidentText: {
        fontWeight: '700',
        color: COLORS.primary,
    },
    noIncidentSub: {
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        color: COLORS.onSurfaceVariant,
    },
});
