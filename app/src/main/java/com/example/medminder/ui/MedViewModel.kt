package com.example.medminder.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medminder.data.InMemoryMedicationRepository
import com.example.medminder.data.MedicationRepository
import com.example.medminder.model.DoseLog
import com.example.medminder.model.DoseStatus
import com.example.medminder.model.Medication
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Sits between the screens and the repository. It survives screen rotation,
 * so state is not lost when the phone turns.
 */
class MedViewModel : ViewModel() {

    // To switch to Firebase later, only this one line changes
    private val repository: MedicationRepository = InMemoryMedicationRepository

    // stateIn turns the repository's Flow into a StateFlow that Compose can read
    val medications: StateFlow<List<Medication>> = repository.medications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val doses: StateFlow<List<DoseLog>> = repository.doses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addMedication(medication: Medication) {
        viewModelScope.launch { repository.addMedication(medication) }
    }

    fun deleteMedication(id: String) {
        viewModelScope.launch { repository.deleteMedication(id) }
    }

    fun markDose(doseId: String, status: DoseStatus) {
        viewModelScope.launch { repository.setDoseStatus(doseId, status) }
    }
}
