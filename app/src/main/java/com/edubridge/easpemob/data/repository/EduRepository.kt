package com.edubridge.easpemob.data.repository

import com.edubridge.easpemob.data.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.tasks.await

class EduRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // Auth
    suspend fun register(user: User, password: String) {
        val authResult = auth.createUserWithEmailAndPassword(user.email, password).await()
        val uid = authResult.user?.uid ?: throw Exception("Registration failed")
        val newUser = user.copy(uid = uid)
        db.collection("users").document(uid).set(newUser).await()
        // Initialize progress
        db.collection("learning_progress").document(uid).set(LearningProgress(userId = uid)).await()
    }

    suspend fun login(email: String, password: String): User {
        val authResult = auth.signInWithEmailAndPassword(email, password).await()
        val uid = authResult.user?.uid ?: throw Exception("Login failed")
        val snapshot = db.collection("users").document(uid).get().await()
        return snapshot.toObject(User::class.java) ?: throw Exception("User data not found")
    }

    fun logout() {
        auth.signOut()
    }

    // Materials
    suspend fun addMaterial(material: Material) {
        val ref = db.collection("materials").document()
        db.collection("materials").document(ref.id).set(material.copy(id = ref.id)).await()
    }

    suspend fun updateMaterial(material: Material) {
        db.collection("materials").document(material.id).set(material).await()
    }

    suspend fun getMaterials(): List<Material> {
        return db.collection("materials").get().await().toObjects(Material::class.java)
    }

    suspend fun deleteMaterial(materialId: String) {
        db.collection("materials").document(materialId).delete().await()
    }

    suspend fun markMaterialAsCompleted(userId: String, materialId: String) {
        db.collection("learning_progress").document(userId)
            .update("completedMaterials", FieldValue.arrayUnion(materialId))
            .await()
    }

    // Assignments
    suspend fun addAssignment(assignment: Assignment) {
        val ref = db.collection("assignments").document()
        db.collection("assignments").document(ref.id).set(assignment.copy(id = ref.id)).await()
    }

    suspend fun updateAssignment(assignment: Assignment) {
        db.collection("assignments").document(assignment.id).set(assignment).await()
    }

    suspend fun deleteAssignment(assignmentId: String) {
        db.collection("assignments").document(assignmentId).delete().await()
    }

    suspend fun getAssignments(): List<Assignment> {
        return db.collection("assignments").get().await().toObjects(Assignment::class.java)
    }

    // Submissions
    suspend fun submitAssignment(submission: Submission) {
        val ref = db.collection("submissions").document()
        db.collection("submissions").document(ref.id).set(submission.copy(id = ref.id)).await()
        // Increment assignment count in progress
        db.collection("learning_progress").document(submission.studentId)
            .update("totalAssignments", FieldValue.increment(1))
            .await()
    }

    suspend fun getSubmissions(assignmentId: String): List<Submission> {
        return db.collection("submissions")
            .whereEqualTo("assignmentId", assignmentId)
            .get().await().toObjects(Submission::class.java)
    }

    suspend fun updateSubmissionGrade(submissionId: String, grade: Int) {
        db.collection("submissions").document(submissionId).update("grade", grade).await()
    }

    // Quizzes
    suspend fun addQuiz(quiz: Quiz) {
        val ref = db.collection("quizzes").document()
        db.collection("quizzes").document(ref.id).set(quiz.copy(id = ref.id)).await()
    }

    suspend fun updateQuiz(quiz: Quiz) {
        db.collection("quizzes").document(quiz.id).set(quiz).await()
    }

    suspend fun deleteQuiz(quizId: String) {
        db.collection("quizzes").document(quizId).delete().await()
    }

    suspend fun addQuestion(question: Question) {
        val ref = db.collection("questions").document()
        db.collection("questions").document(ref.id).set(question.copy(id = ref.id)).await()
    }

    suspend fun getQuizzes(): List<Quiz> {
        return db.collection("quizzes").get().await().toObjects(Quiz::class.java)
    }

    suspend fun getQuestions(quizId: String): List<Question> {
        return db.collection("questions").whereEqualTo("quizId", quizId).get().await().toObjects(Question::class.java)
    }

    suspend fun saveQuizResult(result: QuizResult) {
        val ref = db.collection("quiz_results").document()
        db.collection("quiz_results").document(ref.id).set(result.copy(id = ref.id)).await()
        // Increment quiz count in progress
        db.collection("learning_progress").document(result.studentId)
            .update("totalQuizzes", FieldValue.increment(1))
            .await()
    }

    suspend fun getQuizResults(studentId: String): List<QuizResult> {
        return db.collection("quiz_results")
            .whereEqualTo("studentId", studentId)
            .get().await().toObjects(QuizResult::class.java)
    }

    suspend fun getAllQuizResults(): List<QuizResult> {
        return db.collection("quiz_results").get().await().toObjects(QuizResult::class.java)
    }

    // Progress & Achievements
    suspend fun getLearningProgress(userId: String): LearningProgress? {
        return db.collection("learning_progress").document(userId).get().await().toObject(LearningProgress::class.java)
    }

    suspend fun getAchievements(userId: String): List<Achievement> {
        return db.collection("achievements")
            .whereEqualTo("userId", userId)
            .get().await().toObjects(Achievement::class.java)
    }
}