import React, { useState } from 'react';
import {
    StyleSheet,
    Text,
    View,
    TextInput,
    TouchableOpacity,
    KeyboardAvoidingView,
    Platform,
    ScrollView,
    SafeAreaView,
    Alert,
} from 'react-native';
import { vehicleApi } from '../../../api/vehicleApi';
import { COLORS, SPACING, TYPOGRAPHY } from '../../../theme/theme';

export default function VehicleIdentificationScreen({ navigation }: any) {
    const [vehicleNumber, setVehicleNumber] = useState('');
    const [searching, setSearching] = useState(false);

    const handleSearchManual = async () => {
        if (!vehicleNumber) {
            Alert.alert('Plate Number Required', 'Please type a vehicle number.');
            return;
        }
        setSearching(true);
        try {
            // Find matches in user's vehicle roster or search database
            const formattedPlate = vehicleNumber.toUpperCase().trim();
            const myVehicles = await vehicleApi.getMyVehicles();
            const match = myVehicles.find((v) => v.vehicleNumber === formattedPlate);

            if (match) {
                navigation.navigate('VehicleIdentified', {
                    vehicleId: match.id,
                    vehicleNumber: match.vehicleNumber,
                    vehicleDetails: `${match.vehicleMake} ${match.vehicleModel}`,
                    ownerName: match.ownerName,
                });
            } else {
                // Mock lookup if not in personal list, letting it proceed to represent public search
                navigation.navigate('VehicleIdentified', {
                    vehicleId: 0, // 0 signifies unregistered/external vehicle
                    vehicleNumber: formattedPlate,
                    vehicleDetails: 'Public Registered Vehicle',
                    ownerName: 'External Owner / Shared Route',
                });
            }
        } catch (e: any) {
            Alert.alert('Search Failed', e.message || 'Error occurred searching vehicle.');
        } finally {
            setSearching(false);
        }
    };

    const handleQrMockScan = () => {
        // In emulator/test device, mock scan picks the user's primary vehicle
        Alert.alert(
            'Simulate QR Windshield Scan',
            'Select a mock option to proceed:',
            [
                {
                    text: 'Scan Standard Plate (KA03HA1234)',
                    onPress: () => {
                        navigation.navigate('VehicleIdentified', {
                            vehicleId: 1,
                            vehicleNumber: 'KA03HA1234',
                            vehicleDetails: 'Honda Civic (CAR)',
                            ownerName: 'John Doe',
                        });
                    },
                },
                {
                    text: 'Scan Public Truck (MH12GP9988)',
                    onPress: () => {
                        navigation.navigate('VehicleIdentified', {
                            vehicleId: 0,
                            vehicleNumber: 'MH12GP9988',
                            vehicleDetails: 'Tata Prima (TRUCK)',
                            ownerName: 'Logistical Express Ltd',
                        });
                    },
                },
                { text: 'Cancel', style: 'cancel' },
            ]
        );
    };

    return (
        <KeyboardAvoidingView
            behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
            style={styles.container}
        >
            <ScrollView contentContainerStyle={styles.scrollContainer} keyboardShouldPersistTaps="handled">
                <View style={styles.card}>
                    <View style={styles.stepIndicator}>
                        <Text style={styles.stepText}>Step 1 of 5</Text>
                        <View style={styles.progressBar}>
                            <View style={[styles.progressFill, { width: '20%' }]} />
                        </View>
                    </View>

                    <Text style={styles.header}>Vehicle Identification</Text>
                    <Text style={styles.subHeader}>
                        Identify the vehicle involved in this emergency incident first.
                    </Text>

                    <TouchableOpacity style={styles.qrButton} onPress={handleQrMockScan}>
                        <Text style={styles.qrIcon}>📷</Text>
                        <Text style={styles.qrButtonText}>Scan Windshield QR Code</Text>
                    </TouchableOpacity>

                    <View style={styles.dividerRow}>
                        <View style={styles.line} />
                        <Text style={styles.orText}>OR ENTER MANUALLY</Text>
                        <View style={styles.line} />
                    </View>

                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Plate Number</Text>
                        <TextInput
                            style={styles.input}
                            placeholder="e.g. KA03HA1234"
                            placeholderTextColor={COLORS.outline}
                            value={vehicleNumber}
                            onChangeText={setVehicleNumber}
                            autoCapitalize="characters"
                            autoCorrect={false}
                        />
                    </View>

                    <TouchableOpacity style={styles.btnPrimary} onPress={handleSearchManual} disabled={searching}>
                        <Text style={styles.btnPrimaryText}>
                            {searching ? 'Verifying Plate...' : 'Identify Vehicle'}
                        </Text>
                    </TouchableOpacity>

                    <TouchableOpacity style={styles.btnBack} onPress={() => navigation.goBack()}>
                        <Text style={styles.btnBackText}>Cancel Report</Text>
                    </TouchableOpacity>
                </View>
            </ScrollView>
        </KeyboardAvoidingView>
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
    qrButton: {
        backgroundColor: COLORS.primary,
        borderRadius: SPACING.borderRadiusLg,
        paddingVertical: SPACING.stackMd,
        flexDirection: 'row',
        alignItems: 'center',
        justifyContent: 'center',
        marginBottom: SPACING.stackLg,
        elevation: 3,
    },
    qrIcon: {
        fontSize: 24,
        color: '#ffffff',
        marginRight: 8,
    },
    qrButtonText: {
        color: COLORS.onPrimary,
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        fontWeight: '700',
    },
    dividerRow: {
        flexDirection: 'row',
        alignItems: 'center',
        marginBottom: SPACING.stackLg,
    },
    line: {
        flex: 1,
        height: 1,
        backgroundColor: COLORS.outlineVariant,
    },
    orText: {
        fontSize: TYPOGRAPHY.fontSize.labelSm - 2,
        color: COLORS.outline,
        fontWeight: '700',
        marginHorizontal: 12,
    },
    inputWrapper: {
        marginBottom: SPACING.stackLg,
    },
    label: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        fontWeight: '600',
        color: COLORS.onSurface,
        marginBottom: SPACING.stackSm,
    },
    input: {
        height: SPACING.touchTargetMin,
        borderWidth: 1,
        borderColor: COLORS.outlineVariant,
        borderRadius: SPACING.borderRadiusLg,
        paddingHorizontal: SPACING.stackSm,
        color: COLORS.onSurface,
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '700',
        backgroundColor: COLORS.surfaceContainerLow,
        letterSpacing: 2,
        textAlign: 'center',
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
    btnBack: {
        alignItems: 'center',
        paddingVertical: 4,
    },
    btnBackText: {
        color: COLORS.onSurfaceVariant,
        fontWeight: '600',
    },
});
