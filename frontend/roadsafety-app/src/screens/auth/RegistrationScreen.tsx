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
    ActivityIndicator,
} from 'react-native';
import { useAuth } from '../../context/AuthContext';
import { COLORS, SPACING, TYPOGRAPHY } from '../../theme/theme';

export default function RegistrationScreen({ navigation }: any) {
    const { register } = useAuth();
    const [fullName, setFullName] = useState('');
    const [email, setEmail] = useState('');
    const [phone, setPhone] = useState('');
    const [password, setPassword] = useState('');

    // Profile properties
    const [role, setRole] = useState('VEHICLE_OWNER');
    const [bloodGroup, setBloodGroup] = useState('');
    const [medicalInfo, setMedicalInfo] = useState('');
    const [preferredLanguage, setPreferredLanguage] = useState('English');

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const handleRegister = async () => {
        if (!fullName || !email || !phone || !password) {
            setError('Please fill in all mandatory fields.');
            return;
        }
        setError(null);
        setLoading(true);
        try {
            await register({
                fullName: fullName.trim(),
                email: email.trim().toLowerCase(),
                phone: phone.trim(),
                password,
                role,
                bloodGroup: bloodGroup.trim() || undefined,
                medicalInfo: medicalInfo.trim() || undefined,
                preferredLanguage,
            });
            // Verification logic and navigation updates context in App.tsx
        } catch (e: any) {
            setError(e.message || 'Registration failed. Try again.');
        } finally {
            setLoading(false);
        }
    };

    const rolesConfig = __DEV__
        ? [
            { key: 'VEHICLE_OWNER', label: 'Owner' },
            { key: 'BYSTANDER', label: 'Bystander' },
            { key: 'AUTHORITY', label: 'Authority (Dev Mode)' },
        ]
        : [
            { key: 'VEHICLE_OWNER', label: 'Owner' },
            { key: 'BYSTANDER', label: 'Bystander' },
        ];

    return (
        <KeyboardAvoidingView
            behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
            style={styles.container}
        >
            <ScrollView contentContainerStyle={styles.scrollContainer} keyboardShouldPersistTaps="handled">
                <View style={styles.card}>
                    <Text style={styles.cardHeader}>Create Account</Text>

                    {error && <Text style={styles.errorText}>{error}</Text>}

                    {/* Full Name */}
                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Full Name *</Text>
                        <TextInput
                            style={styles.input}
                            placeholder="e.g. Jane Doe"
                            placeholderTextColor={COLORS.outline}
                            value={fullName}
                            onChangeText={(t) => {
                                setFullName(t);
                                setError(null);
                            }}
                        />
                    </View>

                    {/* Email */}
                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Email Address *</Text>
                        <TextInput
                            style={styles.input}
                            placeholder="jane@domain.com"
                            placeholderTextColor={COLORS.outline}
                            value={email}
                            onChangeText={(t) => {
                                setEmail(t);
                                setError(null);
                            }}
                            keyboardType="email-address"
                            autoCapitalize="none"
                            autoCorrect={false}
                        />
                    </View>

                    {/* Phone */}
                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Phone Number *</Text>
                        <TextInput
                            style={styles.input}
                            placeholder="+1 (555) 019-2834"
                            placeholderTextColor={COLORS.outline}
                            value={phone}
                            onChangeText={(t) => {
                                setPhone(t);
                                setError(null);
                            }}
                            keyboardType="phone-pad"
                        />
                    </View>

                    {/* Password */}
                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Password *</Text>
                        <TextInput
                            style={styles.input}
                            placeholder="••••••••"
                            placeholderTextColor={COLORS.outline}
                            value={password}
                            onChangeText={(t) => {
                                setPassword(t);
                                setError(null);
                            }}
                            secureTextEntry
                            autoCapitalize="none"
                            autoCorrect={false}
                        />
                    </View>

                    {/* Role selector */}
                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Registration Role</Text>
                        <View style={styles.roleTabs}>
                            {rolesConfig.map((item) => (
                                <TouchableOpacity
                                    key={item.key}
                                    style={[styles.roleTab, role === item.key && styles.roleActiveTab]}
                                    onPress={() => setRole(item.key)}
                                >
                                    <Text style={[styles.roleText, role === item.key && styles.roleActiveText]}>{item.label}</Text>
                                </TouchableOpacity>
                            ))}
                        </View>
                    </View>

                    {/* Optional Health Details */}
                    <View style={styles.divider} />
                    <Text style={styles.sectionTitle}>Medical details (Optional)</Text>

                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Blood Group</Text>
                        <TextInput
                            style={styles.input}
                            placeholder="e.g. O-, AB+"
                            placeholderTextColor={COLORS.outline}
                            value={bloodGroup}
                            onChangeText={setBloodGroup}
                            autoCapitalize="characters"
                        />
                    </View>

                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Allergies / Critical Info</Text>
                        <TextInput
                            style={styles.input}
                            placeholder="e.g. Penicillin allergy"
                            placeholderTextColor={COLORS.outline}
                            value={medicalInfo}
                            onChangeText={setMedicalInfo}
                        />
                    </View>

                    <TouchableOpacity style={styles.btnPrimary} onPress={handleRegister} disabled={loading}>
                        {loading ? (
                            <ActivityIndicator color={COLORS.onPrimary} size="small" />
                        ) : (
                            <Text style={styles.btnText}>Submit Registration</Text>
                        )}
                    </TouchableOpacity>

                    <TouchableOpacity
                        style={styles.btnSecondary}
                        onPress={() => navigation.navigate('Login')}
                    >
                        <Text style={styles.btnSecondaryText}>
                            Already have an account? <Text style={{ color: COLORS.primaryContainer, fontWeight: '700' }}>Login here</Text>
                        </Text>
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
        marginTop: 20,
        marginBottom: 40,
    },
    cardHeader: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineLg,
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
    roleTabs: {
        flexDirection: 'row',
        justifyContent: 'space-between',
    },
    roleTab: {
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
    roleActiveTab: {
        backgroundColor: COLORS.primary,
        borderColor: COLORS.primary,
    },
    roleText: {
        color: COLORS.onSurfaceVariant,
        fontWeight: '600',
    },
    roleActiveText: {
        color: COLORS.onPrimary,
    },
    divider: {
        height: 1,
        backgroundColor: COLORS.outlineVariant,
        marginVertical: SPACING.stackMd,
    },
    sectionTitle: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        fontWeight: '600',
        color: COLORS.primary,
        marginBottom: SPACING.stackMd,
    },
    btnPrimary: {
        height: SPACING.touchTargetMin,
        backgroundColor: COLORS.primary,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
        marginTop: SPACING.stackMd,
        shadowColor: '#000',
        shadowOpacity: 0.15,
        shadowRadius: 4,
        elevation: 4,
    },
    btnText: {
        color: COLORS.onPrimary,
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyMd,
        fontWeight: '600',
    },
    btnSecondary: {
        marginTop: SPACING.stackMd,
        alignItems: 'center',
    },
    btnSecondaryText: {
        color: COLORS.onSurfaceVariant,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
    },
    errorText: {
        color: COLORS.error,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        marginBottom: SPACING.stackMd,
        textAlign: 'center',
        fontWeight: '600',
    },
});
