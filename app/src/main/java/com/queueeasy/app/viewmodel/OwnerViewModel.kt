package com.queueeasy.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.queueeasy.app.data.model.Business
import com.queueeasy.app.data.model.QueueEntry
import com.queueeasy.app.data.model.QueueStatus
import com.queueeasy.app.data.repository.QueueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OwnerViewModel(
    private val repository: QueueRepository = QueueRepository()
) : ViewModel() {

    private val _business = MutableStateFlow<Business?>(null)
    val business: StateFlow<Business?> = _business

    private val _waitingCustomers = MutableStateFlow<List<QueueEntry>>(emptyList())
    val waitingCustomers: StateFlow<List<QueueEntry>> = _waitingCustomers

    private val _servingCustomer = MutableStateFlow<QueueEntry?>(null)
    val servingCustomer: StateFlow<QueueEntry?> = _servingCustomer

    fun loadOwnerBusiness(ownerId: String) {
        viewModelScope.launch {
            val b = repository.getBusinessByOwner(ownerId)
            _business.value = b
            if (b != null) {
                // Listen to waiting customers
                launch {
                    repository.getWaitingCustomers(b.businessId).collect {
                        _waitingCustomers.value = it
                    }
                }
                // Listen to serving customer
                launch {
                    repository.getServingCustomer(b.businessId).collect {
                        _servingCustomer.value = it
                    }
                }
            }
        }
    }

    fun callNext() {
        val b = _business.value ?: return
        viewModelScope.launch {
            repository.callNextCustomer(b.businessId)
            refreshBusiness()
        }
    }

    fun skipCustomer(queueId: String) {
        val b = _business.value ?: return
        viewModelScope.launch {
            repository.skipCustomer(queueId, b.businessId)
            refreshBusiness()
        }
    }

    fun completeCustomer(queueId: String) {
        val b = _business.value ?: return
        viewModelScope.launch {
            repository.completeCustomer(queueId, b.businessId)
            refreshBusiness()
        }
    }

    private suspend fun refreshBusiness() {
        _business.value?.let {
            val updated = repository.getBusinessByOwner(it.ownerId)
            _business.value = updated
        }
    }

    fun updateQueueStatus(queueId: String, status: QueueStatus) {
        viewModelScope.launch {
            repository.updateQueueStatus(queueId, status)
        }
    }

    fun toggleQueueStatus(isOpen: Boolean) {
        val b = _business.value ?: return
        viewModelScope.launch {
            repository.updateBusinessStatus(b.businessId, isOpen = isOpen)
            _business.value = _business.value?.copy(isOpen = isOpen)
        }
    }

    fun createBusiness(business: Business) {
        viewModelScope.launch {
            repository.createBusiness(business)
            _business.value = repository.getBusinessByOwner(business.ownerId)
        }
    }
}
