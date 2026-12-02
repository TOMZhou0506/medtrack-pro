package com.xiaoyu.s35484632.medtrack.ui.navigation
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedCoachViewModel
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedicationViewModel
import com.xiaoyu.s35484632.medtrack.data.viewmodel.PatientViewModel
import com.xiaoyu.s35484632.medtrack.data.viewmodel.SymptomViewModel
import com.xiaoyu.s35484632.medtrack.ui.screens.AccountClaimScreen
import com.xiaoyu.s35484632.medtrack.ui.screens.HomeScreen
import com.xiaoyu.s35484632.medtrack.ui.screens.LoginScreen
import com.xiaoyu.s35484632.medtrack.ui.screens.SignUpScreen
import com.xiaoyu.s35484632.medtrack.ui.screens.WelcomeScreen
import androidx.compose.material3.Text
import com.xiaoyu.s35484632.medtrack.ui.screens.SettingsScreen
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import com.xiaoyu.s35484632.medtrack.ui.screens.SymptomsScreen
import com.xiaoyu.s35484632.medtrack.ui.screens.AddMedicationScreen
import com.xiaoyu.s35484632.medtrack.ui.screens.MedCoachScreen
import com.xiaoyu.s35484632.medtrack.data.viewmodel.ClinicianDashboardViewModel
import com.xiaoyu.s35484632.medtrack.ui.screens.ClinicianLoginScreen
import com.xiaoyu.s35484632.medtrack.ui.screens.ClinicianDashboardScreen
import com.xiaoyu.s35484632.medtrack.data.viewmodel.MedicationRecordViewModel
import com.xiaoyu.s35484632.medtrack.ui.screens.MedicationRecordCalendarScreen

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"
    const val ACCOUNT_CLAIM = "account_claim"
    const val HOME = "home"

    const val ADD_MEDICATION = "add_medication"


    const val SYMPTOMS = "symptoms"
    const val MED_COACH = "med_coach"
    const val SETTINGS = "settings"
    const val CLINICIAN_LOGIN = "clinician_login"

    const val CLINICIAN_DASHBOARD = "clinician_dashboard"

    const val MEDICATION_RECORD_CALENDAR = "medication_record_calendar"

}

private const val PREFS_NAME = "medtrack_prefs"
private const val LOGGED_IN_PATIENT_ID = "logged_in_patient_id"

