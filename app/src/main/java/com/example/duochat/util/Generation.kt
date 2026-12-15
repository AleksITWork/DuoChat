package com.example.duochat.util

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreSequences @Inject constructor(
    private val db: FirebaseFirestore
) {
    suspend fun next(name: String): Long = db.runTransaction { tx ->
        val ref = db.collection(COUNTERS)
            .document(name)

        val next = (tx.get(
            ref
        ).getLong(VALUE)
            ?: DEFAULT_SEQUENCE) + 1

        tx.set(
            ref, mapOf(
                VALUE to next
            )
        )
        next
    }
        .await()

    private companion object {
        const val COUNTERS = "counters"
        const val VALUE = "value"

        const val DEFAULT_SEQUENCE = 0L
    }
}