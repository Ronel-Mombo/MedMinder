package com.example.medminder.data

import com.example.medminder.model.DoseLog
import com.example.medminder.model.DoseStatus
import com.example.medminder.model.Medication
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Temporary data source that keeps everything in memory (it resets when the
 * app is closed). It lets us build and demo every screen before Firebase is
 * connected. 'object' means there is one shared copy for the whole app.
 */
object InMemoryMedicationRepository : MedicationRepository {

    // Sample data so the screens are not empty on first launch
    private val sampleMedications = listOf(
        Medication("m1", "Metformin", "500 mg", "Tablet", "Take with food", "08:00", 28, 5),
        Medication("m2", "Lisinopril", "10 mg", "Tablet", "Once a day", "09:00", 4, 5),
        Medication("m3", "Vitamin D", "1000 IU", "Capsule", "Take with breakfast", "08:30", 60, 10)
    )

    // MutableStateFlow = a value holder that screens can watch for changes
    private val _medications = MutableStateFlow(sampleMedications)
    private val _doses = MutableStateFlow(
        sampleMedications.map { medication ->
            // Pretend the vitamin was already taken so the screen shows a mix of states
            val dose = doseFor(medication)
            if (medication.id == "m3") dose.copy(status = DoseStatus.TAKEN.name) else dose
        }
    )

    override val medications: Flow<List<Medication>> = _medications
    override val doses: Flow<List<DoseLog>> = _doses

    override suspend fun syncToday() { /* nothing to do: the in-memory doses are created up front */ }

    override suspend fun addMedication(medication: Medication) {
        val saved = medication.copy(id = UUID.randomUUID().toString())
        _medications.update { it + saved }
        _doses.update { it + doseFor(saved) }
    }

    override suspend fun deleteMedication(id: String) {
        _medications.update { list -> list.filterNot { it.id == id } }
        _doses.update { list -> list.filterNot { it.medicationId == id } }
    }

    override suspend fun setDoseStatus(doseId: String, status: DoseStatus) {
        val dose = _doses.value.firstOrNull { it.id == doseId } ?: return

        // Taking a dose uses up one pill (this is what drives refill warnings)
        if (status == DoseStatus.TAKEN && dose.status != DoseStatus.TAKEN.name) {
            _medications.update { list ->
                list.map {
                    if (it.id == dose.medicationId) {
                        it.copy(pillsRemaining = (it.pillsRemaining - 1).coerceAtLeast(0))
                    } else {
                        it
                    }
                }
            }
        }
        _doses.update { list -> list.map { if (it.id == doseId) it.copy(status = status.name) else it } }
    }

    /** Creates today's pending dose for a medicine. */
    private fun doseFor(medication: Medication) = DoseLog(
        id = "dose_${medication.id}",
        medicationId = medication.id,
        medicationName = medication.name,
        strength = medication.strength,
        scheduledTime = medication.timeOfDay
    )
}
