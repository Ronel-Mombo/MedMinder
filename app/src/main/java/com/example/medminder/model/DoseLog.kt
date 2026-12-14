package com.example.medminder.model

/** The possible states of a scheduled dose. */
enum class DoseStatus { PENDING, TAKEN, SKIPPED, MISSED }

/**
 * One scheduled dose of one medicine (for example "Metformin at 08:00 today").
 * The history screen is built from these records.
 *
 * The medicine's name and strength are copied in so the history can be shown
 * without looking up the medicine again (Firestore has no joins).
 */
data class DoseLog(
    val id: String = "",
    val medicationId: String = "",
    val medicationName: String = "",
    val strength: String = "",
    val scheduledTime: String = "08:00",
    val status: String = DoseStatus.PENDING.name   // stored as text, read back with DoseStatus.valueOf
)
