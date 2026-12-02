package com.xiaoyu.s35484632.medtrack.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoyu.s35484632.medtrack.data.viewmodel.PatientViewModel

@Composable
fun LoginScreen(
    patientViewModel: PatientViewModel,
    onLoginSuccess: (String) -> Unit,
    onClaimAccountClick: () -> Unit,
    onSignUpClick: () -> Unit
) {
    var patientId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Login",
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = patientId,
            onValueChange = { patientId = it },
            label = { Text("Patient ID") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorMessage)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                errorMessage = ""

                if (patientId.isBlank() || password.isBlank()) {
                    errorMessage = "Please enter Patient ID and password"
                    return@Button
                }

                patientViewModel.login(
                    patientId = patientId,
                    password = password
                ) { patient ->
                    if (patient != null) {
                        onLoginSuccess(patient.patientId)
                    } else {
                        errorMessage = "Invalid Patient ID or password"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login")
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = onClaimAccountClick
        ) {
            Text("First time login? Claim your account")
        }

        TextButton(
            onClick = onSignUpClick
        ) {
            Text("Create new account")
        }
    }
}