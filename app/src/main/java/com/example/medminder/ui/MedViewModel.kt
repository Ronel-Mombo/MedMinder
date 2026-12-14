package com.example.medminder.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medminder.data.MedicationRepository
import com.example.medminder.model.DoseLog
import com.example.medminder.model.DoseStatus
import com.example.medminder.model.Medication
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Sits between the screens and the repository. It survives screen rotation,
 * so state is not lost when the phone turns.
 *
 * The repository is passed in (not created here), so the same ViewModel works
 * with the in-memory sample data or with Firestore. MainActivity decides which.
 */
class MedViewModel(private val repository: MedicationRepository) : ViewModel() {

    // stateIn turns the repository's Flow into a StateFlow that Compose can read
    val medications: StateFlow<List<Medication>> = repository.medications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val doses: StateFlow<List<DoseLog>> = repository.doses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        // Create today's dose records for every medicine
        launchSafely { repository.syncToday() }
    }

    fun addMedication(medication: Medication) = launchSafely { repository.addMedication(medication) }

    fun deleteMedication(id: String) = launchSafely { repository.deleteMedication(id) }

    fun markDose(doseId: String, status: DoseStatus) = launchSafely { repository.setDoseStatus(doseId, status) }

    // Network problems must never crash the app, so errors are logged instead
    private fun launchSafely(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MedViewModel", "Database operation failed", e)
            }
        }
    }
}
