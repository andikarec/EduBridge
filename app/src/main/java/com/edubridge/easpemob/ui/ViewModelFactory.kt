package com.edubridge.easpemob.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.ui.auth.AuthViewModel
import com.edubridge.easpemob.ui.student.progress.ProgressViewModel

class ViewModelFactory(private val repository: EduRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ProgressViewModel::class.java) -> {
                ProgressViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}