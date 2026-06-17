package com.edubridge.easpemob.ui.student.progress

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edubridge.easpemob.data.model.Achievement
import com.edubridge.easpemob.data.model.LearningProgress
import com.edubridge.easpemob.data.model.QuizResult
import com.edubridge.easpemob.data.repository.EduRepository
import kotlinx.coroutines.launch

class ProgressViewModel(private val repository: EduRepository) : ViewModel() {

    private val _progress = MutableLiveData<LearningProgress?>()
    val progress: LiveData<LearningProgress?> = _progress

    private val _quizResults = MutableLiveData<List<QuizResult>>()
    val quizResults: LiveData<List<QuizResult>> = _quizResults

    private val _achievements = MutableLiveData<List<Achievement>>()
    val achievements: LiveData<List<Achievement>> = _achievements

    fun loadStudentProgress(userId: String) {
        viewModelScope.launch {
            try {
                _progress.value = repository.getLearningProgress(userId)
                _quizResults.value = repository.getQuizResults(userId)
                _achievements.value = repository.getAchievements(userId)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}