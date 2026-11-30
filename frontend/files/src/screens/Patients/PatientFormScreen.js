import React, { useCallback, useEffect, useRef } from 'react';
import {
  Alert,
  KeyboardAvoidingView,
  LayoutAnimation,
  Platform,
  ScrollView,
  StyleSheet,
  Text,
  UIManager,
  View,
} from 'react-native';
import PropTypes from 'prop-types';
import { SafeAreaView } from 'react-native-safe-area-context';
import {
  Badge,
  Button,
  Card,
  DateField,
  Header,
  Input,
  RadioGroup,
  SelectField,
} from '../../components';
import {
  ESCOLARIDADE_OPTIONS,
  SEXO_OPTIONS,
  SIM_NAO_OPTIONS,
} from '../../constants/options';
import { usePatients } from '../../context/PatientsContext';
import { usePatientForm } from '../../hooks/usePatientForm';
import { COLORS, SIZES, SPACING, TYPOGRAPHY } from '../../theme';

if (Platform.OS === 'android' && UIManager.setLayoutAnimationEnabledExperimental) {
  UIManager.setLayoutAnimationEnabledExperimental(true);
}

// Decisão arquitetural: adotado campo único de endereço (com placeholder orientativo)
// para agilizar o cadastro no celular mantendo total compatibilidade com o modelo de dados.
export default function PatientFormScreen({ navigation, route }) {
  const patientId = route?.params?.patientId || null;
  const { buscarPacientePorId, criarPaciente, atualizarPaciente } = usePatients();

  const existingPatient = patientId ? buscarPacientePorId(patientId) : null;
  const isEditing = Boolean(existingPatient);

  const handleSaveData = useCallback(
    async (payload) => {
      if (isEditing) {
        await atualizarPaciente(existingPatient.id, payload);
        Alert.alert('Sucesso', 'Ficha do paciente atualizada com sucesso.', [
          { text: 'OK', onPress: () => navigation.goBack() },
        ]);
      } else {
        await criarPaciente(payload);
        Alert.alert('Sucesso', 'Paciente cadastrado com sucesso.', [
          { text: 'OK', onPress: () => navigation.goBack() },
        ]);
      }
    },
    [atualizarPaciente, criarPaciente, existingPatient, isEditing, navigation],
  );

  const {
    values,
    errors,
    submitting,
    idadePaciente,
    idadeResponsavel,
    ehMenorDeIdade,
    hasUnsavedChanges,
    setFieldValue,
    handleFieldBlur,
    handleSubmit,
  } = usePatientForm({
    initialPatient: existingPatient,
    onSubmitSuccess: handleSaveData,
  });

  const previousMinorState = useRef(ehMenorDeIdade);

  useEffect(() => {
    if (previousMinorState.current !== ehMenorDeIdade) {
      LayoutAnimation.configureNext(LayoutAnimation.Presets.easeInEaseOut);
      previousMinorState.current = ehMenorDeIdade;
    }
  }, [ehMenorDeIdade]);

  const handleCancel = useCallback(() => {
    if (!hasUnsavedChanges) {
      navigation.goBack();
      return;
    }

    Alert.alert(
      'Descartar alterações?',
      'Existem dados preenchidos que não foram salvos. Deseja realmente cancelar?',
      [
        { text: 'Continuar editando', style: 'cancel' },
        {
          text: 'Descartar',
          style: 'destructive',
          onPress: () => navigation.goBack(),
        },
      ],
    );
  }, [hasUnsavedChanges, navigation]);

  return (
    <SafeAreaView style={styles.safeArea}>
      <Header
        title={isEditing ? 'Editar paciente' : 'Novo paciente'}
        onBack={handleCancel}
      />

      <KeyboardAvoidingView
        style={styles.flex}
        behavior={Platform.OS === 'ios' ? 'padding' : undefined}
      >
        <ScrollView
          contentContainerStyle={styles.scrollContent}
          keyboardShouldPersistTaps="handled"
        >
          <Card style={styles.sectionCard}>
            <View style={styles.sectionHeader}>
              <Text style={styles.sectionTitle}>Dados pessoais</Text>
              {ehMenorDeIdade ? <Badge label="Menor de idade" variant="accent" /> : null}
            </View>

            <Input
              label="Nome completo"
              required
              value={values.nome}
              onChangeText={(text) => setFieldValue('nome', text)}
              onBlur={() => handleFieldBlur('nome')}
              placeholder="Ex.: Ana Paula Souza"
              error={errors.nome}
            />

            <Input
              label="CPF"
              required
              value={values.cpf}
              onChangeText={(text) => setFieldValue('cpf', text)}
              onBlur={() => handleFieldBlur('cpf')}
              placeholder="000.000.000-00"
              keyboardType="numeric"
              error={errors.cpf}
            />

            <Input
              label="RG"
              value={values.rg}
              onChangeText={(text) => setFieldValue('rg', text)}
              onBlur={() => handleFieldBlur('rg')}
              placeholder="00.000.000-0"
              error={errors.rg}
            />

            <DateField
              label="Data de nascimento"
              required
              value={values.dataNascimento}
              onChange={(iso) => {
                setFieldValue('dataNascimento', iso);
              }}
              error={errors.dataNascimento}
              helperText={
                idadePaciente.valido
                  ? `Idade calculada: ${idadePaciente.texto}`
                  : 'A idade será calculada automaticamente.'
              }
            />

            <RadioGroup
              label="Sexo"
              required
              options={SEXO_OPTIONS}
              value={values.sexo}
              onChange={(selected) => setFieldValue('sexo', selected)}
              error={errors.sexo}
            />

            <SelectField
              label="Escolaridade"
              required
              options={ESCOLARIDADE_OPTIONS}
              value={values.escolaridade}
              onSelect={(selected) => setFieldValue('escolaridade', selected)}
              placeholder="Selecione a escolaridade"
              error={errors.escolaridade}
            />
          </Card>

          <Card style={styles.sectionCard}>
            <Text style={styles.sectionTitle}>Contato e endereço</Text>

            <Input
              label="Telefone"
              required
              value={values.telefone}
              onChangeText={(text) => setFieldValue('telefone', text)}
              onBlur={() => handleFieldBlur('telefone')}
              placeholder="(00) 00000-0000"
              keyboardType="phone-pad"
              error={errors.telefone}
            />

            <Input
              label="E-mail"
              value={values.email}
              onChangeText={(text) => setFieldValue('email', text)}
              onBlur={() => handleFieldBlur('email')}
              placeholder="paciente@email.com"
              keyboardType="email-address"
              autoCapitalize="none"
              error={errors.email}
            />

            <Input
              label="Endereço"
              value={values.endereco}
              onChangeText={(text) => setFieldValue('endereco', text)}
              onBlur={() => handleFieldBlur('endereco')}
              placeholder="Rua, nº, complemento, bairro, cidade - UF, CEP"
              error={errors.endereco}
            />
          </Card>

          <Card style={styles.sectionCard}>
            <Text style={styles.sectionTitle}>Informações clínicas</Text>

            <RadioGroup
              label="Passa em médico?"
              options={SIM_NAO_OPTIONS}
              value={values.passaPorMedico}
              onChange={(selected) => setFieldValue('passaPorMedico', selected)}
            />

            {values.passaPorMedico === 'sim' ? (
              <Input
                label="Especialidade ou motivo do acompanhamento médico"
                value={values.detalhesMedico}
                onChangeText={(text) => setFieldValue('detalhesMedico', text)}
                onBlur={() => handleFieldBlur('detalhesMedico')}
                placeholder="Ex.: Psiquiatra, acompanhamento trimestral (opcional)"
              />
            ) : null}

            <RadioGroup
              label="Toma medicação?"
              options={SIM_NAO_OPTIONS}
              value={values.tomaMedicacao}
              onChange={(selected) => setFieldValue('tomaMedicacao', selected)}
            />

            {values.tomaMedicacao === 'sim' ? (
              <Input
                label="Qual(is) medicação(ões)?"
                required
                value={values.detalhesMedicacao}
                onChangeText={(text) => setFieldValue('detalhesMedicacao', text)}
                onBlur={() => handleFieldBlur('detalhesMedicacao')}
                placeholder="Informe nome e dosagem"
                error={errors.detalhesMedicacao}
              />
            ) : null}

            <Input
              label="Motivo da consulta (queixa)"
              required
              multiline
              value={values.motivoConsulta}
              onChangeText={(text) => setFieldValue('motivoConsulta', text)}
              onBlur={() => handleFieldBlur('motivoConsulta')}
              placeholder="Descreva a queixa principal relatada pelo paciente ou responsável..."
              error={errors.motivoConsulta}
            />
          </Card>

          {ehMenorDeIdade ? (
            <Card variant="support" style={styles.sectionCard}>
              <View style={styles.sectionHeader}>
                <Text style={styles.sectionTitle}>Dados do responsável</Text>
                <Badge label="Obrigatório" variant="accent" />
              </View>
              <Text style={styles.minorNotice}>
                Como o paciente tem menos de 18 anos, o cadastro do responsável legal é obrigatório.
              </Text>

              <Input
                label="Nome completo do responsável"
                required
                value={values.responsavel.nome}
                onChangeText={(text) => setFieldValue('responsavel.nome', text)}
                onBlur={() => handleFieldBlur('responsavel.nome')}
                placeholder="Ex.: Maria Clara Silva"
                error={errors['responsavel.nome']}
              />

              <Input
                label="CPF do responsável"
                required
                value={values.responsavel.cpf}
                onChangeText={(text) => setFieldValue('responsavel.cpf', text)}
                onBlur={() => handleFieldBlur('responsavel.cpf')}
                placeholder="000.000.000-00"
                keyboardType="numeric"
                error={errors['responsavel.cpf']}
              />

              <Input
                label="RG do responsável"
                required
                value={values.responsavel.rg}
                onChangeText={(text) => setFieldValue('responsavel.rg', text)}
                onBlur={() => handleFieldBlur('responsavel.rg')}
                placeholder="00.000.000-0"
                error={errors['responsavel.rg']}
              />

              <DateField
                label="Data de nascimento do responsável"
                required
                value={values.responsavel.dataNascimento}
                onChange={(iso) => setFieldValue('responsavel.dataNascimento', iso)}
                error={errors['responsavel.dataNascimento']}
                helperText={
                  idadeResponsavel.valido
                    ? `Idade calculada: ${idadeResponsavel.texto}`
                    : 'Informe a data de nascimento do responsável.'
                }
              />

              <RadioGroup
                label="Sexo do responsável"
                required
                options={SEXO_OPTIONS}
                value={values.responsavel.sexo}
                onChange={(selected) => setFieldValue('responsavel.sexo', selected)}
                error={errors['responsavel.sexo']}
              />

              <Input
                label="Telefone do responsável"
                required
                value={values.responsavel.telefone}
                onChangeText={(text) => setFieldValue('responsavel.telefone', text)}
                onBlur={() => handleFieldBlur('responsavel.telefone')}
                placeholder="(00) 00000-0000"
                keyboardType="phone-pad"
                error={errors['responsavel.telefone']}
              />

              <Input
                label="E-mail do responsável"
                required
                value={values.responsavel.email}
                onChangeText={(text) => setFieldValue('responsavel.email', text)}
                onBlur={() => handleFieldBlur('responsavel.email')}
                placeholder="responsavel@email.com"
                keyboardType="email-address"
                autoCapitalize="none"
                error={errors['responsavel.email']}
              />

              <Input
                label="Endereço do responsável"
                required
                value={values.responsavel.endereco}
                onChangeText={(text) => setFieldValue('responsavel.endereco', text)}
                onBlur={() => handleFieldBlur('responsavel.endereco')}
                placeholder="Rua, nº, complemento, bairro, cidade - UF, CEP"
                error={errors['responsavel.endereco']}
              />
            </Card>
          ) : null}

          <View style={styles.actionsRow}>
            <Button
              title="Cancelar"
              variant="outline"
              onPress={handleCancel}
              disabled={submitting}
              style={styles.actionButton}
            />
            <Button
              title="Salvar"
              variant="primary"
              iconName="checkmark-outline"
              onPress={handleSubmit}
              loading={submitting}
              style={styles.actionButton}
            />
          </View>
        </ScrollView>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}

PatientFormScreen.propTypes = {
  navigation: PropTypes.shape({
    goBack: PropTypes.func.isRequired,
  }).isRequired,
  route: PropTypes.shape({
    params: PropTypes.shape({
      patientId: PropTypes.string,
    }),
  }),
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
    padding: SPACING.MD,
    paddingBottom: SPACING.XXL,
  },
  sectionCard: {
    marginBottom: SPACING.MD,
  },
  sectionHeader: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    marginBottom: SPACING.MD,
    gap: SPACING.XS,
  },
  sectionTitle: {
    ...TYPOGRAPHY.TITLE_SM,
    color: COLORS.PRIMARY,
    marginBottom: SPACING.SM,
  },
  minorNotice: {
    ...TYPOGRAPHY.BODY_SM,
    color: COLORS.TEXT_PRIMARY,
    marginBottom: SPACING.MD,
    paddingBottom: SPACING.SM,
    borderBottomWidth: SIZES.BORDER_THIN,
    borderBottomColor: COLORS.SECONDARY,
  },
  actionsRow: {
    flexDirection: 'row',
    gap: SPACING.SM,
    marginTop: SPACING.XS,
  },
  actionButton: {
    flex: 1,
  },
});
