package com.example.finalprojectappsnativas.ui.directory

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalprojectappsnativas.data.model.Institution
import com.example.finalprojectappsnativas.data.repository.FirebaseRepository
import kotlinx.coroutines.launch

class DirectoryViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    private val _institutions = MutableLiveData<List<Institution>>()
    val institutions: LiveData<List<Institution>> = _institutions

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    init {
        fetchInstitutions()
    }

    fun fetchInstitutions() {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.getInstitutions()
            if (result.isSuccess) {
                _institutions.value = result.getOrNull() ?: emptyList()
            }
            _loading.value = false
        }
    }
}
