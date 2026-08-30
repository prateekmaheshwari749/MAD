package com.queueeasy.app.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

enum class UserRole {
    CUSTOMER, OWNER
}

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.CUSTOMER,
    val profileImage: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class Business(
    val businessId: String = "",
    val ownerId: String = "",
    val name: String = "",
    val category: String = "Other",
    val address: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val averageServiceTime: Int = 10,
    val isOpen: Boolean = true,
    val isPaused: Boolean = false,
    val currentToken: Int = 0,
    val totalTokens: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

enum class QueueStatus {
    WAITING, SERVING, COMPLETED, SKIPPED, CANCELLED
}

data class QueueEntry(
    val queueId: String = "",
    val businessId: String = "",
    val userId: String = "",
    val userName: String = "",
    val tokenNumber: Int = 0,
    val status: QueueStatus = QueueStatus.WAITING,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
