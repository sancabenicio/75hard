package com.cmu.a75hard.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cmu.a75hard.model.user.UserDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import at.favre.lib.crypto.bcrypt.BCrypt

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val userId: Int) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(private val userDao: UserDao) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> get() = _authState

    private val _registerState = MutableStateFlow<AuthState>(AuthState.Idle)
    val registerState: StateFlow<AuthState> get() = _registerState

    fun login(email: String, password: String) {
        if (email.isEmpty() || password.isEmpty()) {
            _authState.value = AuthState.Error("All fields must be filled")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val user = userDao.getUserByEmail(email)
            if (user != null) {
                val result = BCrypt.verifyer().verify(password.toCharArray(), user.password)
                if (result.verified) {
                    _authState.value = AuthState.Success(user.userId)
                } else {
                    _authState.value = AuthState.Error("Invalid credentials")
                }
            } else {
                _authState.value = AuthState.Error("Invalid credentials")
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

            val newUser = com.cmu.a75hard.model.user.User(
                firstName = firstName,
                lastName = lastName,
                email = email,
                address = address,
                city = city,
                height = heightValue,
                password = hashedPassword
            )

            val userId = userDao.insert(newUser).toInt()
            _registerState.value = AuthState.Success(userId)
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

