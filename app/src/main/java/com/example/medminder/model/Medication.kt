package com.example.medminder.model

/**
 * One medicine the user takes.
 *
 * Every property has a default value on purpose: Firebase Firestore needs a
 * class with an empty constructor to turn a database document back into an
 * object, so this model is already "Firestore ready".
 */
data class Medication(
    val id: String = "",
    val name: String = "",
    val strength: String = "",            // e.g. "500 mg"
    val form: String = "Tablet",          // Tablet, Capsule, Liquid, Inhaler...
    val instructions: String = "",
    val timeOfDay: String = "08:00",      // 24-hour time of the daily dose
    val pillsRemaining: Int = 30,
    val refillThreshold: Int = 5,         // warn the user at or below this number
    val lowStock: Boolean = false         // saved in Firestore so a query can find low-stock medicines
) {
    /** True when stock is low enough that the user should reorder. */
    fun needsRefill(): Boolean = pillsRemaining <= refillThreshold
}
