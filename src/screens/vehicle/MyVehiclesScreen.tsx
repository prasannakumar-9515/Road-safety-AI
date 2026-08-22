import React, { useEffect, useState } from 'react';
import {
    StyleSheet,
    Text,
    View,
    TouchableOpacity,
    FlatList,
    TextInput,
    ActivityIndicator,
    SafeAreaView,
    Alert,
    Modal,
} from 'react-native';
import { vehicleApi } from '../../api/vehicleApi';
import { Vehicle } from '../../types';
import { COLORS, SPACING, TYPOGRAPHY } from '../../theme/theme';

export default function MyVehiclesScreen({ navigation }: any) {
    const [vehicles, setVehicles] = useState<Vehicle[]>([]);
    const [loading, setLoading] = useState(false);
    const [modalVisible, setModalVisible] = useState(false);

    // Form states
    const [vehicleNumber, setVehicleNumber] = useState('');
    const [vehicleType, setVehicleType] = useState('CAR');
    const [vehicleMake, setVehicleMake] = useState('');
    const [vehicleModel, setVehicleModel] = useState('');
    const [submitting, setSubmitting] = useState(false);

    const fetchVehicles = async () => {
        setLoading(true);
        try {
            const data = await vehicleApi.getMyVehicles();
            setVehicles(data);
        } catch (e: any) {
            Alert.alert('Error', e.message || 'Failed to fetch vehicles.');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchVehicles();
    }, []);

    const handleRegister = async () => {
        if (!vehicleNumber || !vehicleMake || !vehicleModel) {
            Alert.alert('Validation Error', 'Please fill in all vehicle details.');
            return;
        }
        setSubmitting(true);
        try {
            await vehicleApi.registerVehicle({
                vehicleNumber: vehicleNumber.toUpperCase().trim(),
                vehicleType,
                vehicleMake: vehicleMake.trim(),
                vehicleModel: vehicleModel.trim(),
            });
            Alert.alert('Success', 'Vehicle registered successfully.');
            setModalVisible(false);
            // Reset form
            setVehicleNumber('');
            setVehicleMake('');
            setVehicleModel('');
            fetchVehicles();
        } catch (e: any) {
            Alert.alert('Error', e.message || 'Failed to register vehicle.');
        } finally {
            setSubmitting(false);
        }
    };

    const handleDelete = async (id: number) => {
        Alert.alert(
            'Confirm Delete',
            'Are you sure you want to remove this vehicle? This action cannot be undone.',
            [
                { text: 'Cancel', style: 'cancel' },
                {
                    text: 'Delete',
                    style: 'destructive',
                    onPress: async () => {
                        try {
                            await vehicleApi.deleteVehicle(id);
                            fetchVehicles();
                        } catch (e: any) {
                            Alert.alert('Error', e.message || 'Failed to delete vehicle.');
                        }
                    },
                },
            ]
        );
    };

    const renderVehicleItem = ({ item }: { item: Vehicle }) => {
        return (
            <View style={styles.vehicleCard}>
                <View style={styles.vehicleInfo}>
                    <Text style={styles.vehicleNumber}>{item.vehicleNumber}</Text>
                    <Text style={styles.vehicleDetails}>
                        {item.vehicleMake} {item.vehicleModel} ({item.vehicleType})
                    </Text>
                </View>
                <View style={styles.actionRow}>
                    <TouchableOpacity
                        style={styles.qrBtn}
                        onPress={() =>
                            navigation.navigate('VehicleQr', {
                                vehicleNumber: item.vehicleNumber,
                                vehicleDetails: `${item.vehicleMake} ${item.vehicleModel}`,
                            })
                        }
                    >
                        <Text style={styles.qrBtnText}>QR Code</Text>
                    </TouchableOpacity>

                    <TouchableOpacity style={styles.deleteBtn} onPress={() => handleDelete(item.id)}>
                        <Text style={styles.deleteBtnText}>Delete</Text>
                    </TouchableOpacity>
                </View>
            </View>
        );
    };

    return (
        <SafeAreaView style={styles.container}>
            <View style={styles.header}>
                <Text style={styles.title}>Registered Vehicles</Text>
                <TouchableOpacity style={styles.addBtn} onPress={() => setModalVisible(true)}>
                    <Text style={styles.addBtnText}>+ Add</Text>
                </TouchableOpacity>
            </View>

            {loading ? (
                <ActivityIndicator color={COLORS.primary} size="large" style={styles.loader} />
            ) : (
                <FlatList
                    data={vehicles}
                    keyExtractor={(item) => item.id.toString()}
                    renderItem={renderVehicleItem}
                    contentContainerStyle={styles.listContainer}
                    ListEmptyComponent={
                        <View style={styles.emptyContainer}>
                            <Text style={styles.emptyText}>No registered vehicles found.</Text>
                            <Text style={styles.emptySubText}>
                                Add your vehicle profile so responder services can parse specifics quickly.
                            </Text>
                        </View>
                    }
                />
            )}

            {/* Add Vehicle Modal */}
            <Modal visible={modalVisible} animationType="slide" transparent>
                <View style={styles.modalBg}>
                    <View style={styles.modalContent}>
                        <Text style={styles.modalHeader}>Register Vehicle</Text>

                        <View style={styles.inputWrapper}>
                            <Text style={styles.label}>Vehicle License Plate Number *</Text>
                            <TextInput
                                style={styles.input}
                                placeholder="e.g. KA03HA1234"
                                placeholderTextColor={COLORS.outline}
                                value={vehicleNumber}
                                onChangeText={setVehicleNumber}
                                autoCapitalize="characters"
                            />
                        </View>

                        <View style={styles.inputWrapper}>
                            <Text style={styles.label}>Vehicle Type</Text>
                            <View style={styles.typeRow}>
                                {['CAR', 'MOTORCYCLE', 'TRUCK'].map((type) => (
                                    <TouchableOpacity
                                        key={type}
                                        style={[styles.typeBtn, vehicleType === type && styles.typeBtnActive]}
                                        onPress={() => setVehicleType(type)}
                                    >
                                        <Text style={[styles.typeText, vehicleType === type && styles.typeTextActive]}>
                                            {type}
                                        </Text>
                                    </TouchableOpacity>
                                ))}
                            </View>
                        </View>

                        <View style={styles.inputWrapper}>
                            <Text style={styles.label}>Vehicle Make / Brand *</Text>
                            <TextInput
                                style={styles.input}
                                placeholder="e.g. Honda, Suzuki"
                                placeholderTextColor={COLORS.outline}
                                value={vehicleMake}
                                onChangeText={setVehicleMake}
                            />
                        </View>

                        <View style={styles.inputWrapper}>
                            <Text style={styles.label}>Vehicle Model *</Text>
                            <TextInput
                                style={styles.input}
                                placeholder="e.g. Civic, Swift"
                                placeholderTextColor={COLORS.outline}
                                value={vehicleModel}
                                onChangeText={setVehicleModel}
                            />
                        </View>

                        <TouchableOpacity
                            style={styles.saveBtn}
                            onPress={handleRegister}
                            disabled={submitting}
                        >
                            {submitting ? (
                                <ActivityIndicator color={COLORS.onPrimary} size="small" />
                            ) : (
                                <Text style={styles.saveBtnText}>Register Vehicle</Text>
                            )}
                        </TouchableOpacity>

                        <TouchableOpacity style={styles.cancelBtn} onPress={() => setModalVisible(false)}>
                            <Text style={styles.cancelBtnText}>Cancel</Text>
                        </TouchableOpacity>
                    </View>
                </View>
            </Modal>
        </SafeAreaView>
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
        padding: SPACING.marginPage,
        backgroundColor: '#ffffff',
        borderBottomWidth: 1,
        borderBottomColor: COLORS.outlineVariant,
    },
    title: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineMd,
        fontWeight: '700',
        color: COLORS.primary,
    },
    addBtn: {
        backgroundColor: COLORS.primary,
        paddingVertical: 8,
        paddingHorizontal: 16,
        borderRadius: SPACING.borderRadiusLg,
    },
    addBtnText: {
        color: COLORS.onPrimary,
        fontWeight: '700',
        fontSize: TYPOGRAPHY.fontSize.labelLg,
    },
    loader: {
        marginTop: 40,
    },
    listContainer: {
        padding: SPACING.marginPage,
    },
    vehicleCard: {
        backgroundColor: '#ffffff',
        borderRadius: SPACING.borderRadiusLg,
        padding: SPACING.stackMd,
        marginBottom: SPACING.stackMd,
        shadowColor: '#000',
        shadowOpacity: 0.05,
        shadowRadius: 5,
        elevation: 1,
        flexDirection: 'row',
        justifyContent: 'space-between',
        alignItems: 'center',
    },
    vehicleInfo: {
        flex: 1,
    },
    vehicleNumber: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '700',
        color: COLORS.primary,
    },
    vehicleDetails: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurfaceVariant,
        marginTop: 2,
    },
    actionRow: {
        flexDirection: 'row',
        alignItems: 'center',
    },
    qrBtn: {
        backgroundColor: COLORS.primaryContainer,
        paddingVertical: 6,
        paddingHorizontal: 12,
        borderRadius: SPACING.borderRadiusSm,
        marginRight: 8,
    },
    qrBtnText: {
        color: COLORS.onPrimaryContainer,
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        fontWeight: '700',
    },
    deleteBtn: {
        borderWidth: 1,
        borderColor: COLORS.error,
        paddingVertical: 5,
        paddingHorizontal: 12,
        borderRadius: SPACING.borderRadiusSm,
    },
    deleteBtnText: {
        color: COLORS.error,
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        fontWeight: '600',
    },
    emptyContainer: {
        alignItems: 'center',
        paddingVertical: 50,
    },
    emptyText: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '700',
        color: COLORS.onSurfaceVariant,
    },
    emptySubText: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.outline,
        textAlign: 'center',
        marginTop: 6,
        paddingHorizontal: 20,
        lineHeight: 18,
    },
    modalBg: {
        flex: 1,
        backgroundColor: 'rgba(0, 0, 0, 0.4)',
        justifyContent: 'center',
        padding: SPACING.marginPage,
    },
    modalContent: {
        backgroundColor: '#ffffff',
        borderRadius: SPACING.borderRadiusXl,
        padding: SPACING.gutter,
        shadowColor: '#000',
        shadowOpacity: 0.1,
        shadowRadius: 10,
        elevation: 5,
    },
    modalHeader: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineMd,
        fontWeight: '700',
        color: COLORS.primary,
        marginBottom: SPACING.stackLg,
        textAlign: 'center',
    },
    inputWrapper: {
        marginBottom: SPACING.stackMd,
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
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        backgroundColor: COLORS.surfaceContainerLow,
    },
    typeRow: {
        flexDirection: 'row',
    },
    typeBtn: {
        flex: 1,
        height: 40,
        borderWidth: 1,
        borderColor: COLORS.outlineVariant,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
        marginHorizontal: 4,
        backgroundColor: COLORS.surfaceContainerLow,
    },
    typeBtnActive: {
        backgroundColor: COLORS.primary,
        borderColor: COLORS.primary,
    },
    typeText: {
        color: COLORS.onSurfaceVariant,
        fontWeight: '600',
    },
    typeTextActive: {
        color: COLORS.onPrimary,
    },
    saveBtn: {
        height: SPACING.touchTargetMin,
        backgroundColor: COLORS.primary,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
        marginTop: SPACING.stackLg,
    },
    saveBtnText: {
        color: COLORS.onPrimary,
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        fontWeight: '700',
    },
    cancelBtn: {
        marginTop: SPACING.stackMd,
        alignItems: 'center',
    },
    cancelBtnText: {
        color: COLORS.onSurfaceVariant,
        fontWeight: '600',
    },
});
