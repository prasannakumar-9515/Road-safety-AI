import React, { useEffect, useState } from 'react';
import {
    StyleSheet,
    Text,
    View,
    TouchableOpacity,
    SafeAreaView,
    ActivityIndicator,
    ScrollView,
    TextInput,
    Alert,
    Modal,
} from 'react-native';
import MapView, { Marker } from 'react-native-maps';
import { authorityApi, AuthorityEmergencyDetailResponse } from '../../api/authorityApi';
import { RescueResponse } from '../../types';
import { COLORS, SPACING, TYPOGRAPHY } from '../../theme/theme';

export default function AuthorityEmergencyDetailsScreen({ route, navigation }: any) {
    const { emergencyId } = route.params || { emergencyId: 1 };

    const [loading, setLoading] = useState(true);
    const [details, setDetails] = useState<AuthorityEmergencyDetailResponse | null>(null);
    const [assignModalVisible, setAssignModalVisible] = useState(false);

    // Responder dispatch form states
    const [responderName, setResponderName] = useState('');
    const [responderContact, setResponderContact] = useState('');
    const [vehicleNumber, setVehicleNumber] = useState('');
    const [etaMinutes, setEtaMinutes] = useState('10');
    const [submitting, setSubmitting] = useState(false);

    const fetchDetails = async () => {
        try {
            const res = await authorityApi.getEmergencyDetail(emergencyId);
            setDetails(res);
        } catch (e: any) {
            Alert.alert('Error', e.message || 'Failed to fetch emergency details.');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchDetails();
    }, [emergencyId]);

    const handleAccept = async () => {
        try {
            await authorityApi.acceptEmergency(emergencyId);
            Alert.alert('Status Saved', 'Emergency accepted. You can now dispatch responders.');
            fetchDetails();
        } catch (e: any) {
            Alert.alert('Error', e.message || 'Failed to accept emergency.');
        }
    };

    const handleReject = () => {
        Alert.alert(
            'Confirm Rejection',
            'Are you sure you want to flag this incident as non-emergency or false report?',
            [
                { text: 'Cancel', style: 'cancel' },
                {
                    text: 'Reject & Close',
                    style: 'destructive',
                    onPress: async () => {
                        try {
                            await authorityApi.rejectEmergency(emergencyId, { reason: 'Authority operator flagged report as false.' });
                            Alert.alert('Success', 'Emergency rejected and closed.');
                            navigation.goBack();
                        } catch (e: any) {
                            Alert.alert('Error', e.message || 'Failed to reject emergency.');
                        }
                    },
                },
            ]
        );
    };

    const handleDispatch = async () => {
        if (!responderName || !responderContact || !vehicleNumber || !etaMinutes) {
            Alert.alert('Validation Error', 'Please input responder name, contact number, patrol vehicle plate, and ETA.');
            return;
        }
        setSubmitting(true);
        try {
            await authorityApi.assignResponder(emergencyId, {
                responderName: responderName.trim(),
                responderContact: responderContact.trim(),
                vehicleNumber: vehicleNumber.toUpperCase().trim(),
                etaMinutes: parseInt(etaMinutes, 10) || 10,
            });
            Alert.alert('Dispatch Successful', `Triage unit ${responderName} dispatched.`);
            setAssignModalVisible(false);
            setResponderName('');
            setResponderContact('');
            setVehicleNumber('');
            setEtaMinutes('10');
            fetchDetails();
        } catch (e: any) {
            Alert.alert('Error', e.message || 'Failed to dispatch responder.');
        } finally {
            setSubmitting(false);
        }
    };

    if (loading) {
        return (
            <View style={styles.loadingContainer}>
                <ActivityIndicator color={COLORS.primary} size="large" />
                <Text style={styles.loadingText}>Retrieving Critical Incident Snapshot...</Text>
            </View>
        );
    }

    if (!details) {
        return (
            <View style={styles.loadingContainer}>
                <Text style={{ color: '#ffffff' }}>Incident record not found.</Text>
            </View>
        );
    }

    const { activeResponses } = details;

    return (
        <SafeAreaView style={styles.container}>
            <ScrollView contentContainerStyle={styles.scrollContainer}>
                <View style={styles.headerRow}>
                    <Text style={styles.incidentId}>Incident #{emergencyId}</Text>
                    <Text style={[styles.statusText, { color: details.status === 'REPORTED' ? '#ff453a' : '#30d158' }]}>
                        {details.status}
                    </Text>
                </View>

                {/* Map View */}
                <View style={styles.mapContainer}>
                    <MapView
                        style={styles.map}
                        initialRegion={{
                            latitude: details.latitude || 12.9715987,
                            longitude: details.longitude || 77.5945627,
                            latitudeDelta: 0.012,
                            longitudeDelta: 0.012,
                        }}
                        liteMode
                    >
                        <Marker
                            coordinate={{
                                latitude: details.latitude || 12.9715987,
                                longitude: details.longitude || 77.5945627,
                            }}
                            pinColor="#ff453a"
                        />
                    </MapView>
                </View>

                {/* AI Diagnostics Panel */}
                {details.aiClassification && (
                    <View style={styles.card}>
                        <Text style={styles.cardTitle}>AI Guardian Diagnostics</Text>
                        <View style={styles.diagGrid}>
                            <View style={styles.diagCell}>
                                <Text style={styles.label}>Severity</Text>
                                <Text style={[styles.val, { color: '#ff453a', fontWeight: '800' }]}>
                                    {details.aiSeverity || 'UNKNOWN'}
                                </Text>
                            </View>
                            <View style={styles.diagCell}>
                                <Text style={styles.label}>Confidence</Text>
                                <Text style={styles.val}>{details.aiConfidence ? `${(details.aiConfidence * 100).toFixed(0)}%` : '--'}</Text>
                            </View>
                            <View style={styles.diagCell}>
                                <Text style={styles.label}>Classification</Text>
                                <Text style={styles.val}>{details.aiClassification}</Text>
                            </View>
                        </View>
                        <Text style={styles.summaryBody}>{details.aiSummary || 'AI model verified crash patterns based on evidence screenshots.'}</Text>
                    </View>
                )}

                {/* Operations Controls */}
                {details.status === 'REPORTED' && (
                    <View style={styles.btnRow}>
                        <TouchableOpacity style={styles.acceptBtn} onPress={handleAccept}>
                            <Text style={styles.acceptBtnText}>Accept Emergency</Text>
                        </TouchableOpacity>
                        <TouchableOpacity style={styles.rejectBtn} onPress={handleReject}>
                            <Text style={styles.rejectBtnText}>Reject / Close</Text>
                        </TouchableOpacity>
                    </View>
                )}

                {/* Active Responses */}
                <View style={styles.card}>
                    <View style={styles.cardHeaderRow}>
                        <Text style={styles.cardTitle}>Dispatched Units</Text>
                        {details.status !== 'REPORTED' && details.status !== 'RESOLVED' && (
                            <TouchableOpacity
                                style={styles.dispatchBtn}
                                onPress={() => setAssignModalVisible(true)}
                            >
                                <Text style={styles.dispatchBtnText}>+ Dispatch Unit</Text>
                            </TouchableOpacity>
                        )}
                    </View>

                    {activeResponses.length === 0 ? (
                        <Text style={styles.emptyRes}>No active responders dispatched for this incident.</Text>
                    ) : (
                        activeResponses.map((res: RescueResponse) => (
                            <View key={res.responseId} style={styles.resItem}>
                                <View>
                                    <Text style={styles.resName}>{res.responderName}</Text>
                                    <Text style={styles.resVehicle}>
                                        {res.vehicleNumber} ({res.authorityType})
                                    </Text>
                                </View>
                                <View style={{ alignItems: 'flex-end' }}>
                                    <Text style={styles.resStatusText}>{res.status}</Text>
                                    <Text style={styles.resEta}>ETA: {res.etaMinutes || '--'}m</Text>
                                </View>
                            </View>
                        ))
                    )}
                </View>

                <TouchableOpacity style={styles.backBtn} onPress={() => navigation.goBack()}>
                    <Text style={styles.backBtnText}>Go Back</Text>
                </TouchableOpacity>
            </ScrollView>

            {/* Dispatch Responder Modal */}
            <Modal visible={assignModalVisible} animationType="slide" transparent>
                <View style={styles.modalBg}>
                    <View style={styles.modalContent}>
                        <Text style={styles.modalHeader}>Dispatch Responder Unit</Text>

                        <View style={styles.inputWrapper}>
                            <Text style={styles.modalLabel}>Responder Name (e.g. Officer Ryan) *</Text>
                            <TextInput
                                style={styles.modalInput}
                                value={responderName}
                                onChangeText={setResponderName}
                                placeholder="Enter dispatcher name"
                                placeholderTextColor="#7c7c80"
                            />
                        </View>

                        <View style={styles.inputWrapper}>
                            <Text style={styles.modalLabel}>Contact Phone *</Text>
                            <TextInput
                                style={styles.modalInput}
                                value={responderContact}
                                onChangeText={setResponderContact}
                                keyboardType="phone-pad"
                                placeholder="Enter contact number"
                                placeholderTextColor="#7c7c80"
                            />
                        </View>

                        <View style={styles.inputWrapper}>
                            <Text style={styles.modalLabel}>Patrol Vehicle Roster Plate *</Text>
                            <TextInput
                                style={styles.modalInput}
                                value={vehicleNumber}
                                onChangeText={setVehicleNumber}
                                autoCapitalize="characters"
                                placeholder="e.g. AMB-911"
                                placeholderTextColor="#7c7c80"
                            />
                        </View>

                        <View style={styles.inputWrapper}>
                            <Text style={styles.modalLabel}>Estimated Time of Arrival (Minutes) *</Text>
                            <TextInput
                                style={styles.modalInput}
                                value={etaMinutes}
                                onChangeText={setEtaMinutes}
                                keyboardType="numeric"
                                placeholder="e.g. 15"
                                placeholderTextColor="#7c7c80"
                            />
                        </View>

                        <TouchableOpacity style={styles.saveBtn} onPress={handleDispatch} disabled={submitting}>
                            {submitting ? (
                                <ActivityIndicator color="#ffffff" size="small" />
                            ) : (
                                <Text style={styles.saveBtnText}>Dispatch Now</Text>
                            )}
                        </TouchableOpacity>

                        <TouchableOpacity style={styles.cancelBtn} onPress={() => setAssignModalVisible(false)}>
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
        backgroundColor: '#121212',
    },
    scrollContainer: {
        padding: SPACING.marginPage,
    },
    loadingContainer: {
        flex: 1,
        alignItems: 'center',
        justifyContent: 'center',
        backgroundColor: '#121212',
    },
    loadingText: {
        marginTop: 12,
        color: '#ff453a',
        fontWeight: '700',
    },
    headerRow: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: SPACING.stackMd,
    },
    incidentId: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineLg,
        fontWeight: '800',
        color: '#ffffff',
    },
    statusText: {
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '800',
    },
    mapContainer: {
        height: 180,
        borderRadius: SPACING.borderRadiusLg,
        overflow: 'hidden',
        marginBottom: SPACING.stackLg,
        borderWidth: 1,
        borderColor: '#2c2c2e',
    },
    map: {
        ...StyleSheet.absoluteFill,
    },
    card: {
        backgroundColor: '#1c1c1e',
        borderRadius: SPACING.borderRadiusLg,
        padding: SPACING.stackMd,
        marginBottom: SPACING.stackLg,
        borderColor: '#2c2c2e',
        borderWidth: 1,
    },
    cardTitle: {
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '700',
        color: '#ffffff',
        marginBottom: SPACING.stackMd,
    },
    cardHeaderRow: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: SPACING.stackMd,
    },
    dispatchBtn: {
        backgroundColor: '#30d158',
        paddingVertical: 5,
        paddingHorizontal: 10,
        borderRadius: SPACING.borderRadiusSm,
    },
    dispatchBtnText: {
        color: '#ffffff',
        fontSize: 11,
        fontWeight: '700',
    },
    diagGrid: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        marginBottom: SPACING.stackLg,
    },
    diagCell: {
        flex: 1,
        backgroundColor: '#2c2c2e',
        marginHorizontal: 4,
        padding: SPACING.stackSm,
        borderRadius: SPACING.borderRadiusSm,
        alignItems: 'center',
    },
    label: {
        fontSize: 10,
        color: '#a9a9b3',
        fontWeight: '600',
    },
    val: {
        fontSize: 13,
        color: '#ffffff',
        fontWeight: '700',
        marginTop: 4,
    },
    summaryBody: {
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        color: '#eaeaea',
        lineHeight: 18,
    },
    btnRow: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        marginBottom: SPACING.stackLg,
    },
    acceptBtn: {
        flex: 0.65,
        height: 48,
        backgroundColor: '#30d158',
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
    },
    acceptBtnText: {
        color: '#ffffff',
        fontWeight: '700',
    },
    rejectBtn: {
        flex: 0.3,
        height: 48,
        borderWidth: 1,
        borderColor: '#ff453a',
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
    },
    rejectBtnText: {
        color: '#ff453a',
        fontWeight: '600',
    },
    emptyRes: {
        color: '#a9a9b3',
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        fontStyle: 'italic',
    },
    resItem: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        alignItems: 'center',
        paddingVertical: 10,
        borderBottomWidth: 1,
        borderBottomColor: '#2c2c2e',
    },
    resName: {
        fontSize: 14,
        fontWeight: '800',
        color: '#ffffff',
    },
    resVehicle: {
        color: '#a9a9b3',
        fontSize: 12,
    },
    resStatusText: {
        color: '#30d158',
        fontWeight: '700',
        fontSize: 12,
    },
    resEta: {
        color: '#a9a9b3',
        fontSize: 12,
    },
    backBtn: {
        alignItems: 'center',
        marginVertical: 12,
    },
    backBtnText: {
        color: '#a9a9b3',
        fontWeight: '600',
    },
    modalBg: {
        flex: 1,
        backgroundColor: 'rgba(0, 0, 0, 0.65)',
        justifyContent: 'center',
        padding: SPACING.marginPage,
    },
    modalContent: {
        backgroundColor: '#1c1c1e',
        borderRadius: SPACING.borderRadiusXl,
        padding: SPACING.gutter,
        borderColor: '#2c2c2e',
        borderWidth: 1,
    },
    modalHeader: {
        fontSize: TYPOGRAPHY.fontSize.headlineMd,
        fontWeight: '700',
        color: '#ffffff',
        marginBottom: SPACING.stackLg,
        textAlign: 'center',
    },
    inputWrapper: {
        marginBottom: SPACING.stackMd,
    },
    modalLabel: {
        fontSize: 12,
        color: '#a9a9b3',
        marginBottom: 4,
        fontWeight: '600',
    },
    modalInput: {
        height: 44,
        borderColor: '#3a3a3c',
        borderWidth: 1,
        borderRadius: SPACING.borderRadiusLg,
        color: '#ffffff',
        paddingHorizontal: 12,
        backgroundColor: '#2c2c2e',
    },
    typeRow: {
        flexDirection: 'row',
    },
    saveBtn: {
        height: 48,
        backgroundColor: '#ff453a',
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
        marginTop: SPACING.stackLg,
    },
    saveBtnText: {
        color: '#ffffff',
        fontWeight: '700',
    },
    cancelBtn: {
        marginTop: 12,
        alignItems: 'center',
    },
    cancelBtnText: {
        color: '#a9a9b3',
    },
});
