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

export default function LoginScreen({ navigation }: any) {
    const { login } = useAuth();
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const handleLogin = async () => {
        if (!email || !password) {
            setError('Please fill in all fields.');
            return;
        }
        if (__DEV__) {
            console.log('[AUTH] login submit', { email: email.trim() });
        }
        setError(null);
        setLoading(true);
        try {
            await login({ email: email.trim(), password });
            // Navigation is handled automatically by auth state change in App.tsx
        } catch (e: any) {
            setError(e.message || 'Login failed. Please check credentials.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <KeyboardAvoidingView
            behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
            style={styles.container}
        >
            <ScrollView contentContainerStyle={styles.scrollContainer} keyboardShouldPersistTaps="handled">
                {/* Upper Brand Section */}
                <View style={styles.brandContainer}>
                    <View style={styles.logoBubble}>
                        <Text style={styles.logoText}>🛡️</Text>
                    </View>
                    <Text style={styles.title}>Road Safety Guardian AI</Text>
                    <Text style={styles.tagline}>Faster Reporting. Smarter Response.</Text>
                </View>

                {/* Input Fields Card */}
                <View style={styles.card}>
                    <Text style={styles.cardHeader}>Log In Account</Text>

                    {error && <Text style={styles.errorText}>{error}</Text>}

                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Email Address</Text>
                        <TextInput
                            style={styles.input}
                            placeholder="e.g. john@domain.com"
                            placeholderTextColor={COLORS.outline}
                            value={email}
                            onChangeText={(text) => {
                                setEmail(text);
                                setError(null);
                            }}
                            keyboardType="email-address"
                            autoCapitalize="none"
                            autoCorrect={false}
                        />
                    </View>

                    <View style={styles.inputWrapper}>
                        <Text style={styles.label}>Password</Text>
                        <TextInput
                            style={styles.input}
                            placeholder="••••••••"
                            placeholderTextColor={COLORS.outline}
                            value={password}
                            onChangeText={(text) => {
                                setPassword(text);
                                setError(null);
                            }}
                            secureTextEntry
                            autoCapitalize="none"
                            autoCorrect={false}
                        />
                    </View>

                    <TouchableOpacity style={styles.btnPrimary} onPress={handleLogin} disabled={loading}>
                        {loading ? (
                            <ActivityIndicator color={COLORS.onPrimary} size="small" />
                        ) : (
                            <Text style={styles.btnText}>Log In</Text>
                        )}
                    </TouchableOpacity>

                    <TouchableOpacity
                        style={styles.btnSecondary}
                        onPress={() => navigation.navigate('Register')}
                    >
                        <Text style={styles.btnSecondaryText}>
                            Don't have an account? <Text style={{ color: COLORS.primaryContainer, fontWeight: '700' }}>Register here</Text>
                        </Text>
                    </TouchableOpacity>
                </View>

                {/* Role Demo Helper callouts to help testing during review */}
                {__DEV__ && (
                    <View style={styles.helperCard}>
                        <Text style={styles.helperTitle}>[TEST MODE] Quick Test Credentials Guide:</Text>
                        <Text style={styles.helperBody}>
                            • Emergency Reporter: Register free or use standard email (VEHICLE_OWNER/BYSTANDER).{"\n"}
                            • Control Center Authority: Login with an email having role AUTHORITY.
                        </Text>
                    </View>
                )}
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
    brandContainer: {
        alignItems: 'center',
        marginBottom: SPACING.stackLg,
    },
    logoBubble: {
        width: 80,
        height: 80,
        borderRadius: 40,
        backgroundColor: COLORS.primary,
        alignItems: 'center',
        justifyContent: 'center',
        marginBottom: SPACING.stackSm,
        shadowColor: '#000',
        shadowOpacity: 0.1,
        shadowRadius: 5,
        elevation: 3,
    },
    logoText: {
        fontSize: 40,
    },
    title: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineLg,
        fontWeight: '700',
        color: COLORS.primary,
        textAlign: 'center',
        marginBottom: 4,
    },
    tagline: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurfaceVariant,
        textAlign: 'center',
    },
    card: {
        backgroundColor: '#ffffff',
        borderRadius: SPACING.borderRadiusXl,
        padding: SPACING.gutter,
        shadowColor: '#000',
        shadowOpacity: 0.05,
        shadowRadius: 10,
        elevation: 2,
        marginBottom: SPACING.stackMd,
    },
    cardHeader: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.headlineMd,
        fontWeight: '600',
        color: COLORS.primary,
        marginBottom: SPACING.stackMd,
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
    btnPrimary: {
        height: SPACING.touchTargetMin,
        backgroundColor: COLORS.primary,
        borderRadius: SPACING.borderRadiusLg,
        alignItems: 'center',
        justifyContent: 'center',
        marginTop: SPACING.stackSm,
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
        textAlign: 'center',
    },
    errorText: {
        color: COLORS.error,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        marginBottom: SPACING.stackMd,
        textAlign: 'center',
        fontWeight: '600',
    },
    helperCard: {
        backgroundColor: COLORS.surfaceContainerLow,
        borderWidth: 1,
        borderColor: COLORS.surfaceVariant,
        padding: SPACING.stackSm,
        borderRadius: SPACING.borderRadiusLg,
        opacity: 0.95,
    },
    helperTitle: {
        fontWeight: '600',
        fontSize: TYPOGRAPHY.fontSize.labelSm,
        color: COLORS.onSurfaceVariant,
        marginBottom: 4,
    },
    helperBody: {
        fontSize: TYPOGRAPHY.fontSize.labelSm - 1,
        color: COLORS.onSurfaceVariant,
        lineHeight: 16,
    },
});
