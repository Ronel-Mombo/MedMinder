package com.example.medminder.data

import com.example.medminder.model.DoseLog
import com.example.medminder.model.DoseStatus
import com.example.medminder.model.Medication
import kotlinx.coroutines.flow.Flow

/**
 * The only way the rest of the app reads or changes data.
 *
 * There are two implementations: InMemoryMedicationRepository (sample data, used
 * for early development) and FirestoreMedicationRepository (the real cloud
 * database). The screens don't know or care which one they are talking to.
 */
interface MedicationRepository {
    /** Live list of medicines; emits again whenever something changes. */
    val medications: Flow<List<Medication>>

    /** Live list of today's doses. */
    val doses: Flow<List<DoseLog>>

    /** Makes sure every medicine has a dose record for today (called once when the app opens). */
    suspend fun syncToday()

    suspend fun addMedication(medication: Medication)

    suspend fun deleteMedication(id: String)

    suspend fun setDoseStatus(doseId: String, status: DoseStatus)
}