@Composable
fun MedTrackNavGraph(
    patientViewModel: PatientViewModel,
    medicationViewModel: MedicationViewModel,
    symptomViewModel: SymptomViewModel,
    medCoachViewModel: MedCoachViewModel,
    clinicianDashboardViewModel: ClinicianDashboardViewModel,
    medicationRecordViewModel: MedicationRecordViewModel
) {
    val context = LocalContext.current
    val navController = rememberNavController()


    val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val startDestination = remember {
        val loggedInPatientId = sharedPreferences.getString(LOGGED_IN_PATIENT_ID, null)

        if (loggedInPatientId != null) {
            Routes.HOME
        } else {
            Routes.WELCOME
        }
    }

    val bottomBarRoutes = listOf(
        Routes.HOME,
        Routes.SYMPTOMS,
        Routes.MED_COACH,
        Routes.SETTINGS
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Routes.HOME,
                        onClick = { navController.navigate(Routes.HOME) },
                        icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )

                    NavigationBarItem(
                        selected = currentRoute == Routes.SYMPTOMS,
                        onClick = { navController.navigate(Routes.SYMPTOMS) },
                        icon = { Icon(Icons.Filled.Favorite, contentDescription = "Symptoms") },
                        label = { Text("Symptoms") }
                    )

                    NavigationBarItem(
                        selected = currentRoute == Routes.MED_COACH,
                        onClick = { navController.navigate(Routes.MED_COACH) },
                        icon = { Icon(Icons.Filled.Info, contentDescription = "MedCoach") },
                        label = { Text("MedCoach") }
                    )

                    NavigationBarItem(
                        selected = currentRoute == Routes.SETTINGS,
                        onClick = { navController.navigate(Routes.SETTINGS) },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") }
                    )
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.WELCOME) {
                WelcomeScreen(
                    onLoginClick = {
                        navController.navigate(Routes.LOGIN)
                    },
                    onSignUpClick = {
                        navController.navigate(Routes.SIGN_UP)
                    }
                )
            }
            composable(Routes.LOGIN) {
                LoginScreen(
                    patientViewModel = patientViewModel,
                    onLoginSuccess = { patientId ->
                        sharedPreferences.edit()
                            .putString(LOGGED_IN_PATIENT_ID, patientId)
                            .apply()

                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.WELCOME) {
                                inclusive = true
                            }
                        }
                    },
                    onClaimAccountClick = {
                        navController.navigate(Routes.ACCOUNT_CLAIM)
                    },
                    onSignUpClick = {
                        navController.navigate(Routes.SIGN_UP)
                    }
                )
            }

            composable(Routes.ACCOUNT_CLAIM) {
                AccountClaimScreen(
                    patientViewModel = patientViewModel,
                    onClaimSuccess = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.LOGIN) {
                                inclusive = true
                            }
                        }
                    },
                    onBackToLoginClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Routes.SIGN_UP) {
                SignUpScreen(
                    patientViewModel = patientViewModel,
                    onSignUpSuccess = {
                        navController.navigate(Routes.LOGIN)
                    }
                )
            }

            composable(Routes.HOME) {
                val loggedInPatientId =
                    sharedPreferences.getString(LOGGED_IN_PATIENT_ID, "") ?: ""

                HomeScreen(
                    patientId = loggedInPatientId,
                    patientViewModel = patientViewModel,
                    medicationViewModel = medicationViewModel,
                    medicationRecordViewModel = medicationRecordViewModel,
                    onAddMedicationClick = {
                        navController.navigate(Routes.ADD_MEDICATION) // add medication screen
                    },
                    onMedicationRecordClick = {
                        navController.navigate(Routes.MEDICATION_RECORD_CALENDAR) // medication record calendar screen(HD I)
                    }
                )
            }
            composable(Routes.MEDICATION_RECORD_CALENDAR) {
                val loggedInPatientId =
                    sharedPreferences.getString(LOGGED_IN_PATIENT_ID, "") ?: ""
                MedicationRecordCalendarScreen(
                    patientId = loggedInPatientId,
                    medicationRecordViewModel = medicationRecordViewModel
                )
            }

            composable(Routes.ADD_MEDICATION) {
                val loggedInPatientId =
                    sharedPreferences.getString(LOGGED_IN_PATIENT_ID, "") ?: ""

                AddMedicationScreen(
                    patientId = loggedInPatientId,
                    medicationViewModel = medicationViewModel,
                    onSaveSuccess = {
                        navController.popBackStack()
                    },
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.SYMPTOMS) {
                val loggedInPatientId =
                    sharedPreferences.getString(LOGGED_IN_PATIENT_ID, "") ?: ""

                SymptomsScreen(
                    patientId = loggedInPatientId,
                    symptomViewModel = symptomViewModel
                )
            }

            composable(Routes.MED_COACH) {
                val loggedInPatientId =
                    sharedPreferences.getString(LOGGED_IN_PATIENT_ID, "") ?: ""

                MedCoachScreen(
                    patientId = loggedInPatientId,
                    medicationViewModel = medicationViewModel,
                    medCoachViewModel = medCoachViewModel
                )
            }

            composable(Routes.SETTINGS) {
                val loggedInPatientId =
                    sharedPreferences.getString(LOGGED_IN_PATIENT_ID, "") ?: ""
                SettingsScreen(
                    patientId = loggedInPatientId,
                    patientViewModel = patientViewModel,
                    onLogoutClick = {
                        sharedPreferences.edit()
                            .remove(LOGGED_IN_PATIENT_ID)
                            .apply()

                        navController.navigate(Routes.WELCOME) {
                            popUpTo(Routes.HOME) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                    onClinicianLoginClick = {
                        navController.navigate(Routes.CLINICIAN_LOGIN)
                    }
                )
            }

            composable(Routes.CLINICIAN_LOGIN) {
                ClinicianLoginScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onLoginSuccess = {
                        navController.navigate(Routes.CLINICIAN_DASHBOARD)
                    }
                )
            }

            composable(Routes.CLINICIAN_DASHBOARD) {
                ClinicianDashboardScreen(
                    clinicianDashboardViewModel = clinicianDashboardViewModel
                )
            }

        }
    }
}