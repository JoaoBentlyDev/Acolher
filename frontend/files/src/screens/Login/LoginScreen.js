import React, { useState } from 'react';
import {
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import PropTypes from 'prop-types';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { Button, Card, Input } from '../../components';
import { APP_INFO } from '../../constants/options';
import { ROUTES } from '../../navigation/routes';
import { BORDER_RADIUS, COLORS, SIZES, SPACING, TYPOGRAPHY } from '../../theme';

export default function LoginScreen({ navigation }) {
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [mostrarSenha, setMostrarSenha] = useState(false);

  const handleLogin = () => {
    // INTEGRAÇÃO FUTURA: substituir a navegação direta abaixo por uma chamada
    // assíncrona ao serviço de autenticação (ex.: authService.login(email, senha)),
    // armazenando o token e os dados do profissional no contexto de sessão.
    navigation.replace(ROUTES.DASHBOARD);
  };

  return (
    <SafeAreaView style={styles.safeArea}>
      <KeyboardAvoidingView
        style={styles.flex}
        behavior={Platform.OS === 'ios' ? 'padding' : undefined}
      >
        <ScrollView
          contentContainerStyle={styles.scrollContent}
          keyboardShouldPersistTaps="handled"
        >
          <View style={styles.brandContainer}>
            <View style={styles.logoBadge}>
              <Ionicons name="leaf-outline" size={SIZES.ICON_XL} color={COLORS.SURFACE} />
            </View>
            <Text style={styles.appName}>{APP_INFO.NAME}</Text>
            <Text style={styles.appSubtitle}>{APP_INFO.SUBTITLE}</Text>
          </View>

          <Card style={styles.formCard}>
            <Text style={styles.formTitle}>Acesso ao consultório</Text>
            <Text style={styles.formDescription}>
              Informe suas credenciais para gerenciar seus pacientes.
            </Text>

            <Input
              label="E-mail"
              value={email}
              onChangeText={setEmail}
              placeholder="profissional@consultorio.com"
              keyboardType="email-address"
              autoCapitalize="none"
              leftIconName="mail-outline"
              accessibilityLabel="Campo de e-mail"
            />

            <Input
              label="Senha"
              value={senha}
              onChangeText={setSenha}
              placeholder="Digite sua senha"
              secureTextEntry={!mostrarSenha}
              autoCapitalize="none"
              leftIconName="lock-closed-outline"
              rightIconName={mostrarSenha ? 'eye-off-outline' : 'eye-outline'}
              onRightIconPress={() => setMostrarSenha((prev) => !prev)}
              rightIconLabel={mostrarSenha ? 'Ocultar senha' : 'Mostrar senha'}
              accessibilityLabel="Campo de senha"
            />

            <Button
              title="Entrar"
              onPress={handleLogin}
              variant="primary"
              iconName="log-in-outline"
              style={styles.submitButton}
            />
          </Card>
        </ScrollView>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}

LoginScreen.propTypes = {
  navigation: PropTypes.shape({
    replace: PropTypes.func.isRequired,
  }).isRequired,
};

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: COLORS.BACKGROUND,
  },
  flex: {
    flex: 1,
  },
  scrollContent: {
    flexGrow: 1,
    justifyContent: 'center',
    padding: SPACING.LG,
  },
  brandContainer: {
    alignItems: 'center',
    marginBottom: SPACING.XL,
  },
  logoBadge: {
    width: SIZES.AVATAR_LG + SPACING.MD,
    height: SIZES.AVATAR_LG + SPACING.MD,
    borderRadius: BORDER_RADIUS.LG,
    backgroundColor: COLORS.PRIMARY,
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: SPACING.SM,
  },
  appName: {
    ...TYPOGRAPHY.TITLE_LG,
    color: COLORS.PRIMARY,
  },
  appSubtitle: {
    ...TYPOGRAPHY.BODY_SM,
    color: COLORS.TEXT_SECONDARY,
    marginTop: SPACING.XXS,
    textAlign: 'center',
  },
  formCard: {
    padding: SPACING.LG,
  },
  formTitle: {
    ...TYPOGRAPHY.TITLE_SM,
    marginBottom: SPACING.XXS,
  },
  formDescription: {
    ...TYPOGRAPHY.BODY_SM,
    color: COLORS.TEXT_SECONDARY,
    marginBottom: SPACING.LG,
  },
  submitButton: {
    marginTop: SPACING.XS,
  },
});
