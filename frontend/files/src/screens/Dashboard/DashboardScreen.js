import React from 'react';
import { Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import PropTypes from 'prop-types';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { APP_INFO } from '../../constants/options';
import { usePatients } from '../../context/PatientsContext';
import { ROUTES } from '../../navigation/routes';
import { BORDER_RADIUS, COLORS, SHADOWS, SIZES, SPACING, TYPOGRAPHY } from '../../theme';

export default function DashboardScreen({ navigation }) {
  const { patients } = usePatients();

  const handleLogout = () => {
    navigation.replace(ROUTES.LOGIN);
  };

  return (
    <SafeAreaView style={styles.safeArea}>
      <View style={styles.header}>
        <View style={styles.greetingContainer}>
          <Text style={styles.greetingLabel}>Olá, boas-vindas</Text>
          <Text style={styles.professionalName}>{APP_INFO.MOCK_PROFESSIONAL_NAME}</Text>
          <Text style={styles.professionalRole}>{APP_INFO.MOCK_PROFESSIONAL_ROLE}</Text>
        </View>

        <Pressable
          onPress={handleLogout}
          accessibilityRole="button"
          accessibilityLabel="Sair da conta"
          style={({ pressed }) => [styles.logoutButton, pressed && styles.logoutPressed]}
        >
          <Ionicons name="log-out-outline" size={SIZES.ICON_SM} color={COLORS.SURFACE} />
          <Text style={styles.logoutText}>Sair</Text>
        </Pressable>
      </View>

      <ScrollView contentContainerStyle={styles.content}>
        <Text style={styles.sectionTitle}>Acesso rápido</Text>

        <View style={styles.cardsContainer}>
          <Pressable
            onPress={() => navigation.navigate(ROUTES.AGENDA)}
            accessibilityRole="button"
            accessibilityLabel="Abrir Agenda"
            style={({ pressed }) => [styles.menuCard, pressed && styles.menuCardPressed]}
          >
            <View style={styles.iconWrapper}>
              <Ionicons name="calendar-outline" size={SIZES.ICON_XL} color={COLORS.PRIMARY} />
            </View>
            <Text style={styles.cardTitle}>Agenda</Text>
            <Text style={styles.cardSubtitle}>Consultas e horários do consultório</Text>
          </Pressable>

          <Pressable
            onPress={() => navigation.navigate(ROUTES.PATIENTS_LIST)}
            accessibilityRole="button"
            accessibilityLabel="Abrir lista de Pacientes"
            style={({ pressed }) => [styles.menuCard, pressed && styles.menuCardPressed]}
          >
            <View style={[styles.iconWrapper, styles.iconWrapperSupport]}>
              <Ionicons name="people-outline" size={SIZES.ICON_XL} color={COLORS.PRIMARY} />
            </View>
            <Text style={styles.cardTitle}>Pacientes</Text>
            <Text style={styles.cardSubtitle}>
              {patients.length} {patients.length === 1 ? 'paciente cadastrado' : 'pacientes cadastrados'}
            </Text>
          </Pressable>
        </View>
      </ScrollView>
    </SafeAreaView>
  );
}

DashboardScreen.propTypes = {
  navigation: PropTypes.shape({
    navigate: PropTypes.func.isRequired,
    replace: PropTypes.func.isRequired,
  }).isRequired,
};

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: COLORS.BACKGROUND,
  },
  header: {
    backgroundColor: COLORS.PRIMARY,
    paddingHorizontal: SPACING.LG,
    paddingVertical: SPACING.LG,
    borderBottomLeftRadius: BORDER_RADIUS.LG,
    borderBottomRightRadius: BORDER_RADIUS.LG,
    flexDirection: 'row',
    alignItems: 'flex-start',
    justifyContent: 'space-between',
  },
  greetingContainer: {
    flex: 1,
    marginRight: SPACING.SM,
  },
  greetingLabel: {
    ...TYPOGRAPHY.BODY_SM,
    color: COLORS.SUPPORT,
  },
  professionalName: {
    ...TYPOGRAPHY.TITLE_MD,
    color: COLORS.SURFACE,
    marginTop: SPACING.XXS,
  },
  professionalRole: {
    ...TYPOGRAPHY.CAPTION,
    color: COLORS.SUPPORT,
    marginTop: SPACING.XXS,
  },
  logoutButton: {
    minHeight: SIZES.MIN_TOUCH_SIZE,
    minWidth: SIZES.MIN_TOUCH_SIZE,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: SPACING.SM,
    borderRadius: BORDER_RADIUS.MD,
    borderWidth: SIZES.BORDER_THIN,
    borderColor: COLORS.SECONDARY,
  },
  logoutPressed: {
    backgroundColor: COLORS.SECONDARY,
  },
  logoutText: {
    ...TYPOGRAPHY.LABEL,
    color: COLORS.SURFACE,
    marginLeft: SPACING.XXS,
  },
  content: {
    padding: SPACING.LG,
  },
  sectionTitle: {
    ...TYPOGRAPHY.TITLE_SM,
    marginBottom: SPACING.MD,
  },
  cardsContainer: {
    gap: SPACING.MD,
  },
  menuCard: {
    backgroundColor: COLORS.SURFACE,
    borderRadius: BORDER_RADIUS.LG,
    borderWidth: SIZES.BORDER_THIN,
    borderColor: COLORS.SECONDARY,
    padding: SPACING.XL,
    alignItems: 'center',
    ...SHADOWS.CARD,
  },
  menuCardPressed: {
    backgroundColor: COLORS.SUPPORT,
  },
  iconWrapper: {
    width: SIZES.AVATAR_LG + SPACING.MD,
    height: SIZES.AVATAR_LG + SPACING.MD,
    borderRadius: BORDER_RADIUS.LG,
    backgroundColor: COLORS.BACKGROUND,
    borderWidth: SIZES.BORDER_THIN,
    borderColor: COLORS.SECONDARY,
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: SPACING.MD,
  },
  iconWrapperSupport: {
    backgroundColor: COLORS.SUPPORT,
  },
  cardTitle: {
    ...TYPOGRAPHY.TITLE_MD,
    color: COLORS.PRIMARY,
    marginBottom: SPACING.XXS,
  },
  cardSubtitle: {
    ...TYPOGRAPHY.BODY_SM,
    color: COLORS.TEXT_SECONDARY,
    textAlign: 'center',
  },
});
