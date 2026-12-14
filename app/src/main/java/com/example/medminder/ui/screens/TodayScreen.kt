package com.example.medminder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.medminder.model.DoseLog
import com.example.medminder.model.DoseStatus
import com.example.medminder.ui.components.DoseCard
import com.example.medminder.ui.components.TodaySummaryCard

/** Home screen: today's doses in time order, with one-tap Taken and Skip. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    doses: List<DoseLog>,
    onTaken: (String) -> Unit,
    onSkip: (String) -> Unit
) {
    val sortedDoses = doses.sortedBy { it.scheduledTime }
    val takenCount = doses.count { it.status == DoseStatus.TAKEN.name }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Today") }) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { TodaySummaryCard(taken = takenCount, total = doses.size) }

            if (sortedDoses.isEmpty()) {
                item { Text("No doses scheduled. Add a medication to get started.") }
            }

            items(sortedDoses, key = { it.id }) { dose ->
                DoseCard(
                    dose = dose,
                    onTaken = { onTaken(dose.id) },
                    onSkip = { onSkip(dose.id) }
                )
            }
        }
    }
}
