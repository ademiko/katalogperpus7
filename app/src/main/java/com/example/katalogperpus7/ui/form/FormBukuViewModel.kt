package com.example.katalogperpus7.ui.form

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.katalogperpus7.data.model.Buku
import com.example.katalogperpus7.data.repository.BukuRepository
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

class FormBukuViewModel(
    private val repository: BukuRepository = BukuRepository()
) : ViewModel() {

    private val _bukuDetail = MutableLiveData<Buku?>()
    val bukuDetail: LiveData<Buku?> = _bukuDetail

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isSaving = MutableLiveData<Boolean>(false)
    val isSaving: LiveData<Boolean> = _isSaving

    private val _saveSuccess = MutableLiveData<Boolean>(false)
    val saveSuccess: LiveData<Boolean> = _saveSuccess

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _validationError = MutableLiveData<ValidationError?>()
    val validationError: LiveData<ValidationError?> = _validationError

    var isEditMode: Boolean = false
        private set

    var bukuId: Long = 0
        private set

    var capturedPhotoFile: File? = null

    data class ValidationError(
        val judulError: String? = null,
        val tahunError: String? = null,
        val stokError: String? = null
    )

    fun loadBukuDetail(id: Long) {
        if (id <= 0) return
        bukuId = id
        isEditMode = true
        _isLoading.value = true

        viewModelScope.launch {
            val result = repository.getDetailBuku(id)
            _isLoading.value = false
            result.onSuccess { buku ->
                _bukuDetail.value = buku
            }.onFailure { throwable ->
                _errorMessage.value = throwable.localizedMessage ?: "Gagal memuat detail buku"
            }
        }
    }

    fun validateAndSave(
        context: Context,
        judul: String,
        tahunStr: String,
        stok: Int
    ) {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val tahun = tahunStr.toIntOrNull()

        var judulError: String? = null
        var tahunError: String? = null
        var stokError: String? = null

        if (judul.isBlank()) {
            judulError = "Judul buku wajib diisi"
        }
        if (tahun == null || tahun < 1000 || tahun > currentYear) {
            tahunError = "Tahun terbit harus antara 1000 dan $currentYear"
        }
        if (stok < 0) {
            stokError = "Jumlah eksemplar minimal 0"
        }

        if (judulError != null || tahunError != null || stokError != null) {
            _validationError.value = ValidationError(judulError, tahunError, stokError)
            return
        }

        _validationError.value = null
        _isSaving.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val result = if (isEditMode) {
                repository.ubahBuku(context, bukuId, judul.trim(), tahun!!, stok, capturedPhotoFile)
            } else {
                repository.tambahBuku(context, judul.trim(), tahun!!, stok, capturedPhotoFile)
            }

            _isSaving.value = false
            result.onSuccess {
                _saveSuccess.value = true
            }.onFailure { throwable ->
                _errorMessage.value = throwable.localizedMessage ?: "Gagal menyimpan buku"
            }
        }
    }
}
