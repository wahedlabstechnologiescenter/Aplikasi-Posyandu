package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Child
import com.example.data.PosyanduDatabase
import com.example.data.PosyanduLog
import com.example.data.PosyanduRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PosyanduViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PosyanduRepository

    init {
        val db = PosyanduDatabase.getDatabase(application)
        repository = PosyanduRepository(db.posyanduDao())
    }

    val children: StateFlow<List<Child>> = repository.allChildren
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedChild = MutableStateFlow<Child?>(null)
    val selectedChild: StateFlow<Child?> = _selectedChild.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val selectedChildLogs: StateFlow<List<PosyanduLog>> = _selectedChild
        .flatMapLatest { child ->
            if (child != null) {
                repository.getLogsForChild(child.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectChild(child: Child?) {
        _selectedChild.value = child
    }

    fun saveChild(
        id: Int = 0,
        name: String,
        birthDate: String,
        gender: String,
        parentName: String,
        contactNo: String,
        birthWeight: Double,
        birthHeight: Double,
        notes: String
    ) {
        viewModelScope.launch {
            val child = Child(
                id = id,
                name = name,
                birthDate = birthDate,
                gender = gender,
                parentName = parentName,
                contactNo = contactNo,
                birthWeight = birthWeight,
                birthHeight = birthHeight,
                notes = notes
            )
            val newId = repository.insertChild(child)
            // If editing currently selected child or creating, keep updated
            if (_selectedChild.value?.id == id && id != 0) {
                _selectedChild.value = child
            } else if (id == 0) {
                _selectedChild.value = child.copy(id = newId.toInt())
            }
        }
    }

    fun deleteChild(child: Child) {
        viewModelScope.launch {
            repository.deleteChild(child.id)
            if (_selectedChild.value?.id == child.id) {
                _selectedChild.value = null
            }
        }
    }

    fun saveLog(
        id: Int = 0,
        childId: Int,
        date: String,
        weight: Double,
        height: Double,
        ageInMonths: Int,
        notes: String
    ) {
        viewModelScope.launch {
            val log = PosyanduLog(
                id = id,
                childId = childId,
                date = date,
                weight = weight,
                height = height,
                ageInMonths = ageInMonths,
                notes = notes
            )
            repository.insertLog(log)
        }
    }

    fun deleteLog(log: PosyanduLog) {
        viewModelScope.launch {
            repository.deleteLog(log.id)
        }
    }
}
