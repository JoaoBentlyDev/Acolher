import React from 'react';
import { StyleSheet, View } from 'react-native';
import PropTypes from 'prop-types';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Header } from '../../components';
import { COLORS } from '../../theme';

// DESENVOLVIMENTO FUTURO: esta tela receberá o construtor e a aplicação de
// questionários clínicos (escalas, perguntas customizadas e pontuação automática).
export default function CreateQuestionnaireScreen({ navigation }) {
  return (
    <SafeAreaView style={styles.safeArea}>
      <Header title="Criar questionário" onBack={() => navigation.goBack()} />
      <View style={styles.blankContent} />
    </SafeAreaView>
  );
}

CreateQuestionnaireScreen.propTypes = {
  navigation: PropTypes.shape({
    goBack: PropTypes.func.isRequired,
  }).isRequired,
};

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: COLORS.BACKGROUND,
  },
  blankContent: {
    flex: 1,
    backgroundColor: COLORS.BACKGROUND,
  },
});
