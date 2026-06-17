package com.edubridge.easpemob.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edubridge.easpemob.data.model.User
import com.edubridge.easpemob.data.repository.EduRepository
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: EduRepository) : ViewModel() {

    private val _authState = MutableLiveData<Result<User>>()
    val authState: LiveData<Result<User>> = _authState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            try {
                val user = repository.login(email, password)
                _authState.value = Result.success(user)
            } catch (e: Exception) {
                _authState.value = Result.failure(e)
            }
        }
    }

    fun register(user: User, password: String) {
        viewModelScope.launch {
            try {
                repository.register(user, password)
                _authState.value = Result.success(user)
            } catch (e: Exception) {
                _authState.value = Result.failure(e)
            }
        }
    }
}