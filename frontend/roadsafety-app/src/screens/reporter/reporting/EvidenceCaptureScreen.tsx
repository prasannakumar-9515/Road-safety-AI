import React, { useState } from 'react';
import {
    StyleSheet,
    Text,
    View,
    TouchableOpacity,
    SafeAreaView,
    Alert,
    Image,
    ActivityIndicator,
} from 'react-native';
import { COLORS, SPACING, TYPOGRAPHY } from '../../../theme/theme';

export default function EvidenceCaptureScreen({ route, navigation }: any) {
    const { vehicleId, vehicleNumber, vehicleDetails, ownerName, emergencyType } = route.params || {
        vehicleId: 0,
        vehicleNumber: 'SAMPLE-123',
        vehicleDetails: 'Standard Car',
        ownerName: 'Driver',
        emergencyType: 'Collision',
    };

    const [photoUri, setPhotoUri] = useState<string | null>(null);
    const [audioUri, setAudioUri] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);

    const simulatePhotoCapture = () => {
        setLoading(true);
        setTimeout(() => {
            // Set a mock local URI for the captured device image
            setPhotoUri('https://images.unsplash.com/photo-1594902908101-41488819a6ad?w=800');
            setLoading(false);
            Alert.alert('Evidence Captured', 'Photo evidence stored in buffer.');
        }, 800);
    };

    const simulateAudioRecord = () => {
        setLoading(true);
        setTimeout(() => {
            // Set a mock voice memo recording path
            setAudioUri('assets/recordings/memo_0820.aac');
            setLoading(false);
            Alert.alert('Voice Memo Saved', 'Crash description recording saved.');
        }, 800);
    };

    const handleNext = () => {
        navigation.navigate('GpsLocationConfirmation', {
            vehicleId,
            vehicleNumber,
            vehicleDetails,
            ownerName,
            emergencyType,
            photoUri,
            audioUri,
        });
    };

    return (
        <SafeAreaView style={styles.container}>
            <View style={styles.card}>
                <View style={styles.stepIndicator}>
                    <Text style={styles.stepText}>Step 3 of 5</Text>
                    <View style={styles.progressBar}>
                        <View style={[styles.progressFill, { width: '60%' }]} />
                    </View>
                </View>

                <Text style={styles.header}>Capture Evidence</Text>
                <Text style={styles.subHeader}>
                    Submit visual or voice evidence so AI algorithms can evaluate damage severity and dispatch constraints.
                </Text>

                {loading ? (
                    <ActivityIndicator color={COLORS.primary} size="large" style={styles.loader} />
                ) : (
                    <View style={styles.mediaContainer}>
                        {photoUri ? (
                            <View style={styles.previewBox}>
                                <Image source={{ uri: photoUri }} style={styles.previewImage} />
                                <TouchableOpacity style={styles.removeBtn} onPress={() => setPhotoUri(null)}>
                                    <Text style={styles.removeBtnText}>✕ Remove</Text>
                                </TouchableOpacity>
                            </View>
                        ) : (
                            <TouchableOpacity style={styles.captureBox} onPress={simulatePhotoCapture}>
                                <Text style={styles.mediaIcon}>📸</Text>
                                <Text style={styles.mediaTitle}>Capture Incident Photo</Text>
                                <Text style={styles.mediaDesc}>Supports vehicle damage assessment</Text>
                            </TouchableOpacity>
                        )}

                        {audioUri ? (
                            <View style={styles.previewAudioBox}>
                                <Text style={styles.audioIcon}>🎙️</Text>
                                <Text style={styles.audioTitle}>Voice Recording Logged</Text>
                                <TouchableOpacity style={styles.removeBtn} onPress={() => setAudioUri(null)}>
                                    <Text style={styles.removeBtnText}>✕ Remove</Text>
                                </TouchableOpacity>
                            </View>
                        ) : (
                            <TouchableOpacity style={styles.captureBox} onPress={simulateAudioRecord}>
                                <Text style={styles.mediaIcon}>🎤</Text>
                                <Text style={styles.mediaTitle}>Record Voice Memo</Text>
                                <Text style={styles.mediaDesc}>Explain context or describe injuries</Text>
                            </TouchableOpacity>
                        )}
                    </View>
                )}

                <View style={styles.footer}>
                    <TouchableOpacity style={styles.btnPrimary} onPress={handleNext}>
                        <Text style={styles.btnPrimaryText}>Continue to Location</Text>
                    </TouchableOpacity>
                    <TouchableOpacity style={styles.btnBack} onPress={() => navigation.goBack()}>
                        <Text style={styles.btnBackText}>Go Back</Text>
                    </TouchableOpacity>
                </View>
            </View>
        </SafeAreaView>
    );
}

const styles = StyleSheet.create({
    container: {
        flex: 1,
        backgroundColor: COLORS.background,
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
    mediaContainer: {
        marginBottom: SPACING.stackLg,
    },
    captureBox: {
        borderWidth: 2,
        borderStyle: 'dashed',
        borderColor: COLORS.outlineVariant,
        borderRadius: SPACING.borderRadiusLg,
        padding: SPACING.stackMd,
        alignItems: 'center',
        marginBottom: SPACING.stackMd,
        backgroundColor: COLORS.surfaceContainerLow,
    },
    mediaIcon: {
        fontSize: 32,
        marginBottom: 6,
    },
    mediaTitle: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '700',
        color: COLORS.primary,
    },
    mediaDesc: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        color: COLORS.onSurfaceVariant,
        marginTop: 2,
    },
    previewBox: {
        borderWidth: 1,
        borderColor: COLORS.outlineVariant,
        borderRadius: SPACING.borderRadiusLg,
        overflow: 'hidden',
        marginBottom: SPACING.stackMd,
        alignItems: 'center',
        backgroundColor: COLORS.surfaceContainerLow,
    },
    previewImage: {
        width: '100%',
        height: 140,
    },
    previewAudioBox: {
        borderWidth: 1,
        borderColor: COLORS.outlineVariant,
        borderRadius: SPACING.borderRadiusLg,
        padding: SPACING.stackMd,
        marginBottom: SPACING.stackMd,
        flexDirection: 'row',
        alignItems: 'center',
        justifyContent: 'space-between',
        backgroundColor: COLORS.surfaceContainerLow,
    },
    audioIcon: {
        fontSize: 24,
    },
    audioTitle: {
        fontWeight: '700',
        color: COLORS.primary,
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
    },
    removeBtn: {
        paddingVertical: 6,
        paddingHorizontal: 12,
        backgroundColor: COLORS.surfaceVariant,
        borderRadius: SPACING.borderRadiusSm,
        margin: 8,
    },
    removeBtnText: {
        color: COLORS.error,
        fontWeight: '600',
        fontSize: TYPOGRAPHY.fontSize.labelSm,
    },
    loader: {
        height: 180,
    },
    footer: {
        marginTop: 10,
    },
    btnPrimary: {
        height: SPACING.touchTargetMin,
        backgroundColor: COLORS.secondary,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
        marginBottom: SPACING.stackSm,
    },
    btnPrimaryText: {
        color: '#ffffff',
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        fontWeight: '700',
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
