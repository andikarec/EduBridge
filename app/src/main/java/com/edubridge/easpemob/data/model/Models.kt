package com.edubridge.easpemob.data.model

import com.google.firebase.Timestamp

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val role: String = "", // "Siswa" or "Pemateri"
    val createdAt: Timestamp = Timestamp.now()
)

data class Material(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val content: String = "",
    val videoUrl: String = "",
    val category: String = "UMUM",
    val chapters: String = "1 Bab",
    val progress: Int = 0,
    val badge: String = "", // "TRENDING", "NEW", etc.
    val instructorId: String = "",
    val instructorName: String = "",
    val createdAt: Timestamp = Timestamp.now()
)

data class ChatMessage(
    val id: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val message: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val attachmentUrl: String? = null,
    val attachmentName: String? = null,
    val attachmentType: String? = null // e.g., "pdf", "image"
)

data class Assignment(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val deadline: Timestamp? = null,
    val instructorId: String = "",
    val createdAt: Timestamp = Timestamp.now()
)

data class Submission(
    val id: String = "",
    val assignmentId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val answer: String = "", // Text or Link
    val submittedAt: Timestamp = Timestamp.now(),
    val grade: Int? = null
)

data class Quiz(
    val id: String = "",
    val title: String = "",
    val instructorId: String = "",
    val createdAt: Timestamp = Timestamp.now()
)

data class Question(
    val id: String = "",
    val quizId: String = "",
    val questionText: String = "",
    val options: List<String> = emptyList(),
    val correctAnswerIndex: Int = 0
)

data class QuizResult(
    val id: String = "",
    val quizId: String = "",
    val quizTitle: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val completedAt: Timestamp = Timestamp.now()
)

data class LearningProgress(
    val userId: String = "",
    val completedMaterials: List<String> = emptyList(),
    val averageGrade: Double = 0.0,
    val totalQuizzes: Int = 0,
    val totalAssignments: Int = 0
)

data class Achievement(
    val id: String = "",
    val userId: String = "",
    val name: String = "", // e.g., "Perfect Score", "Semangat Belajar"
    val dateEarned: Timestamp = Timestamp.now()
)