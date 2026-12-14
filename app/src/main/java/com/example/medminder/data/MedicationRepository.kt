package com.example.medminder.data

import com.example.medminder.model.DoseLog
import com.example.medminder.model.DoseStatus
import com.example.medminder.model.Medication
import kotlinx.coroutines.flow.Flow

/**
 * The only way the rest of the app reads or changes data.
 *
 * Right now it is backed by in-memory lists (InMemoryMedicationRepository).
 * In the next step a FirestoreMedicationRepository will implement this same
 * interface, and none of the screens will need to change.
 */
interface MedicationRepository {
    /** Live list of medicines; emits again whenever something changes. */
    val medications: Flow<List<Medication>>

    /** Live list of today's doses. */
    val doses: Flow<List<DoseLog>>

    suspend fun addMedication(medication: Medication)

    suspend fun deleteMedication(id: String)

    suspend fun setDoseStatus(doseId: String, status: DoseStatus)
}
