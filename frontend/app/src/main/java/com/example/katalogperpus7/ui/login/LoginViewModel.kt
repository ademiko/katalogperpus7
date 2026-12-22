package com.example.katalogperpus7.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.katalogperpus7.data.repository.BukuRepository
import com.example.katalogperpus7.data.session.SessionManager
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: BukuRepository = BukuRepository()
) : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _loginSuccess = MutableLiveData<Boolean>(false)
    val loginSuccess: LiveData<Boolean> = _loginSuccess

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isEmpty()) {
            _errorMessage.value = "Username dan password wajib diisi"
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val result = repository.login(username.trim(), password)
            _isLoading.value = false
            result.onSuccess { data ->
                SessionManager.saveAdmin(data.token, data.expiresAt)
                _loginSuccess.value = true
            }.onFailure { throwable ->
                _errorMessage.value = throwable.localizedMessage ?: "Login gagal"
            }
        }
    }
}
