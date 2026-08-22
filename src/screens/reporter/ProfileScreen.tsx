import React, { useState } from 'react';
import {
    StyleSheet,
    Text,
    View,
    TextInput,
    TouchableOpacity,
    ScrollView,
    ActivityIndicator,
    SafeAreaView,
    Alert,
} from 'react-native';
import { useAuth } from '../../context/AuthContext';
import { profileApi } from '../../api/profileApi';
import { COLORS, SPACING, TYPOGRAPHY } from '../../theme/theme';

export default function ProfileScreen({ navigation }: any) {
    const { user, updateUser } = useAuth();
    const [fullName, setFullName] = useState(user?.fullName || '');
    const [phone, setPhone] = useState(user?.phone || '');
    const [bloodGroup, setBloodGroup] = useState(user?.bloodGroup || '');
    const [medicalInfo, setMedicalInfo] = useState(user?.medicalInfo || '');
    const [preferredLanguage, setPreferredLanguage] = useState(user?.preferredLanguage || 'English');

    const [loading, setLoading] = useState(false);
    const [success, setSuccess] = useState(false);

    const handleUpdateProfile = async () => {
        if (!fullName || !phone) {
            Alert.alert('Validation Error', 'Full Name and Phone are mandatory.');
            return;
        }
        setLoading(true);
        setSuccess(false);
        try {
            const updated = await profileApi.updateProfile({
                fullName,
                phone,
                bloodGroup: bloodGroup.toUpperCase(),
                medicalInfo,
                preferredLanguage,
            });
            updateUser(updated);
            setSuccess(true);
            Alert.alert('Success', 'Profile updated successfully.');
        } catch (e: any) {
            Alert.alert('Error', e.message || 'Failed to update profile.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <SafeAreaView style={styles.container}>
            <ScrollView contentContainerStyle={styles.scrollContainer} keyboardShouldPersistTaps="handled">
                <View style={styles.card}>
                    <Text style={styles.header}>My Safety Profile</Text>

                    {success && (
                        <View style={styles.successBox}>
                            <Text style={styles.successText}>✔ Changes saved successfully</Text>
                        </View>
                    )}

                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Full Name</Text>
                        <TextInput
                            style={styles.input}
                            value={fullName}
                            onChangeText={(t) => {
                                setFullName(t);
                                setSuccess(false);
                            }}
                        />
                    </View>

                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Email Address (Read-Only)</Text>
                        <TextInput
                            style={[styles.input, styles.readOnlyInput]}
                            value={user?.email}
                            editable={false}
                        />
                    </View>

                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Phone Number</Text>
                        <TextInput
                            style={styles.input}
                            value={phone}
                            onChangeText={(t) => {
                                setPhone(t);
                                setSuccess(false);
                            }}
                            keyboardType="phone-pad"
                        />
                    </View>

                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>User Role (Read-Only)</Text>
                        <TextInput
                            style={[styles.input, styles.readOnlyInput]}
                            value={user?.role}
                            editable={false}
                        />
                    </View>

                    <View style={styles.divider} />
                    <Text style={styles.sectionHeader}>Emergency Incident Medical Data</Text>

                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Blood Group</Text>
                        <TextInput
                            style={styles.input}
                            placeholder="e.g. O+, A-"
                            value={bloodGroup}
                            onChangeText={(t) => {
                                setBloodGroup(t);
                                setSuccess(false);
                            }}
                            autoCapitalize="characters"
                        />
                    </View>

                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Allergies / Chronic Conditions</Text>
                        <TextInput
                            style={[styles.input, { height: 80 }]}
                            placeholder="e.g. Penicillin allergy, diabetic"
                            multiline
                            numberOfLines={3}
                            value={medicalInfo}
                            onChangeText={(t) => {
                                setMedicalInfo(t);
                                setSuccess(false);
                            }}
                        />
                    </View>

                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Preferred Language</Text>
                        <View style={styles.languageRow}>
                            {['English', 'Spanish', 'French'].map((lang) => (
                                <TouchableOpacity
                                    key={lang}
                                    style={[styles.langBtn, preferredLanguage === lang && styles.langBtnActive]}
                                    onPress={() => {
                                        setPreferredLanguage(lang);
                                        setSuccess(false);
                                    }}
                                >
                                    <Text style={[styles.langText, preferredLanguage === lang && styles.langTextActive]}>
                                        {lang}
                                    </Text>
                                </TouchableOpacity>
                            ))}
                        </View>
                    </View>

                    <TouchableOpacity style={styles.btnPrimary} onPress={handleUpdateProfile} disabled={loading}>
                        {loading ? (
                            <ActivityIndicator color={COLORS.onPrimary} size="small" />
                        ) : (
                            <Text style={styles.btnText}>Save Profile Changes</Text>
                        )}
                    </TouchableOpacity>

                    <TouchableOpacity style={styles.btnBack} onPress={() => navigation.goBack()}>
                        <Text style={styles.btnBackText}>Go Back</Text>
                    </TouchableOpacity>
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
        marginBottom: 20,
    },
    header: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineLg,
        fontWeight: '700',
        color: COLORS.primary,
        marginBottom: SPACING.stackLg,
        textAlign: 'center',
    },
    successBox: {
        backgroundColor: '#d4edda',
        padding: SPACING.stackSm,
        borderRadius: SPACING.borderRadiusLg,
        marginBottom: SPACING.stackMd,
    },
    successText: {
        color: '#155724',
        textAlign: 'center',
        fontWeight: '600',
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
    readOnlyInput: {
        backgroundColor: COLORS.surfaceVariant,
        borderColor: COLORS.outlineVariant,
        color: COLORS.onSurfaceVariant,
        opacity: 0.8,
    },
    divider: {
        height: 1,
        backgroundColor: COLORS.outlineVariant,
        marginVertical: SPACING.stackLg,
    },
    sectionHeader: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '700',
        color: COLORS.primary,
        marginBottom: SPACING.stackMd,
    },
    languageRow: {
        flexDirection: 'row',
        justifyContent: 'space-between',
    },
    langBtn: {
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
    langBtnActive: {
        backgroundColor: COLORS.primary,
        borderColor: COLORS.primary,
    },
    langText: {
        color: COLORS.onSurfaceVariant,
        fontWeight: '600',
    },
    langTextActive: {
        color: COLORS.onPrimary,
    },
    btnPrimary: {
        height: SPACING.touchTargetMin,
        backgroundColor: COLORS.primary,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
        marginTop: SPACING.stackLg,
    },
    btnText: {
        color: COLORS.onPrimary,
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        fontWeight: '600',
    },
    btnBack: {
        marginTop: SPACING.stackMd,
        alignItems: 'center',
    },
    btnBackText: {
        color: COLORS.onSurfaceVariant,
        fontWeight: '600',
    },
});
