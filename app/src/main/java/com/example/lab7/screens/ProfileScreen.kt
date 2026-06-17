package com.example.lab7.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab7.ui.theme.AppTheme
import com.example.lab7.ui.theme.ThemePreviews
import com.example.lab7.viewmodel.ProfileViewModel

// Task 4 — userName state is in ProfileViewModel, not stored locally with remember
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    modifier: Modifier = Modifier
) {
    val userName by viewModel.userName.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier.size(90.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Person, contentDescription = "Аватар",
                modifier = Modifier.size(52.dp), tint = MaterialTheme.colorScheme.primary)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Reactively reflects the StateFlow value from ViewModel
        Text(
            text = userName.ifBlank { "Користувач" },
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        // User action → ViewModel.updateUserName(); no setState in View
        OutlinedTextField(
            value = userName,
            onValueChange = { viewModel.updateUserName(it) },
            label = { Text("Ім'я користувача") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Про застосунок",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileInfoRow("Назва",       "Фінансовий Планувальник")
                HorizontalDivider()
                ProfileInfoRow("Версія",      "1.0.0")
                HorizontalDivider()
                ProfileInfoRow("Розробник",   "Лабораторна робота №7")
                HorizontalDivider()
                ProfileInfoRow("Архітектура", "MVVM (ViewModel + StateFlow)")
                HorizontalDivider()
                ProfileInfoRow("Платформа",   "Android (Jetpack Compose)")
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

@ThemePreviews
@Composable
fun ProfileScreenPreview() {
    AppTheme {
        ProfileScreen(viewModel = viewModel(factory = ProfileViewModel.factory("Андрій")))
    }
}
