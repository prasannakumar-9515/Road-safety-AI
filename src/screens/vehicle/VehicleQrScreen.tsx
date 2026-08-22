import React from 'react';
import { StyleSheet, Text, View, TouchableOpacity, SafeAreaView } from 'react-native';
import QRCode from 'react-native-qrcode-svg';
import { COLORS, SPACING, TYPOGRAPHY } from '../../theme/theme';

export default function VehicleQrScreen({ route, navigation }: any) {
    const { vehicleNumber, vehicleDetails } = route.params || {
        vehicleNumber: 'SAMPLE-123',
        vehicleDetails: 'Standard Car',
    };

    // QR Content is serialized. In emergency, authorities/reporters scan this to parse details.
    const qrValue = JSON.stringify({
        vehicleNumber,
        source: 'RoadSafetyGuardianApp',
    });

    return (
        <SafeAreaView style={styles.container}>
            <View style={styles.card}>
                <Text style={styles.header}>Vehicle QR Code</Text>
                <Text style={styles.subHeader}>
                    Display this QR code on your windshield. First responders can scan it to instantly assess your profile and emergency details.
                </Text>

                <View style={styles.qrContainer}>
                    {/* Fallback to simple SVG QR */}
                    <QRCode
                        value={qrValue}
                        size={220}
                        color={COLORS.primary}
                        backgroundColor="#ffffff"
                    />
                </View>

                <View style={styles.detailsBox}>
                    <Text style={styles.label}>Plate Number</Text>
                    <Text style={styles.plate}>{vehicleNumber}</Text>
                    <Text style={styles.desc}>{vehicleDetails}</Text>
                </View>

                <TouchableOpacity style={styles.backBtn} onPress={() => navigation.goBack()}>
                    <Text style={styles.backBtnText}>Close</Text>
                </TouchableOpacity>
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
        alignItems: 'center',
        shadowColor: '#000',
        shadowOpacity: 0.08,
        shadowRadius: 15,
        elevation: 4,
    },
    header: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineMd,
        fontWeight: '700',
        color: COLORS.primary,
        marginBottom: 8,
    },
    subHeader: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurfaceVariant,
        textAlign: 'center',
        marginBottom: SPACING.stackLg,
        lineHeight: 18,
    },
    qrContainer: {
        padding: SPACING.stackMd,
        borderWidth: 2,
        borderColor: COLORS.primary,
        borderRadius: SPACING.borderRadiusLg,
        backgroundColor: '#ffffff',
        shadowColor: '#000',
        shadowOpacity: 0.05,
        shadowRadius: 10,
        elevation: 2,
        marginBottom: SPACING.stackLg,
    },
    detailsBox: {
        alignItems: 'center',
        backgroundColor: COLORS.surfaceContainerLow,
        width: '100%',
        padding: SPACING.stackMd,
        borderRadius: SPACING.borderRadiusLg,
        marginBottom: SPACING.stackLg,
    },
    label: {
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        color: COLORS.onSurfaceVariant,
        fontWeight: '600',
        textTransform: 'uppercase',
    },
    plate: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineLg,
        fontWeight: '800',
        color: COLORS.primary,
        marginVertical: 4,
    },
    desc: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        color: COLORS.onSurface,
    },
    backBtn: {
        backgroundColor: COLORS.primary,
        height: SPACING.touchTargetMin,
        width: '100%',
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
    },
    backBtnText: {
        color: COLORS.onPrimary,
        fontWeight: '700',
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
    },
});
