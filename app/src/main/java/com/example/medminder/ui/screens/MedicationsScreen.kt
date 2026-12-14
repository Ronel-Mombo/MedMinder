package com.example.medminder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.medminder.model.Medication
import com.example.medminder.ui.components.MedicationCard

/**
 * Lists every medicine. The floating button opens the Add Medication screen.
 * Deleting asks for confirmation first, because removing a medicine also
 * removes its dose record.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationsScreen(
    medications: List<Medication>,
    onAddClick: () -> Unit,
    onDelete: (String) -> Unit
) {
    // The medicine the user tapped delete on; null means no dialog is showing
    var pendingDelete by remember { mutableStateOf<Medication?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Medications") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Add medication")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (medications.isEmpty()) {
                item { Text("No medications yet. Tap + to add one.") }
            }

            items(medications, key = { it.id }) { medication ->
                MedicationCard(
                    medication = medication,
                    onDelete = { pendingDelete = medication }
                )
            }
        }
    }

    pendingDelete?.let { medication ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete ${medication.name}?") },
            text = { Text("This removes the medicine and its dose from your list.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(medication.id)
                    pendingDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}
