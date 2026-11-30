import React from 'react';
import { StatusBar } from 'expo-status-bar';
import { NavigationContainer } from '@react-navigation/native';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import { PatientsProvider } from './src/context/PatientsContext';
import AppNavigator from './src/navigation/AppNavigator';
import { COLORS } from './src/theme';

export default function App() {
  return (
    <SafeAreaProvider>
      <PatientsProvider>
        <NavigationContainer>
          <StatusBar style="light" backgroundColor={COLORS.PRIMARY} />
          <AppNavigator />
        </NavigationContainer>
      </PatientsProvider>
    </SafeAreaProvider>
  );
}
