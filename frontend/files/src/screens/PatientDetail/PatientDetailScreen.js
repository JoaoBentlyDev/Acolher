import React, { useCallback, useState } from 'react';
import { StyleSheet } from 'react-native';
import PropTypes from 'prop-types';
import { SafeAreaView } from 'react-native-safe-area-context';
import { EmptyState, Header, SectionTabs } from '../../components';
import { PATIENT_DETAIL_TABS } from '../../constants/options';
import { usePatients } from '../../context/PatientsContext';
import { ROUTES } from '../../navigation/routes';
import { COLORS } from '../../theme';
import FichaSection from './FichaSection';
import ProntuarioSection from './ProntuarioSection';

export default function PatientDetailScreen({ navigation, route }) {
  const { patientId } = route.params;
  const { buscarPacientePorId } = usePatients();
  const [activeTab, setActiveTab] = useState('ficha');

  const patient = buscarPacientePorId(patientId);

  const handleEditPatient = useCallback(() => {
    navigation.navigate(ROUTES.PATIENT_FORM, { patientId });
  }, [navigation, patientId]);

  const handleOpenQuestionnaires = useCallback(() => {
    navigation.navigate(ROUTES.QUESTIONNAIRES, {
      patientId,
      patientName: patient?.nome || '',
    });
  }, [navigation, patient?.nome, patientId]);

  if (!patient) {
    return (
      <SafeAreaView style={styles.safeArea}>
        <Header title="Paciente" onBack={() => navigation.goBack()} />
        <EmptyState
          iconName="alert-circle-outline"
          title="Paciente não encontrado"
          description="Não foi possível localizar o registro solicitado."
          actionLabel="Voltar para a lista"
          onAction={() => navigation.goBack()}
        />
      </SafeAreaView>
    );
  }

  return (
    <SafeAreaView style={styles.safeArea}>
      <Header title={patient.nome} onBack={() => navigation.goBack()} />
      <SectionTabs
        tabs={PATIENT_DETAIL_TABS}
        activeTab={activeTab}
        onChangeTab={setActiveTab}
      />

      {activeTab === 'ficha' ? (
        <FichaSection patient={patient} onEdit={handleEditPatient} />
      ) : (
        <ProntuarioSection
          patient={patient}
          onOpenQuestionnaires={handleOpenQuestionnaires}
        />
      )}
    </SafeAreaView>
  );
}

PatientDetailScreen.propTypes = {
  navigation: PropTypes.shape({
    goBack: PropTypes.func.isRequired,
    navigate: PropTypes.func.isRequired,
  }).isRequired,
  route: PropTypes.shape({
    params: PropTypes.shape({
      patientId: PropTypes.string.isRequired,
    }).isRequired,
  }).isRequired,
};

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: COLORS.BACKGROUND,
  },
});
