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
    Switch,
} from 'react-native';
import { emergencyContactApi } from '../../api/emergencyContactApi';
import { EmergencyContact } from '../../types';
import { COLORS, SPACING, TYPOGRAPHY } from '../../theme/theme';

export default function EmergencyContactsScreen({ navigation }: any) {
    const [contacts, setContacts] = useState<EmergencyContact[]>([]);
    const [loading, setLoading] = useState(false);
    const [modalVisible, setModalVisible] = useState(false);

    // Form states
    const [name, setName] = useState('');
    const [relationship, setRelationship] = useState('');
    const [phone, setPhone] = useState('');
    const [isPrimary, setIsPrimary] = useState(false);
    const [submitting, setSubmitting] = useState(false);

    const fetchContacts = async () => {
        setLoading(true);
        try {
            const data = await emergencyContactApi.getAllContacts();
            setContacts(data);
        } catch (e: any) {
            Alert.alert('Error', e.message || 'Failed to fetch emergency contacts.');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchContacts();
    }, []);

    const handleCreate = async () => {
        if (!name || !relationship || !phone) {
            Alert.alert('Validation Error', 'Please enter Name, Relationship, and Phone.');
            return;
        }
        setSubmitting(true);
        try {
            await emergencyContactApi.createContact({
                name: name.trim(),
                relationship: relationship.trim(),
                phone: phone.trim(),
                isPrimary,
            });
            Alert.alert('Success', 'Emergency contact added.');
            setModalVisible(false);
            setName('');
            setRelationship('');
            setPhone('');
            setIsPrimary(false);
            fetchContacts();
        } catch (e: any) {
            Alert.alert('Error', e.message || 'Failed to add emergency contact.');
        } finally {
            setSubmitting(false);
        }
    };

    const handleDelete = async (id?: number) => {
        if (!id) return;
        Alert.alert(
            'Confirm Delete',
            'Are you sure you want to remove this emergency contact?',
            [
                { text: 'Cancel', style: 'cancel' },
                {
                    text: 'Delete',
                    style: 'destructive',
                    onPress: async () => {
                        try {
                            await emergencyContactApi.deleteContact(id);
                            fetchContacts();
                        } catch (e: any) {
                            Alert.alert('Error', e.message || 'Failed to delete contact.');
                        }
                    },
                },
            ]
        );
    };

    const renderContactItem = ({ item }: { item: EmergencyContact }) => {
        return (
            <View style={styles.contactCard}>
                <View style={styles.contactInfo}>
                    <View style={styles.contactTitleRow}>
                        <Text style={styles.contactName}>{item.name}</Text>
                        {item.isPrimary && (
                            <View style={styles.primaryBadge}>
                                <Text style={styles.primaryText}>Primary</Text>
                            </View>
                        )}
                    </View>
                    <Text style={styles.contactDetails}>
                        {item.relationship} • {item.phone}
                    </Text>
                </View>
                <TouchableOpacity style={styles.deleteBtn} onPress={() => handleDelete(item.id)}>
                    <Text style={styles.deleteBtnText}>Delete</Text>
                </TouchableOpacity>
            </View>
        );
    };

    return (
        <SafeAreaView style={styles.container}>
            <View style={styles.header}>
                <Text style={styles.title}>Emergency Contacts</Text>
                <TouchableOpacity style={styles.addBtn} onPress={() => setModalVisible(true)}>
                    <Text style={styles.addBtnText}>+ Add</Text>
                </TouchableOpacity>
            </View>

            {loading ? (
                <ActivityIndicator color={COLORS.primary} size="large" style={styles.loader} />
            ) : (
                <FlatList
                    data={contacts}
                    keyExtractor={(item, index) => item.id?.toString() || index.toString()}
                    renderItem={renderContactItem}
                    contentContainerStyle={styles.listContainer}
                    ListEmptyComponent={
                        <View style={styles.emptyContainer}>
                            <Text style={styles.emptyText}>No emergency contacts found.</Text>
                            <Text style={styles.emptySubText}>
                                Identify contacts (e.g. family members, insurance brokers) who should receive automated alerts during safety incidents.
                            </Text>
                        </View>
                    }
                />
            )}

            {/* Add Contact Modal */}
            <Modal visible={modalVisible} animationType="slide" transparent>
                <View style={styles.modalBg}>
                    <View style={styles.modalContent}>
                        <Text style={styles.modalHeader}>Add Emergency Contact</Text>

                        <View style={styles.inputWrapper}>
                            <Text style={styles.label}>Contact Name *</Text>
                            <TextInput
                                style={styles.input}
                                placeholder="e.g. John Doe"
                                placeholderTextColor={COLORS.outline}
                                value={name}
                                onChangeText={setName}
                            />
                        </View>

                        <View style={styles.inputWrapper}>
                            <Text style={styles.label}>Relationship *</Text>
                            <TextInput
                                style={styles.input}
                                placeholder="e.g. Spouse, Father, Agent"
                                placeholderTextColor={COLORS.outline}
                                value={relationship}
                                onChangeText={setRelationship}
                            />
                        </View>

                        <View style={styles.inputWrapper}>
                            <Text style={styles.label}>Phone Number *</Text>
                            <TextInput
                                style={styles.input}
                                placeholder="e.g. +1 555-019-2834"
                                placeholderTextColor={COLORS.outline}
                                value={phone}
                                onChangeText={phoneText => {
                                    setPhone(phoneText);
                                }}
                                keyboardType="phone-pad"
                            />
                        </View>

                        <View style={styles.switchWrapper}>
                            <Text style={styles.label}>Set as Primary Contact</Text>
                            <Switch
                                value={isPrimary}
                                onValueChange={setIsPrimary}
                                trackColor={{ false: COLORS.outlineVariant, true: COLORS.primary }}
                            />
                        </View>

                        <TouchableOpacity
                            style={styles.saveBtn}
                            onPress={handleCreate}
                            disabled={submitting}
                        >
                            {submitting ? (
                                <ActivityIndicator color={COLORS.onPrimary} size="small" />
                            ) : (
                                <Text style={styles.saveBtnText}>Save Contact</Text>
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
    contactCard: {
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
    contactInfo: {
        flex: 1,
    },
    contactTitleRow: {
        flexDirection: 'row',
        alignItems: 'center',
    },
    contactName: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.bodyLg,
        fontWeight: '700',
        color: COLORS.primary,
    },
    primaryBadge: {
        backgroundColor: COLORS.primaryContainer,
        paddingHorizontal: 6,
        paddingVertical: 2,
        borderRadius: SPACING.borderRadiusSm,
        marginLeft: 8,
    },
    primaryText: {
        color: COLORS.onPrimaryContainer,
        fontSize: TYPOGRAPHY.fontSize.labelSm - 2,
        fontWeight: '700',
    },
    contactDetails: {
        fontFamily: TYPOGRAPHY.fontFamily,
        fontSize: TYPOGRAPHY.fontSize.labelLg,
        color: COLORS.onSurfaceVariant,
        marginTop: 4,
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
    switchWrapper: {
        flexDirection: 'row',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: SPACING.stackLg,
        paddingHorizontal: 4,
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
