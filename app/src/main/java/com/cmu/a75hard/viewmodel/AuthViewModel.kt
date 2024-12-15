package com.cmu.a75hard.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cmu.a75hard.model.user.UserDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import at.favre.lib.crypto.bcrypt.BCrypt
import com.cmu.a75hard.model.user.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val userId: Int) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(private val userDao: UserDao, private val firestoreViewModel: FirestoreViewModel) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> get() = _authState

    private val _registerState = MutableStateFlow<AuthState>(AuthState.Idle)
    val registerState: StateFlow<AuthState> get() = _registerState

    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance() // Instância do Firebase Authentication

    fun login(email: String, password: String) {
        if (email.isEmpty() || password.isEmpty()) {
            _authState.value = AuthState.Error("All fields must be filled")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            // Tenta obter o utilizador da base de dados local
            val localUser = userDao.getUserByEmail(email)

            if (localUser != null) {
                // Verifica a senha localmente usando BCrypt
                val result = BCrypt.verifyer().verify(password.toCharArray(), localUser.password)
                if (result.verified) {
                    _authState.value = AuthState.Success(localUser.userId)
                } else {
                    _authState.value = AuthState.Error("Invalid credentials")
                }
            } else {
                // Se o utilizador não estiver na base de dados local, verifica no Firebase Authentication
                try {
                    val authResult = FirebaseAuth.getInstance()
                        .signInWithEmailAndPassword(email, password)
                        .await() // Usa await para lidar com coroutines

                    // Se o login for bem-sucedido no Firebase, busca os dados do utilizador no Firestore
                    val firebaseUserId = authResult.user?.uid
                    if (firebaseUserId != null) {
                        val firestore = FirebaseFirestore.getInstance()
                        val userDoc = firestore.collection("users").document(email).get().await()

                        if (userDoc.exists()) {
                            // Extrai os dados do utilizador do Firestore
                            val firstName = userDoc.getString("firstName") ?: ""
                            val lastName = userDoc.getString("lastName") ?: ""
                            val address = userDoc.getString("address") ?: ""
                            val city = userDoc.getString("city") ?: ""
                            val height = userDoc.getLong("height")?.toInt() ?: 0
                            val weightLost = userDoc.getDouble("weightLost")?.toFloat() ?: 0.0f

                            // Encripta a senha antes de armazená-la localmente
                            val hashedPassword = BCrypt.withDefaults().hashToString(12, password.toCharArray())

                            // Cria um novo utilizador local com a senha encriptada
                            val newUser = com.cmu.a75hard.model.user.User(
                                firstName = firstName,
                                lastName = lastName,
                                email = email,
                                address = address,
                                city = city,
                                password = hashedPassword, // Salva a senha encriptada
                                height = height,
                                weightLost = weightLost
                            )

                            // Insere o utilizador na base de dados local
                            val userId = userDao.insert(newUser).toInt()
                            _authState.value = AuthState.Success(userId)
                        } else {
                            _authState.value = AuthState.Error("User data not found in Firestore")
                        }
                    } else {
                        _authState.value = AuthState.Error("Firebase authentication failed")
                    }
                } catch (e: Exception) {
                    _authState.value = AuthState.Error("Login failed: ${e.message}")
                }
            }
        }
    }


    fun register(
        firstName: String,
        lastName: String,
        email: String,
        address: String,
        city: String,
        height: String,
        password: String
    ) {
        _registerState.value = AuthState.Loading
        viewModelScope.launch {
            if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() ||
                address.isEmpty() || city.isEmpty() || height.isEmpty() || password.isEmpty()
            ) {
                _registerState.value = AuthState.Error("All fields are required")
                return@launch
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                _registerState.value = AuthState.Error("Invalid email format")
                return@launch
            }

            val heightValue = height.toIntOrNull()
            if (heightValue == null || heightValue !in 50..300) {
                _registerState.value = AuthState.Error("Invalid height")
                return@launch
            }

            val existingUser = userDao.getUserByEmail(email)
            if (existingUser != null) {
                _registerState.value = AuthState.Error("Email already registered")
                return@launch
            }

            val hashedPassword = BCrypt.withDefaults().hashToString(12, password.toCharArray())

            val newUser = User(
                firstName = firstName,
                lastName = lastName,
                email = email,
                address = address,
                city = city,
                height = heightValue,
                password = hashedPassword
            )

            try {
                // Cria utilizador no Firebase Authentication
                FirebaseAuth.getInstance()
                    .createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            viewModelScope.launch {
                                // Salva o usuário na base de dados local
                                val userId = userDao.insert(newUser).toInt()

                                // Usa o FirestoreViewModel para salvar os dados no Firestore
                                firestoreViewModel.saveUserToFirestore(newUser) { success, error ->
                                    if (success) {
                                        _registerState.value = AuthState.Success(userId)
                                    } else {
                                        _registerState.value = AuthState.Error("Firestore error: $error")
                                    }
                                }
                            }
                        } else {
                            _registerState.value =
                                AuthState.Error(task.exception?.message ?: "Firebase Authentication failed")
                        }
                    }
            } catch (e: Exception) {
                _registerState.value = AuthState.Error("Error during registration: ${e.message}")
            }
        }
    }



    // Verifica se o usuário está logado ao inicializar o aplicativo
    fun isUserLoggedIn(context: Context): Boolean {
        val sharedPref = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("userId", -1)
        return userId != -1
    }

    fun logout(context: Context) {
        val sharedPref = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
        sharedPref.edit().remove("userId").apply()
        _authState.value = AuthState.Idle
    }

    // Novos métodos para redefinir o estado
    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = AuthState.Idle
    }

}

