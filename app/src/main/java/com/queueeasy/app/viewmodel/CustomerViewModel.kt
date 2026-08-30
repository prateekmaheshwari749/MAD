package com.queueeasy.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.queueeasy.app.data.model.Business
import com.queueeasy.app.data.model.QueueEntry
import com.queueeasy.app.data.repository.QueueRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CustomerViewModel(
    private val repository: QueueRepository = QueueRepository()
) : ViewModel() {

    private val _businesses = MutableStateFlow<List<Business>>(emptyList())
    val businesses: StateFlow<List<Business>> = _businesses

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory

    private val _businessDetails = MutableStateFlow<Business?>(null)
    val businessDetails: StateFlow<Business?> = _businessDetails

    private val _activeQueue = MutableStateFlow<QueueEntry?>(null)
    val activeQueue: StateFlow<QueueEntry?> = _activeQueue

    fun loadBusinesses(category: String = "All") {
        viewModelScope.launch {
            _isLoading.value = true
            _selectedCategory.value = category
            try {
                val list = repository.getBusinesses(category)
                _businesses.value = list
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadBusinessDetails(businessId: String) {
        viewModelScope.launch {
            repository.getBusinessFlow(businessId).collect {
                _businessDetails.value = it
            }
        }
    }

    fun observeActiveQueue(userId: String) {
        viewModelScope.launch {
            repository.getActiveQueueForUser(userId).collect {
                _activeQueue.value = it
            }
        }
    }

    fun joinQueue(businessId: String, userId: String, userName: String, onResult: (QueueEntry?, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val entry = repository.joinQueue(businessId, userId, userName)
                onResult(entry, null)
            } catch (e: Exception) {
                onResult(null, e.message)
            }
        }
    }

    fun cancelQueue(queueId: String) {
        viewModelScope.launch {
            try {
                repository.cancelQueue(queueId)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
