import React from 'react';
import { StatusBar } from 'expo-status-bar';
import { NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { AuthProvider, useAuth } from './src/context/AuthContext';

// Screens - Auth
import LoginScreen from './src/screens/auth/LoginScreen';
import RegistrationScreen from './src/screens/auth/RegistrationScreen';

// Screens - Reporter
import HomeScreen from './src/screens/reporter/HomeScreen';
import ProfileScreen from './src/screens/reporter/ProfileScreen';
import MyVehiclesScreen from './src/screens/vehicle/MyVehiclesScreen';
import VehicleQrScreen from './src/screens/vehicle/VehicleQrScreen';
import EmergencyContactsScreen from './src/screens/reporter/EmergencyContactsScreen';
import EmergencyDetailsScreen from './src/screens/reporter/EmergencyDetailsScreen';

// Screens - SOS reporting flow
import VehicleIdentificationScreen from './src/screens/reporter/reporting/VehicleIdentificationScreen';
import VehicleIdentifiedScreen from './src/screens/reporter/reporting/VehicleIdentifiedScreen';
import IncidentTypeSelectionScreen from './src/screens/reporter/reporting/IncidentTypeSelectionScreen';
import EvidenceCaptureScreen from './src/screens/reporter/reporting/EvidenceCaptureScreen';
import GpsLocationConfirmationScreen from './src/screens/reporter/reporting/GpsLocationConfirmationScreen';
import ReviewSubmitScreen from './src/screens/reporter/reporting/ReviewSubmitScreen';
import SubmittedConfirmationScreen from './src/screens/reporter/reporting/SubmittedConfirmationScreen';

// Screens - Authority
import AuthorityHomeScreen from './src/screens/authority/AuthorityHomeScreen';
import AuthorityEmergencyDetailsScreen from './src/screens/authority/AuthorityEmergencyDetailsScreen';

// Screens - Responder
import ResponderHomeScreen from './src/screens/responder/ResponderHomeScreen';

const Stack = createNativeStackNavigator();

function AppNavigation() {
  const { user, loading } = useAuth();
  const isAuthenticated = !!user;

  if (__DEV__) {
    console.log('[AUTH] App user exists', isAuthenticated);
    console.log('[AUTH] navigator selected', isAuthenticated ? (user?.experience === 'REPORTER' ? 'ReporterNavigator (HomeScreen)' : (user?.experience === 'AUTHORITY' ? 'AuthorityNavigator (AuthorityHomeScreen)' : 'None')) : 'AuthNavigator (Login)');
  }

  if (loading) {
    // Show splash state while loading SecureStore session tokens
    return null;
  }

  return (
    <Stack.Navigator screenOptions={{ headerShown: false }}>
      {!isAuthenticated ? (
        // Unauthenticated Stack
        <>
          <Stack.Screen name="Login" component={LoginScreen} />
          <Stack.Screen name="Register" component={RegistrationScreen} />
        </>
      ) : (
        // Authenticated Stacks partitioned by Experience type derived from Backend Role
        <>
          {user?.experience === 'REPORTER' && (
            <>
              <Stack.Screen name="Home" component={HomeScreen} />
              <Stack.Screen name="Profile" component={ProfileScreen} />
              <Stack.Screen name="MyVehicles" component={MyVehiclesScreen} />
              <Stack.Screen name="VehicleQr" component={VehicleQrScreen} />
              <Stack.Screen name="EmergencyContacts" component={EmergencyContactsScreen} />

              {/* Wizard Reporting steps */}
              <Stack.Screen name="VehicleIdentification" component={VehicleIdentificationScreen} />
              <Stack.Screen name="VehicleIdentified" component={VehicleIdentifiedScreen} />
              <Stack.Screen name="IncidentTypeSelection" component={IncidentTypeSelectionScreen} />
              <Stack.Screen name="EvidenceCapture" component={EvidenceCaptureScreen} />
              <Stack.Screen name="GpsLocationConfirmation" component={GpsLocationConfirmationScreen} />
              <Stack.Screen name="ReviewSubmit" component={ReviewSubmitScreen} />
              <Stack.Screen name="SubmittedConfirmation" component={SubmittedConfirmationScreen} />

              <Stack.Screen name="EmergencyDetails" component={EmergencyDetailsScreen} />
            </>
          )}

          {user?.experience === 'AUTHORITY' && (
            <>
              <Stack.Screen name="AuthorityHome" component={AuthorityHomeScreen} />
              <Stack.Screen name="AuthorityEmergencyDetails" component={AuthorityEmergencyDetailsScreen} />
              <Stack.Screen name="ResponderHome" component={ResponderHomeScreen} />
            </>
          )}

          {user?.experience === 'RESPONDER' && (
            <>
              <Stack.Screen name="ResponderHome" component={ResponderHomeScreen} />
            </>
          )}
        </>
      )}
    </Stack.Navigator>
  );
}

export default function App() {
  return (
    <NavigationContainer>
      <AuthProvider>
        <AppNavigation />
        <StatusBar style="dark" />
      </AuthProvider>
    </NavigationContainer>
  );
}
