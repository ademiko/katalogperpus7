package com.example.katalogperpus7.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.katalogperpus7.data.model.Buku
import com.example.katalogperpus7.data.repository.BukuRepository
import kotlinx.coroutines.launch

class DetailBukuViewModel(
    private val repository: BukuRepository = BukuRepository()
) : ViewModel() {

    private val _bukuDetail = MutableLiveData<Buku?>()
    val bukuDetail: LiveData<Buku?> = _bukuDetail

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isDeleting = MutableLiveData<Boolean>(false)
    val isDeleting: LiveData<Boolean> = _isDeleting

    private val _deleteSuccess = MutableLiveData<Boolean>(false)
    val deleteSuccess: LiveData<Boolean> = _deleteSuccess

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun loadDetail(id: Long) {
        if (id <= 0) return
        _isLoading.value = true
        _errorMessage.value = null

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

    fun hapusBuku(id: Long) {
        if (id <= 0) return
        _isDeleting.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val result = repository.hapusBuku(id)
            _isDeleting.value = false
            result.onSuccess {
                _deleteSuccess.value = true
            }.onFailure { throwable ->
                _errorMessage.value = throwable.localizedMessage ?: "Gagal menghapus buku"
            }
        }
    }
}
