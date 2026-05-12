package com.banlang.petai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.banlang.petai.ui.components.VillageBackground

@Composable
fun LoginScreen(
    loading: Boolean,
    message: String,
    onLogin: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }

    Scaffold(containerColor = Color.Transparent) { padding ->
        VillageBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(34.dp),
                    color = Color.White.copy(alpha = 0.93f),
                    shadowElevation = 12.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "PET AI BẢN LÀNG",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color(0xFF0F766E),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Nhập mật khẩu test",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF243041)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("🐶", style = MaterialTheme.typography.headlineMedium)
                            Text("🐱", style = MaterialTheme.typography.headlineMedium)
                            Text("🐐", style = MaterialTheme.typography.headlineMedium)
                        }
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Mật khẩu") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            enabled = !loading,
                            shape = RoundedCornerShape(20.dp)
                        )
                        if (message.isNotBlank()) {
                            Text(
                                text = message,
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFFDC2626),
                                textAlign = TextAlign.Center
                            )
                        }
                        Button(
                            onClick = { onLogin(password) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFFFB703), Color(0xFFF97316))
                                    ),
                                    RoundedCornerShape(22.dp)
                                ),
                            enabled = !loading,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            if (loading) {
                                CircularProgressIndicator(color = Color.White)
                            } else {
                                Text("Vào học", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
