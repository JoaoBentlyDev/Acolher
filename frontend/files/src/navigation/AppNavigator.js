import React from 'react';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import AgendaScreen from '../screens/Agenda/AgendaScreen';
import DashboardScreen from '../screens/Dashboard/DashboardScreen';
import LoginScreen from '../screens/Login/LoginScreen';
import CreateQuestionnaireScreen from '../screens/PatientDetail/CreateQuestionnaireScreen';
import PatientDetailScreen from '../screens/PatientDetail/PatientDetailScreen';
import QuestionnairesScreen from '../screens/PatientDetail/QuestionnairesScreen';
import PatientFormScreen from '../screens/Patients/PatientFormScreen';
import PatientsListScreen from '../screens/Patients/PatientsListScreen';
import { COLORS } from '../theme';
import { ROUTES } from './routes';

const Stack = createNativeStackNavigator();

export default function AppNavigator() {
  return (
    <Stack.Navigator
      initialRouteName={ROUTES.LOGIN}
      screenOptions={{
        headerShown: false,
        contentStyle: { backgroundColor: COLORS.BACKGROUND },
      }}
    >
      <Stack.Screen name={ROUTES.LOGIN} component={LoginScreen} />
      <Stack.Screen name={ROUTES.DASHBOARD} component={DashboardScreen} />
      <Stack.Screen name={ROUTES.AGENDA} component={AgendaScreen} />
      <Stack.Screen name={ROUTES.PATIENTS_LIST} component={PatientsListScreen} />
      <Stack.Screen name={ROUTES.PATIENT_FORM} component={PatientFormScreen} />
      <Stack.Screen name={ROUTES.PATIENT_DETAIL} component={PatientDetailScreen} />
      <Stack.Screen name={ROUTES.QUESTIONNAIRES} component={QuestionnairesScreen} />
      <Stack.Screen
        name={ROUTES.CREATE_QUESTIONNAIRE}
        component={CreateQuestionnaireScreen}
      />
    </Stack.Navigator>
  );
}
