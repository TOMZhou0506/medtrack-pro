package com.xiaoyu.s35484632.medtrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoyu.s35484632.medtrack.data.local.entity.PatientEntity
import com.xiaoyu.s35484632.medtrack.data.viewmodel.PatientViewModel

@Composable
fun SignUpScreen(
    patientViewModel: PatientViewModel,
    onSignUpSuccess: () -> Unit
) {

    var name by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf("") }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var generatedPatientId by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Sign Up", fontSize = 24.sp)

        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Phone Number") },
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

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMessage)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                errorMessage = ""

                if (
                    name.isBlank() ||
                    phoneNumber.isBlank() ||
                    password.isBlank() ||
                    confirmPassword.isBlank()
                ) {
                    errorMessage = "Please fill in all fields"
                    return@Button
                }
                if (!phoneNumber.matches(Regex("^04\\d{8}$"))) {
                    errorMessage = "Phone must start with 04 and be 10 digits"
                    return@Button
                }
                if (password != confirmPassword) {
                    errorMessage = "Passwords do not match"
                    return@Button
                }

                patientViewModel.generateNextPatientId { newId ->
                    val newPatient = PatientEntity(
                        patientId = newId,
                        phoneNumber = phoneNumber,
                        name = name,
                        password = password
                    )

                    patientViewModel.insertPatient(newPatient)
                    generatedPatientId = newPatient.patientId  // save the generated patient ID
                    showSuccessDialog = true
                }


            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Account")
        }
    }
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Account Created") },
            text = {
                Text(
                    "Your Patient ID is: $generatedPatientId\n\nPlease remember this ID for future login."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccessDialog = false
                        onSignUpSuccess()
                    }
                ) {
                    Text("Back to Login")
                }
            }
        )
    }
}