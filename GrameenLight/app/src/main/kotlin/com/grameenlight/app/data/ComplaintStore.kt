package com.grameenlight.app.data

import com.grameenlight.app.model.Complaint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ComplaintStore {

    private val _complaints = MutableStateFlow<List<Complaint>>(emptyList())
    val complaints: StateFlow<List<Complaint>> = _complaints.asStateFlow()

    fun addComplaint(complaint: Complaint) {
        _complaints.value = listOf(complaint) + _complaints.value
    }
}