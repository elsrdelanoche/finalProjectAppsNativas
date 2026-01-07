package com.example.finalprojectappsnativas.ui.map

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalprojectappsnativas.data.model.Report
import com.example.finalprojectappsnativas.data.repository.FirebaseRepository
import kotlinx.coroutines.launch

class MapViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    private val _reports = MutableLiveData<List<Report>>()
    val reports: LiveData<List<Report>> = _reports

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    init {
        fetchReports()
    }

    fun fetchReports() {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.getReports()
            if (result.isSuccess) {
                _reports.value = result.getOrNull() ?: emptyList()
            }
            _loading.value = false
        }
    }
}
