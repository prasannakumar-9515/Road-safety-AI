import React, { useEffect, useState } from 'react';
import {
    StyleSheet,
    Text,
    View,
    TouchableOpacity,
    SafeAreaView,
    Alert,
    ActivityIndicator,
} from 'react-native';
import MapView, { Marker } from 'react-native-maps';
import * as Location from 'expo-location';
import { COLORS, SPACING, TYPOGRAPHY } from '../../../theme/theme';

export default function GpsLocationConfirmationScreen({ route, navigation }: any) {
    const {
        vehicleId,
        vehicleNumber,
        vehicleDetails,
        ownerName,
        emergencyType,
        photoUri,
        audioUri,
    } = route.params || {};

    const [location, setLocation] = useState<Location.LocationObject | null>(null);
    const [mapRegion, setMapRegion] = useState<any>(null);
    const [errorMsg, setErrorMsg] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        (async () => {
            let { status } = await Location.requestForegroundPermissionsAsync();
            if (status !== 'granted') {
                setErrorMsg('Permission to access location was denied. Using default coordinates.');
                // Fallback coordinates
                const fallbackRegion = {
                    latitude: 12.9715987,
                    longitude: 77.5945627,
                    latitudeDelta: 0.015,
                    longitudeDelta: 0.015,
                };
                setMapRegion(fallbackRegion);
                setLoading(false);
                return;
            }

            try {
                let loc = await Location.getCurrentPositionAsync({});
                setLocation(loc);
                setMapRegion({
                    latitude: loc.coords.latitude,
                    longitude: loc.coords.longitude,
                    latitudeDelta: 0.012,
                    longitudeDelta: 0.012,
                });
            } catch (err) {
                setErrorMsg('Error getting current location. Standard coordinates applied.');
                setMapRegion({
                    latitude: 12.9715987,
                    longitude: 77.5945627,
                    latitudeDelta: 0.015,
                    longitudeDelta: 0.015,
                });
            } finally {
                setLoading(false);
            }
        })();
    }, []);

    const handleNext = () => {
        if (!mapRegion) {
            Alert.alert('Map Unloaded', 'Please wait until coordinate pin resolves.');
            return;
        }
        navigation.navigate('ReviewSubmit', {
            vehicleId,
            vehicleNumber,
            vehicleDetails,
            ownerName,
            emergencyType,
            photoUri,
            audioUri,
            latitude: mapRegion.latitude,
            longitude: mapRegion.longitude,
        });
    };

    const handleRegionChange = (region: any) => {
        // If user pans the map, update the coordinates of the emergency pin
        setMapRegion(region);
    };

    return (
        <SafeAreaView style={styles.container}>
            <View style={styles.cardHeader}>
                <View style={styles.stepIndicator}>
                    <Text style={styles.stepText}>Step 4 of 5</Text>
                    <View style={styles.progressBar}>
                        <View style={[styles.progressFill, { width: '80%' }]} />
                    </View>
                </View>
                <Text style={styles.header}>Confirm GPS Location</Text>
                <Text style={styles.subHeader}>
                    Drag the map so the pin lies exactly at the center of the accident spot.
                </Text>
            </View>

            {loading ? (
                <View style={styles.loaderContainer}>
                    <ActivityIndicator color={COLORS.primary} size="large" />
                    <Text style={styles.loaderText}>Acquiring GPS Satellite Signal...</Text>
                </View>
            ) : (
                <View style={styles.mapContainer}>
                    <MapView
                        style={styles.map}
                        initialRegion={mapRegion}
                        onRegionChangeComplete={handleRegionChange}
                    >
                        <Marker
                            coordinate={{
                                latitude: mapRegion?.latitude || 12.9715987,
                                longitude: mapRegion?.longitude || 77.5945627,
                            }}
                            title="Incident Location"
                            description="Dispatches will target this spot"
                            pinColor={COLORS.secondary}
                        />
                    </MapView>

                    <View style={styles.pinOverlay}>
                        <Text style={styles.overlayIcon}>📍</Text>
                        <Text style={styles.overlayText}>Target Spot Center</Text>
                    </View>
                </View>
            )}

            {errorMsg && <Text style={styles.errorBanner}>{errorMsg}</Text>}

            <View style={styles.footer}>
                <TouchableOpacity style={styles.btnPrimary} onPress={handleNext} disabled={loading}>
                    <Text style={styles.btnPrimaryText}>Lock Location & Continue</Text>
                </TouchableOpacity>
                <TouchableOpacity style={styles.btnBack} onPress={() => navigation.goBack()}>
                    <Text style={styles.btnBackText}>Go Back</Text>
                </TouchableOpacity>
            </View>
        </SafeAreaView>
    );
}

const styles = StyleSheet.create({
    container: {
        flex: 1,
        backgroundColor: COLORS.background,
    },
    cardHeader: {
        backgroundColor: '#ffffff',
        padding: SPACING.marginPage,
        borderBottomWidth: 1,
        borderBottomColor: COLORS.outlineVariant,
    },
    stepIndicator: {
        marginBottom: SPACING.stackSm,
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
    },
    subHeader: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurfaceVariant,
        lineHeight: 18,
    },
    loaderContainer: {
        flex: 1,
        alignItems: 'center',
        justifyContent: 'center',
    },
    loaderText: {
        marginTop: 12,
        color: COLORS.onSurfaceVariant,
        fontWeight: '600',
    },
    mapContainer: {
        flex: 1,
        position: 'relative',
    },
    map: {
        ...StyleSheet.absoluteFill,
    },
    pinOverlay: {
        position: 'absolute',
        top: '44%',
        left: '38%',
        backgroundColor: 'rgba(0, 0, 0, 0.75)',
        paddingVertical: 6,
        paddingHorizontal: 12,
        borderRadius: SPACING.borderRadiusLg,
        flexDirection: 'row',
        alignItems: 'center',
        elevation: 4,
    },
    overlayIcon: {
        fontSize: 16,
        marginRight: 4,
    },
    overlayText: {
        color: '#ffffff',
        fontWeight: '700',
        fontSize: 11,
    },
    errorBanner: {
        backgroundColor: '#fff3cd',
        color: '#856404',
        padding: 8,
        textAlign: 'center',
        fontWeight: '600',
        fontSize: 12,
    },
    footer: {
        backgroundColor: '#ffffff',
        padding: SPACING.marginPage,
        borderTopWidth: 1,
        borderTopColor: COLORS.outlineVariant,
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
