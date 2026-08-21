import React, { useState } from 'react';
import {
    StyleSheet,
    Text,
    View,
    TouchableOpacity,
    SafeAreaView,
    Alert,
    ActivityIndicator,
    ScrollView,
} from 'react-native';
import { emergencyApi } from '../../../api/emergencyApi';
import { evidenceApi } from '../../../api/evidenceApi';
import { aiAnalysisApi } from '../../../api/aiAnalysisApi';
import { COLORS, SPACING, TYPOGRAPHY } from '../../../theme/theme';

export default function ReviewSubmitScreen({ route, navigation }: any) {
    const {
        vehicleId,
        vehicleNumber,
        vehicleDetails,
        ownerName,
        emergencyType,
        photoUri,
        audioUri,
        latitude,
        longitude,
    } = route.params || {};

    const [submitting, setSubmitting] = useState(false);
    const [loadingText, setLoadingText] = useState('');

    const handleSubmit = async () => {
        setSubmitting(true);
        try {
            // Step 1: Create Emergency
            setLoadingText('Saving emergency incident report...');
            const emergency = await emergencyApi.createEmergency({
                vehicleId: vehicleId || null,
                emergencyType,
                description: `Safety emergency reported for vehicle ${vehicleNumber}. Coordinates locked.`,
                latitude,
                longitude,
            });

            // Step 2: Upload photo evidence if captured
            if (photoUri) {
                setLoadingText('Uploading visual evidence to servers...');
                // Mock capture values check
                const ext = photoUri.split('.').pop() || 'jpg';
                await evidenceApi.uploadEvidence(
                    emergency.id,
                    photoUri,
                    `image/${ext === 'png' ? 'png' : 'jpeg'}`,
                    `evidence_${emergency.id}.jpg`
                ).catch((err) => {
                    console.log('Incident photo upload error:', err);
                    // Don't fail the whole SOS flow for sub-uploads
                });
            }

            // Step 3: Run AI analysis
            setLoadingText('Triggering AI Assessment systems...');
            await aiAnalysisApi.analyzeEmergency(emergency.id).catch((err) => {
                console.log('AI Analysis trigger error:', err);
                // Fallback is handled gracefully by the backend or subsequent retries
            });

            setSubmitting(false);
            Alert.alert('Report Created', 'Road Safety Guardian active assessment dispatched.', [
                {
                    text: 'Proceed',
                    onPress: () => {
                        navigation.navigate('SubmittedConfirmation', {
                            emergencyId: emergency.id,
                            vehicleNumber,
                            emergencyType,
                        });
                    },
                },
            ]);
        } catch (e: any) {
            setSubmitting(false);
            Alert.alert('Submission Failed', e.message || 'Error occurred while saving emergency report.');
        }
    };

    return (
        <SafeAreaView style={styles.container}>
            <ScrollView contentContainerStyle={styles.scrollContainer}>
                <View style={styles.card}>
                    <View style={styles.stepIndicator}>
                        <Text style={styles.stepText}>Step 5 of 5</Text>
                        <View style={styles.progressBar}>
                            <View style={[styles.progressFill, { width: '100%' }]} />
                        </View>
                    </View>

                    <Text style={styles.header}>Review & Submit</Text>
                    <Text style={styles.subHeader}>
                        Verify details before dispatching emergency teams:
                    </Text>

                    {submitting ? (
                        <View style={styles.loadingContainer}>
                            <ActivityIndicator color={COLORS.secondary} size="large" />
                            <Text style={styles.loadingProgress}>{loadingText}</Text>
                        </View>
                    ) : (
                        <View style={styles.detailsContainer}>
                            <View style={styles.detailsGroup}>
                                <Text style={styles.groupHeader}>Vehicle Information</Text>
                                <Text style={styles.groupText}>Plate: {vehicleNumber}</Text>
                                <Text style={styles.groupSubText}>{vehicleDetails}</Text>
                            </View>

                            <View style={styles.detailsGroup}>
                                <Text style={styles.groupHeader}>Incident Assessment</Text>
                                <Text style={[styles.groupText, { color: COLORS.secondary, fontWeight: '700' }]}>
                                    {emergencyType}
                                </Text>
                            </View>

                            <View style={styles.detailsGroup}>
                                <Text style={styles.groupHeader}>GPS Coordinates</Text>
                                <Text style={styles.groupText}>Lat: {latitude?.toFixed(6)}</Text>
                                <Text style={styles.groupText}>Lng: {longitude?.toFixed(6)}</Text>
                            </View>

                            <View style={styles.detailsGroup}>
                                <Text style={styles.groupHeader}>Attached Evidence</Text>
                                <Text style={styles.groupText}>
                                    Photo attachment: {photoUri ? '✓ Yes (Linked)' : '✕ No'}
                                </Text>
                                <Text style={styles.groupText}>
                                    Voice description: {audioUri ? '✓ Yes (Linked)' : '✕ No'}
                                </Text>
                            </View>
                        </View>
                    )}

                    {!submitting && (
                        <View style={styles.footer}>
                            <TouchableOpacity style={styles.btnSos} onPress={handleSubmit}>
                                <Text style={styles.btnSosText}>DISPATCH EMERGENCY SOS</Text>
                            </TouchableOpacity>
                            <TouchableOpacity style={styles.btnBack} onPress={() => navigation.goBack()}>
                                <Text style={styles.btnBackText}>Go Back</Text>
                            </TouchableOpacity>
                        </View>
                    )}
                </View>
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
        flexGrow: 1,
        justifyContent: 'center',
        padding: SPACING.marginPage,
    },
    card: {
        backgroundColor: '#ffffff',
        borderRadius: SPACING.borderRadiusXl,
        padding: SPACING.gutter,
        shadowColor: '#000',
        shadowOpacity: 0.05,
        shadowRadius: 10,
        elevation: 2,
    },
    stepIndicator: {
        marginBottom: SPACING.stackMd,
    },
    stepText: {
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        color: COLORS.onSurfaceVariant,
        fontWeight: '600',
        marginBottom: 4,
    },
    progressBar: {
        height: 6,
        backgroundColor: COLORS.outlineVariant,
        borderRadius: 3,
    },
    progressFill: {
        height: 6,
        backgroundColor: COLORS.secondary,
        borderRadius: 3,
    },
    header: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineMd,
        fontWeight: '700',
        color: COLORS.primary,
        marginBottom: 4,
        textAlign: 'center',
    },
    subHeader: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurfaceVariant,
        textAlign: 'center',
        marginBottom: SPACING.stackLg,
        lineHeight: 18,
    },
    detailsContainer: {
        marginBottom: SPACING.stackLg,
    },
    detailsGroup: {
        backgroundColor: COLORS.surfaceContainerLow,
        padding: SPACING.stackMd,
        borderRadius: SPACING.borderRadiusLg,
        marginBottom: SPACING.stackSm,
    },
    groupHeader: {
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        fontWeight: '700',
        color: COLORS.onSurfaceVariant,
        textTransform: 'uppercase',
        marginBottom: 4,
    },
    groupText: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        fontWeight: '600',
        color: COLORS.primary,
    },
    groupSubText: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        color: COLORS.onSurfaceVariant,
        marginTop: 2,
    },
    loadingContainer: {
        height: 180,
        alignItems: 'center',
        justifyContent: 'center',
    },
    loadingProgress: {
        marginTop: 12,
        fontWeight: '600',
        color: COLORS.onSurfaceVariant,
        textAlign: 'center',
    },
    footer: {
        marginTop: 10,
    },
    btnSos: {
        height: 52,
        backgroundColor: COLORS.secondary,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
        shadowColor: COLORS.secondary,
        shadowOpacity: 0.3,
        shadowRadius: 8,
        elevation: 4,
        marginBottom: SPACING.stackSm,
    },
    btnSosText: {
        color: '#ffffff',
        fontWeight: '900',
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        letterSpacing: 1,
    },
    btnBack: {
        alignItems: 'center',
        paddingVertical: 4,
    },
    btnBackText: {
        color: COLORS.onSurfaceVariant,
        fontWeight: '600',
    },
});
