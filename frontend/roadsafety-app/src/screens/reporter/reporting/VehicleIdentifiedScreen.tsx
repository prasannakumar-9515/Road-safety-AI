import React from 'react';
import { StyleSheet, Text, View, TouchableOpacity, SafeAreaView } from 'react-native';
import { COLORS, SPACING, TYPOGRAPHY } from '../../../theme/theme';

export default function VehicleIdentifiedScreen({ route, navigation }: any) {
    const { vehicleId, vehicleNumber, vehicleDetails, ownerName } = route.params || {
        vehicleId: 0,
        vehicleNumber: 'KA03HA1234',
        vehicleDetails: 'Car Model (CAR)',
        ownerName: 'Driver',
    };

    const handleConfirm = () => {
        navigation.navigate('IncidentTypeSelection', {
            vehicleId,
            vehicleNumber,
            vehicleDetails,
            ownerName,
        });
    };

    return (
        <SafeAreaView style={styles.container}>
            <View style={styles.card}>

                <Text style={styles.header}>Vehicle Identified</Text>
                <Text style={styles.subHeader}>
                    Successfully scanned or matched vehicle profile record:
                </Text>

                {/* License Plate Graphic Box */}
                <View style={styles.plateCard}>
                    <View style={styles.plateBorder}>
                        <View style={styles.indBox}>
                            <Text style={styles.indText}>IND</Text>
                            <Text style={styles.flagSymbol}>🇮🇳</Text>
                        </View>
                        <View style={styles.plateNumberBox}>
                            <Text style={styles.plateNumberText}>{vehicleNumber}</Text>
                        </View>
                    </View>
                </View>

                {/* Vehicle Metadata Box */}
                <View style={styles.metadataBox}>
                    <View style={styles.metaRow}>
                        <Text style={styles.metaLabel}>Description</Text>
                        <Text style={styles.metaValue}>{vehicleDetails}</Text>
                    </View>
                    <View style={styles.metaRow}>
                        <Text style={styles.metaLabel}>Registered Owner</Text>
                        <Text style={styles.metaValue}>{ownerName}</Text>
                    </View>
                    <View style={styles.metaRow}>
                        <Text style={styles.metaLabel}>Record Match</Text>
                        <Text style={[styles.metaValue, { color: COLORS.secondary, fontWeight: '700' }]}>
                            {vehicleId > 0 ? 'Verified Account Vehicle' : 'External Searched Roster'}
                        </Text>
                    </View>
                </View>

                <TouchableOpacity style={styles.btnPrimary} onPress={handleConfirm}>
                    <Text style={styles.btnPrimaryText}>Confirm & Proceed</Text>
                </TouchableOpacity>

                <TouchableOpacity style={styles.btnSecondary} onPress={() => navigation.goBack()}>
                    <Text style={styles.btnSecondaryText}>Change / Re-enter Plate</Text>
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
    plateCard: {
        alignItems: 'center',
        marginBottom: SPACING.stackLg,
    },
    plateBorder: {
        flexDirection: 'row',
        width: '100%',
        height: 70,
        backgroundColor: '#fffdf0',
        borderWidth: 3,
        borderColor: '#333333',
        borderRadius: SPACING.borderRadiusSm,
        shadowColor: '#000',
        shadowOpacity: 0.1,
        shadowRadius: 5,
        elevation: 3,
    },
    indBox: {
        width: 45,
        height: '100%',
        backgroundColor: '#0a349c',
        alignItems: 'center',
        justifyContent: 'center',
        borderRightWidth: 1,
        borderRightColor: '#333333',
    },
    indText: {
        color: '#ffffff',
        fontSize: 10,
        fontWeight: '800',
    },
    flagSymbol: {
        fontSize: 14,
        marginTop: 2,
    },
    plateNumberBox: {
        flex: 1,
        alignItems: 'center',
        justifyContent: 'center',
    },
    plateNumberText: {
        fontSize: 28,
        fontWeight: '800',
        color: '#000000',
        letterSpacing: 2,
    },
    metadataBox: {
        backgroundColor: COLORS.surfaceContainerLow,
        borderRadius: SPACING.borderRadiusLg,
        padding: SPACING.stackMd,
        marginBottom: SPACING.stackLg,
    },
    metaRow: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        paddingVertical: 6,
        borderBottomWidth: 1,
        borderBottomColor: COLORS.outlineVariant,
    },
    metaLabel: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurfaceVariant,
        fontWeight: '600',
    },
    metaValue: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.primary,
        fontWeight: '600',
        maxWidth: '60%',
        textAlign: 'right',
    },
    btnPrimary: {
        height: SPACING.touchTargetMin,
        backgroundColor: COLORS.secondary,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
        marginBottom: SPACING.stackMd,
    },
    btnPrimaryText: {
        color: '#ffffff',
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        fontWeight: '700',
    },
    btnSecondary: {
        alignItems: 'center',
        paddingVertical: 4,
    },
    btnSecondaryText: {
        color: COLORS.primaryContainer,
        fontWeight: '700',
    },
});
