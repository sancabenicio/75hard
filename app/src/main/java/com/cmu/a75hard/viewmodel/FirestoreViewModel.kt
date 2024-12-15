package com.cmu.a75hard.viewmodel

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import com.cmu.a75hard.model.user.User
import com.google.firebase.firestore.FirebaseFirestore

class FirestoreViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    fun saveUserToFirestore(user: User, onComplete: (Boolean, String?) -> Unit) {
        val userMap = mapOf(
            "firstName" to user.firstName,
            "lastName" to user.lastName,
            "email" to user.email,
            "address" to user.address,
            "city" to user.city,
            "height" to user.height,
            "weightLost" to user.weightLost
        )

        firestore.collection("users")
            .document(user.email) // Usa o email como ID único
            .set(userMap)
            .addOnSuccessListener {
                onComplete(true, null) // Sucesso
            }
            .addOnFailureListener { exception ->
                onComplete(false, exception.message) // Falhou
            }
    }

    // Função para buscar um usuário do Firestore
    fun getUserFromFirestore(email: String, onComplete: (User?, String?) -> Unit) {
        firestore.collection("users")
            .document(email)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val user = User(
                        firstName = document.getString("firstName") ?: "",
                        lastName = document.getString("lastName") ?: "",
                        email = document.getString("email") ?: "",
                        address = document.getString("address") ?: "",
                        city = document.getString("city") ?: "",
                        height = document.getLong("height")?.toInt() ?: 0,
                        weightLost = document.getDouble("weightLost")?.toFloat() ?: 0.0f,
                        password = "" // A senha não será retornada pelo Firestore
                    )
                    onComplete(user, null)
                } else {
                    onComplete(null, "User not found")
                }
            }
            .addOnFailureListener { exception ->
                onComplete(null, exception.message)
            }
    }

    // Função para atualizar um usuário no Firestore
    fun updateUserInFirestore(user: User, onComplete: (Boolean, String?) -> Unit) {
        val userMap = mapOf(
            "firstName" to user.firstName,
            "lastName" to user.lastName,
            "address" to user.address,
            "city" to user.city,
            "height" to user.height,
            "weightLost" to user.weightLost
        )

        firestore.collection("users")
            .document(user.email)
            .update(userMap)
            .addOnSuccessListener {
                onComplete(true, null)
            }
            .addOnFailureListener { exception ->
                onComplete(false, exception.message)
            }
    }

    fun saveFeedback(userId: Int, feedbackText: String, onComplete: (Boolean, String?) -> Unit) {
        val firestore = FirebaseFirestore.getInstance()

        val feedbackData = mapOf(
            "userId" to userId,
            "feedbackText" to feedbackText,
            "timestamp" to System.currentTimeMillis() // Adiciona um timestamp
        )

        firestore.collection("feedback")
            .add(feedbackData)
            .addOnSuccessListener {
                onComplete(true, null) // Sucesso
            }
            .addOnFailureListener { exception ->
                onComplete(false, exception.message) // Falha
            }
    }
}
