package com.example.finalprojectappsnativas.ui.report

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalprojectappsnativas.data.model.Report
import com.example.finalprojectappsnativas.data.repository.FirebaseRepository
import kotlinx.coroutines.launch

class ReportViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    private val _uploadStatus = MutableLiveData<Result<Unit>?>()
    val uploadStatus: LiveData<Result<Unit>?> = _uploadStatus

    fun sendReport(report: Report, imageUri: Uri?, contentResolver: ContentResolver) {
        viewModelScope.launch {
            // Pasamos el ContentResolver para que el repositorio pueda leer los bytes de la imagen de forma segura
            val result = repository.saveReport(report, imageUri, contentResolver)
            _uploadStatus.value = result
        }
    }

    fun resetStatus() {
        _uploadStatus.value = null
    }
}
