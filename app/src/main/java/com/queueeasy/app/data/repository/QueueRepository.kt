package com.queueeasy.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.queueeasy.app.data.model.Business
import com.queueeasy.app.data.model.QueueEntry
import com.queueeasy.app.data.model.QueueStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class QueueRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    // --- Business Operations ---

    suspend fun createBusiness(business: Business) {
        val doc = firestore.collection("businesses").document()
        val newBusiness = business.copy(businessId = doc.id)
        doc.set(newBusiness).await()
    }

    suspend fun getBusinessByOwner(ownerId: String): Business? {
        return firestore.collection("businesses")
            .whereEqualTo("ownerId", ownerId)
            .get()
            .await()
            .toObjects(Business::class.java)
            .firstOrNull()
    }

    suspend fun getBusinesses(category: String = "All"): List<Business> {
        val query = firestore.collection("businesses")
        return if (category == "All") {
            query.get().await().toObjects(Business::class.java)
        } else {
            query.whereEqualTo("category", category).get().await().toObjects(Business::class.java)
        }
    }

    fun getBusinessFlow(businessId: String): Flow<Business?> = callbackFlow {
        val listener = firestore.collection("businesses").document(businessId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                trySend(snapshot?.toObject(Business::class.java))
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateBusinessStatus(businessId: String, isOpen: Boolean? = null, isPaused: Boolean? = null) {
        val updates = mutableMapOf<String, Any>()
        isOpen?.let { updates["isOpen"] = it }
        isPaused?.let { updates["isPaused"] = it }
        firestore.collection("businesses").document(businessId).update(updates).await()
    }

    // --- Queue Operations ---

    suspend fun joinQueue(businessId: String, userId: String, userName: String): QueueEntry {
        return firestore.runTransaction { transaction ->
            val businessDoc = firestore.collection("businesses").document(businessId)
            val business = transaction.get(businessDoc).toObject(Business::class.java)
                ?: throw Exception("Business not found")

            if (!business.isOpen) throw Exception("Queue is closed")

            val newTokenNumber = business.totalTokens + 1
            
            // Create queue entry
            val queueDoc = firestore.collection("queues").document()
            val entry = QueueEntry(
                queueId = queueDoc.id,
                businessId = businessId,
                userId = userId,
                userName = userName,
                tokenNumber = newTokenNumber,
                status = QueueStatus.WAITING
            )
            
            transaction.set(queueDoc, entry)
            
            // Update business total tokens
            transaction.update(businessDoc, "totalTokens", newTokenNumber)
            
            entry
        }.await()
    }

    fun getActiveQueueForUser(userId: String): Flow<QueueEntry?> = callbackFlow {
        val listener = firestore.collection("queues")
            .whereEqualTo("userId", userId)
            .whereIn("status", listOf(QueueStatus.WAITING, QueueStatus.SERVING))
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                trySend(snapshot?.toObjects(QueueEntry::class.java)?.firstOrNull())
            }
        awaitClose { listener.remove() }
    }

    fun getWaitingCustomers(businessId: String): Flow<List<QueueEntry>> = callbackFlow {
        val listener = firestore.collection("queues")
            .whereEqualTo("businessId", businessId)
            .whereEqualTo("status", QueueStatus.WAITING)
            .orderBy("tokenNumber", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                trySend(snapshot?.toObjects(QueueEntry::class.java) ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    fun getServingCustomer(businessId: String): Flow<QueueEntry?> = callbackFlow {
        val listener = firestore.collection("queues")
            .whereEqualTo("businessId", businessId)
            .whereEqualTo("status", QueueStatus.SERVING)
            .limit(1)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                trySend(snapshot?.toObjects(QueueEntry::class.java)?.firstOrNull())
            }
        awaitClose { listener.remove() }
    }

    suspend fun cancelQueue(queueId: String) {
        firestore.collection("queues").document(queueId)
            .update("status", QueueStatus.CANCELLED, "updatedAt", System.currentTimeMillis())
            .await()
    }

    suspend fun updateQueueStatus(queueId: String, status: QueueStatus) {
        firestore.collection("queues").document(queueId)
            .update("status", status, "updatedAt", System.currentTimeMillis())
            .await()
    }

    // --- Owner Management ---

    suspend fun callNextCustomer(businessId: String) {
        val serving = firestore.collection("queues")
            .whereEqualTo("businessId", businessId)
            .whereEqualTo("status", QueueStatus.SERVING)
            .get()
            .await()
            .toObjects(QueueEntry::class.java)

        // Complete existing serving customers
        serving.forEach {
            updateQueueStatus(it.queueId, QueueStatus.COMPLETED)
        }

        // Find next waiting
        val next = firestore.collection("queues")
            .whereEqualTo("businessId", businessId)
            .whereEqualTo("status", QueueStatus.WAITING)
            .orderBy("tokenNumber", Query.Direction.ASCENDING)
            .limit(1)
            .get()
            .await()
            .toObjects(QueueEntry::class.java)
            .firstOrNull()

        next?.let {
            updateQueueStatus(it.queueId, QueueStatus.SERVING)
            
            // Update business current token
            firestore.collection("businesses").document(businessId)
                .update("currentToken", it.tokenNumber)
                .await()
        }
    }
    
    suspend fun skipCustomer(queueId: String, businessId: String) {
        updateQueueStatus(queueId, QueueStatus.SKIPPED)
        // Optionally call next automatically or let owner decide
    }

    suspend fun completeCustomer(queueId: String, businessId: String) {
        updateQueueStatus(queueId, QueueStatus.COMPLETED)
    }
}
