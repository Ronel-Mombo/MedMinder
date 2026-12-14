package com.example.medminder.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Shows who is signed in and lets them sign out. Reminder options will be added later. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(email: String, onSignOut: () -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            ListItem(
                headlineContent = { Text("Account") },
                supportingContent = { Text(email) },
                leadingContent = { Icon(Icons.Default.AccountCircle, contentDescription = null) }
            )
            ListItem(
                headlineContent = { Text("Reminders") },
                supportingContent = { Text("Notification options coming soon") },
                leadingContent = { Icon(Icons.Default.Notifications, contentDescription = null) }
            )
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .heightIn(min = 56.dp)
            ) { Text("Sign out") }
        }
    }
}
