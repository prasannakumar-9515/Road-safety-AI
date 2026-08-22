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
import { emergencyApi, IncidentType } from '../../../api/emergencyApi';
import { COLORS, SPACING, TYPOGRAPHY } from '../../../theme/theme';

export default function IncidentTypeSelectionScreen({ route, navigation }: any) {
    const { vehicleId, vehicleNumber, vehicleDetails, ownerName } = route.params || {
        vehicleId: 0,
        vehicleNumber: 'SAMPLE-123',
        vehicleDetails: 'Standard Car',
        ownerName: 'Driver',
    };

    const [incidentTypes, setIncidentTypes] = useState<IncidentType[]>([]);
    const [loading, setLoading] = useState(false);
    const [selectedType, setSelectedType] = useState<string | null>(null);

    const fetchTypes = async () => {
        setLoading(true);
        try {
            const data = await emergencyApi.getIncidentTypes();
            setIncidentTypes(data.filter((t) => t.isActive !== false));
        } catch (e) {
            console.log('Failed to fetch incident classifications:', e);
            // Fallbacks in case API table is initially unpopulated
            setIncidentTypes([
                { id: 1, name: 'ACCIDENT', description: 'Multi-vehicle crash, collision, or impact' },
                { id: 2, name: 'FIRE', description: 'Active smoke or fire from engine/cabin' },
                { id: 3, name: 'MEDICAL_EMERGENCY', description: 'Injured occupants needing trauma support' },
                { id: 4, name: 'BREAKDOWN', description: 'Mechanical failure, flat tire, or engine stall' },
                { id: 5, name: 'ROAD_HAZARD', description: 'Obstruction, debris, or dangerous road condition' },
                { id: 6, name: 'OTHER', description: 'Other safety issues not covered above' },
            ]);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchTypes();
    }, []);

    const handleNext = () => {
        if (!selectedType) {
            Alert.alert('Classification Needed', 'Please select an incident type to proceed.');
            return;
        }
        navigation.navigate('EvidenceCapture', {
            vehicleId,
            vehicleNumber,
            vehicleDetails,
            ownerName,
            emergencyType: selectedType,
        });
    };

    const getFriendlyLabel = (name: string) => {
        switch (name) {
            case 'ACCIDENT': return 'Accident';
            case 'FIRE': return 'Fire';
            case 'BREAKDOWN': return 'Breakdown';
            case 'ROAD_HAZARD': return 'Road Hazard';
            case 'MEDICAL_EMERGENCY': return 'Medical Emergency';
            case 'OTHER': return 'Other';
            default: return name;
        }
    };

    const renderTypeCard = ({ item }: { item: IncidentType }) => {
        const isSelected = selectedType === item.name;

        return (
            <TouchableOpacity
                style={[styles.typeCard, isSelected && styles.typeCardSelected]}
                onPress={() => setSelectedType(item.name)}
            >
                <View style={styles.cardLeft}>
                    <Text style={styles.typeName}>{getFriendlyLabel(item.name)}</Text>
                    <Text style={styles.typeDesc}>{item.description}</Text>
                </View>
                <View style={styles.cardRight}>
                    <View style={[styles.radioOuter, isSelected && styles.radioOuterSelected]}>
                        {isSelected && <View style={styles.radioInner} />}
                    </View>
                </View>
            </TouchableOpacity>
        );
    };

    return (
        <SafeAreaView style={styles.container}>
            <View style={styles.content}>
                <View style={styles.stepIndicator}>
                    <Text style={styles.stepText}>Step 2 of 5</Text>
                    <View style={styles.progressBar}>
                        <View style={[styles.progressFill, { width: '40%' }]} />
                    </View>
                </View>

                <Text style={styles.header}>Select Incident Type</Text>
                <Text style={styles.subHeader}>
                    What type of assistance is required? Select the closest option:
                </Text>

                {loading ? (
                    <ActivityIndicator color={COLORS.primary} size="large" style={{ marginTop: 20 }} />
                ) : (
                    <FlatList
                        data={incidentTypes}
                        keyExtractor={(item) => item.id.toString()}
                        renderItem={renderTypeCard}
                        contentContainerStyle={styles.list}
                    />
                )}

                <View style={styles.footer}>
                    <TouchableOpacity style={styles.btnPrimary} onPress={handleNext}>
                        <Text style={styles.btnPrimaryText}>Continue</Text>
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
    },
    content: {
        flex: 1,
        padding: SPACING.marginPage,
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
    list: {
        paddingBottom: 20,
    },
    typeCard: {
        backgroundColor: '#ffffff',
        borderRadius: SPACING.borderRadiusLg,
        padding: SPACING.stackMd,
        marginBottom: SPACING.stackMd,
        borderWidth: 2,
        borderColor: '#ffffff',
        flexDirection: 'row',
        justifyContent: 'space-between',
        alignItems: 'center',
        shadowColor: '#000',
        shadowOpacity: 0.04,
        shadowRadius: 5,
        elevation: 1,
    },
    typeCardSelected: {
        borderColor: COLORS.primary,
        backgroundColor: COLORS.surfaceContainerLow,
    },
    cardLeft: {
        flex: 0.75,
    },
    typeName: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '700',
        color: COLORS.primary,
    },
    typeDesc: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        color: COLORS.onSurfaceVariant,
        marginTop: 2,
    },
    cardRight: {
        flex: 0.25,
        alignItems: 'flex-end',
        justifyContent: 'space-between',
        height: '100%',
        minHeight: 52,
    },
    severityBadge: {
        paddingVertical: 2,
        paddingHorizontal: 8,
        borderRadius: SPACING.borderRadiusSm,
        marginBottom: 8,
    },
    severityText: {
        fontSize: 9,
        fontWeight: '800',
        textTransform: 'uppercase',
    },
    radioOuter: {
        width: 20,
        height: 20,
        borderRadius: 10,
        borderWidth: 2,
        borderColor: COLORS.outline,
        alignItems: 'center',
        justifyContent: 'center',
    },
    radioOuterSelected: {
        borderColor: COLORS.primary,
    },
    radioInner: {
        width: 10,
        height: 10,
        borderRadius: 5,
        backgroundColor: COLORS.primary,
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
