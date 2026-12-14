package com.example.medminder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.medminder.model.DoseLog
import com.example.medminder.model.DoseStatus

/**
 * First version of the history screen: today's totals and an adherence
 * percentage. The calendar and weekly chart will be added later.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(doses: List<DoseLog>) {
    val taken = doses.count { it.status == DoseStatus.TAKEN.name }
    val skipped = doses.count { it.status == DoseStatus.SKIPPED.name }
    val missed = doses.count { it.status == DoseStatus.MISSED.name }

    // Adherence = taken doses out of all doses that have been answered
    val answered = taken + skipped + missed
    val adherencePercent = if (answered == 0) 0 else taken * 100 / answered

    Scaffold(
        topBar = { TopAppBar(title = { Text("History") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(label = "Adherence today", value = "$adherencePercent%")
            StatCard(label = "Taken", value = taken.toString())
            StatCard(label = "Skipped", value = skipped.toString())
            StatCard(label = "Missed", value = missed.toString())
            Text(
                text = "Calendar and weekly chart coming soon.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun StatCard(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
