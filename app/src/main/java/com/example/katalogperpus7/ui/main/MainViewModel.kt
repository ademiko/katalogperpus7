package com.example.katalogperpus7.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.katalogperpus7.data.model.Buku
import com.example.katalogperpus7.data.repository.BukuRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: BukuRepository = BukuRepository()
) : ViewModel() {

    private val _bukuList = MutableLiveData<List<Buku>>(emptyList())
    val bukuList: LiveData<List<Buku>> = _bukuList

    private val _filteredList = MutableLiveData<List<Buku>>(emptyList())
    val filteredList: LiveData<List<Buku>> = _filteredList

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> = _errorMessage

    private val _totalCount = MutableLiveData<Int>(0)
    val totalCount: LiveData<Int> = _totalCount

    private val _tersediaCount = MutableLiveData<Int>(0)
    val tersediaCount: LiveData<Int> = _tersediaCount

    private val _habisCount = MutableLiveData<Int>(0)
    val habisCount: LiveData<Int> = _habisCount

    var currentFilter: String = "SEMUA"
        private set

    var currentQuery: String = ""
        private set

    private var searchJob: Job? = null

    fun loadBuku(query: String? = currentQuery) {
        currentQuery = query ?: ""
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val result = repository.getDaftarBuku(query = if (currentQuery.isBlank()) null else currentQuery)
            _isLoading.value = false
            result.onSuccess { list ->
                _bukuList.value = list
                updateStats(list)
                applyFilterAndSearch()
            }.onFailure { throwable ->
                _errorMessage.value = throwable.localizedMessage ?: "Terjadi kesalahan saat memuat data"
            }
        }
    }

    fun onSearchQueryChanged(newQuery: String) {
        currentQuery = newQuery
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400) // Debounce 400ms
            loadBuku(currentQuery)
        }
    }

    fun setFilter(filter: String) {
        currentFilter = filter
        applyFilterAndSearch()
    }

    private fun updateStats(list: List<Buku>) {
        _totalCount.value = list.size
        _tersediaCount.value = list.count { it.jumlahEksemplar > 0 }
        _habisCount.value = list.count { it.jumlahEksemplar <= 0 }
    }

    private fun applyFilterAndSearch() {
        val all = _bukuList.value ?: emptyList()
        val filtered = when (currentFilter.uppercase()) {
            "TERSEDIA" -> all.filter { it.jumlahEksemplar > 0 }
            "HABIS" -> all.filter { it.jumlahEksemplar <= 0 }
            else -> all
        }
        _filteredList.value = filtered
    }
}
