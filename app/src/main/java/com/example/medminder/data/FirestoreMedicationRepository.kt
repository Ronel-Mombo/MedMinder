package com.example.medminder.data

import android.util.Log
import com.example.medminder.model.DoseLog
import com.example.medminder.model.DoseStatus
import com.example.medminder.model.Medication
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Transaction
import java.time.LocalDate
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Stores everything in Cloud Firestore, under the signed-in user's own id:
 *
 *   users/{uid}/medications/{medId}   one document per medicine
 *   users/{uid}/doseLogs/{logId}      one document per dose per day
 *
 * Security Rules (see firestore.rules) make sure a user can only touch their
 * own documents. Firestore also keeps an offline copy on the phone, so the
 * screens still work without internet and sync when it returns.
 */
class FirestoreMedicationRepository(
    uid: String,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : MedicationRepository {

    private val user = db.collection("users").document(uid)
    private val medicationsRef = user.collection("medications")
    private val doseLogsRef = user.collection("doseLogs")

    private fun today(): String = LocalDate.now().toString()

    // One dose per medicine per day, so the id says which day and which medicine
    private fun doseId(medicationId: String, date: String) = "${date}_$medicationId"

    private fun doseFor(medication: Medication, date: String) = DoseLog(
        id = doseId(medication.id, date),
        medicationId = medication.id,
        medicationName = medication.name,
        strength = medication.strength,
        scheduledTime = medication.timeOfDay,
        date = date
    )

    // A snapshot listener is Firestore's "live query": it calls back now and
    // again every time the data changes. callbackFlow turns it into a Flow.
    override val medications: Flow<List<Medication>> = callbackFlow {
        val registration = medicationsRef.orderBy("name").addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Medication listener failed", error)
                return@addSnapshotListener
            }
            if (snapshot != null) trySend(snapshot.toObjects(Medication::class.java))
        }
        awaitClose { registration.remove() }
    }

    override val doses: Flow<List<DoseLog>> = callbackFlow {
        val registration = doseLogsRef.whereEqualTo("date", today()).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Dose listener failed", error)
                return@addSnapshotListener
            }
            if (snapshot != null) trySend(snapshot.toObjects(DoseLog::class.java))
        }
        awaitClose { registration.remove() }
    }

    override suspend fun syncToday() {
        val date = today()
        val medicines = medicationsRef.get().await().toObjects(Medication::class.java)
        for (medicine in medicines) {
            val doseRef = doseLogsRef.document(doseId(medicine.id, date))
            if (!doseRef.get().await().exists()) {
                doseRef.set(doseFor(medicine, date)).await()
            }
        }
    }

    override suspend fun addMedication(medication: Medication) {
        val medRef = medicationsRef.document()   // asks Firestore for a fresh unique id
        val saved = medication.copy(id = medRef.id, lowStock = medication.needsRefill())
        val dose = doseFor(saved, today())

        // A batch writes both documents together: either both succeed or neither does
        db.batch()
            .set(medRef, saved)
            .set(doseLogsRef.document(dose.id), dose)
            .commit()
            .await()
    }

    override suspend fun deleteMedication(id: String) {
        // Firestore does not cascade deletes, so today's dose is removed by hand.
        // Older dose logs are kept on purpose: they are the medication history.
        db.batch()
            .delete(medicationsRef.document(id))
            .delete(doseLogsRef.document(doseId(id, today())))
            .commit()
            .await()
    }

    override suspend fun setDoseStatus(doseId: String, status: DoseStatus) {
        val doseRef = doseLogsRef.document(doseId)

        // A transaction reads and writes as one safe step. Taking a dose uses
        // up a pill and refreshes the lowStock flag at the same time.
        db.runTransaction(Transaction.Function<Unit> { tx ->
            val dose = tx.get(doseRef).toObject(DoseLog::class.java) ?: return@Function

            if (status == DoseStatus.TAKEN && dose.status != DoseStatus.TAKEN.name) {
                val medRef = medicationsRef.document(dose.medicationId)
                val medicine = tx.get(medRef).toObject(Medication::class.java)
                if (medicine != null) {
                    val left = (medicine.pillsRemaining - 1).coerceAtLeast(0)
                    tx.update(
                        medRef,
                        mapOf("pillsRemaining" to left, "lowStock" to (left <= medicine.refillThreshold))
                    )
                }
            }
            tx.update(doseRef, mapOf("status" to status.name, "actionTime" to System.currentTimeMillis()))
        }).await()
    }

    private companion object {
        const val TAG = "FirestoreRepo"
    }
}
