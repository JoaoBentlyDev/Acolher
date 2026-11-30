import React from 'react';
import { StyleSheet, View } from 'react-native';
import PropTypes from 'prop-types';
import { SafeAreaView } from 'react-native-safe-area-context';
import { EmptyState, Header } from '../../components';
import { ROUTES } from '../../navigation/routes';
import { COLORS, SPACING } from '../../theme';

export default function QuestionnairesScreen({ navigation, route }) {
  const patientName = route?.params?.patientName || '';

  return (
    <SafeAreaView style={styles.safeArea}>
      <Header
        title="Questionários"
        subtitle={patientName}
        onBack={() => navigation.goBack()}
      />

      <View style={styles.content}>
        <EmptyState
          iconName="document-text-outline"
          title="Ainda não há nenhum questionário registrado"
          description="Crie um questionário para iniciar o acompanhamento estruturado deste paciente."
          actionLabel="Criar questionário"
          onAction={() => navigation.navigate(ROUTES.CREATE_QUESTIONNAIRE)}
        />
      </View>
    </SafeAreaView>
  );
}

QuestionnairesScreen.propTypes = {
  navigation: PropTypes.shape({
    goBack: PropTypes.func.isRequired,
    navigate: PropTypes.func.isRequired,
  }).isRequired,
  route: PropTypes.shape({
    params: PropTypes.shape({
      patientId: PropTypes.string,
      patientName: PropTypes.string,
    }),
  }),
};

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: COLORS.BACKGROUND,
  },
  content: {
    flex: 1,
    justifyContent: 'center',
    padding: SPACING.MD,
  },
});
