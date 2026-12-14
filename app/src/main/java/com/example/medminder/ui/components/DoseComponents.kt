package com.example.medminder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.medminder.model.DoseLog
import com.example.medminder.model.DoseStatus

/** Card at the top of the Today screen: "2 of 3 doses taken" with a progress bar. */
@Composable
fun TodaySummaryCard(taken: Int, total: Int, modifier: Modifier = Modifier) {
    val fraction = if (total == 0) 0f else taken.toFloat() / total

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "$taken of $total doses taken",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * One scheduled dose. While it is still pending it shows Taken and Skip
 * buttons; afterwards it shows the final status instead.
 */
@Composable
fun DoseCard(
    dose: DoseLog,
    onTaken: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    // If the stored text is not a known status, treat the dose as pending
    val status = runCatching { DoseStatus.valueOf(dose.status) }.getOrDefault(DoseStatus.PENDING)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dose.medicationName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${dose.strength} • ${dose.scheduledTime}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                StatusLabel(status)
            }

            if (status == DoseStatus.PENDING) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // heightIn(min = 48.dp) keeps the buttons large enough to tap easily
                    Button(
                        onClick = onTaken,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Taken")
                    }
                    OutlinedButton(
                        onClick = onSkip,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Skip")
                    }
                }
            }
        }
    }
}

/**
 * Shows a dose's status as an icon AND a word, so the meaning never depends
 * on colour alone (an accessibility requirement).
 */
@Composable
fun StatusLabel(status: DoseStatus, modifier: Modifier = Modifier) {
    val icon: ImageVector
    val text: String
    val color: Color

    when (status) {
        DoseStatus.TAKEN -> {
            icon = Icons.Default.CheckCircle
            text = "Taken"
            color = MaterialTheme.colorScheme.secondary
        }
        DoseStatus.SKIPPED -> {
            icon = Icons.Default.Close
            text = "Skipped"
            color = MaterialTheme.colorScheme.outline
        }
        DoseStatus.MISSED -> {
            icon = Icons.Default.Warning
            text = "Missed"
            color = MaterialTheme.colorScheme.error
        }
        DoseStatus.PENDING -> {
            icon = Icons.Default.Schedule
            text = "Due"
            color = MaterialTheme.colorScheme.onSurfaceVariant
        }
    }

    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, color = color, style = MaterialTheme.typography.labelLarge)
    }
}
