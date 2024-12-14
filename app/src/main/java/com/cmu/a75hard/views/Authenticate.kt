package com.cmu.a75hard.views

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cmu.a75hard.R
import com.cmu.a75hard.model.user.User
import com.cmu.a75hard.model.user.UserDao
import kotlinx.coroutines.launch
import at.favre.lib.crypto.bcrypt.BCrypt

val customFont = FontFamily(
    Font(R.font.sport_font)
)

@Composable
fun LoginScreen(navController: NavController, userDao: UserDao) {

    // Obtenção das strings a serem usadas em callbacks
    val invalidCredentialsStr = stringResource(R.string.invalid_credentials)
    val loginStr = stringResource(R.string.login)
    val signUpStr = stringResource(R.string.sign_up)
    val signInWithGoogleStr = stringResource(R.string.sign_in_with_google)
    val googleIconDescription = stringResource(R.string.google_icon_content_description)
    val seventyFiveLabel = stringResource(R.string.app_number_75)
    val emailLabel = stringResource(R.string.email)
    val passwordLabel = stringResource(R.string.password)

    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val errorMessage = remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Texto "75"
            Box(
                modifier = Modifier
                    .padding(bottom = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = seventyFiveLabel,
                    style = TextStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 150.sp,
                        fontFamily = customFont,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // Email
            OutlinedTextField(
                value = email.value,
                onValueChange = {
                    email.value = it
                    errorMessage.value = ""
                },
                label = { Text(emailLabel, color = MaterialTheme.colorScheme.onBackground) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp),
                shape = RoundedCornerShape(5.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.onSurface
                )
            )

            // Password
            OutlinedTextField(
                value = password.value,
                onValueChange = {
                    password.value = it
                    errorMessage.value = ""
                },
                label = { Text(passwordLabel, color = MaterialTheme.colorScheme.onBackground) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(5.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.onSurface
                )
            )

            // Mensagem de erro
            if (errorMessage.value.isNotEmpty()) {
                Text(
                    text = errorMessage.value,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp),
                    style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(100.dp))

            // Botão Login
            Button(
                onClick = {
                    coroutineScope.launch {
                        val user = userDao.getUserByEmail(email.value)

                        if (user != null) {
                            val result = BCrypt.verifyer().verify(password.value.toCharArray(), user.password)

                            if (result.verified) {
                                // Salve o userId no SharedPreferences
                                val sharedPref = navController.context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
                                sharedPref.edit().putInt("userId", user.userId).apply()

                                // Navegue para a próxima tela
                                navController.navigate("dailyTasks")
                            } else {
                                errorMessage.value = invalidCredentialsStr
                            }
                        } else {
                            errorMessage.value = invalidCredentialsStr
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(loginStr, color = MaterialTheme.colorScheme.onPrimary)
            }

            // Botão Sign Up
            OutlinedButton(
                onClick = { navController.navigate("SignUpScreen") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(signUpStr, color = MaterialTheme.colorScheme.primary)
            }

            // Botão Sign in with Google
            OutlinedButton(
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_google_logo),
                        contentDescription = googleIconDescription,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        signInWithGoogleStr,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun SignUpScreen(navController: NavController, userDao: UserDao) {

    // Obtenção das strings necessárias
    val fillAllFieldsStr = stringResource(R.string.fill_all_fields)
    val emailInvalidStr = stringResource(R.string.invalid_email)
    val heightInvalidStr = stringResource(R.string.invalid_height) // Nova string para altura inválida
    val emailAlreadyRegisteredStr = stringResource(R.string.email_already_registered)
    val registerStr = stringResource(R.string.register)
    val signInStr = stringResource(R.string.login)

    val firstName = remember { mutableStateOf("") }
    val lastName = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val address = remember { mutableStateOf("") }
    val city = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val height = remember { mutableStateOf("") }

    val errorMessage = remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    // Função para validar o e-mail
    fun isEmailValid(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    // Função para validar a altura
    fun isHeightValid(height: String): Boolean {
        val heightValue = height.toIntOrNull()
        return heightValue != null && heightValue in 50..300
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 25.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = firstName.value,
                    onValueChange = {
                        firstName.value = it
                        errorMessage.value = ""
                    },
                    label = { Text(stringResource(R.string.first_name), color = MaterialTheme.colorScheme.onBackground) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                )

                OutlinedTextField(
                    value = lastName.value,
                    onValueChange = {
                        lastName.value = it
                        errorMessage.value = ""
                    },
                    label = { Text(stringResource(R.string.last_name), color = MaterialTheme.colorScheme.onBackground) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                )

                OutlinedTextField(
                    value = email.value,
                    onValueChange = {
                        email.value = it
                        errorMessage.value = ""
                    },
                    label = { Text(stringResource(R.string.email), color = MaterialTheme.colorScheme.onBackground) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                )

                OutlinedTextField(
                    value = address.value,
                    onValueChange = {
                        address.value = it
                        errorMessage.value = ""
                    },
                    label = { Text(stringResource(R.string.address), color = MaterialTheme.colorScheme.onBackground) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                )

                OutlinedTextField(
                    value = city.value,
                    onValueChange = {
                        city.value = it
                        errorMessage.value = ""
                    },
                    label = { Text(stringResource(R.string.city), color = MaterialTheme.colorScheme.onBackground) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                )

                OutlinedTextField(
                    value = height.value,
                    onValueChange = {
                        height.value = it
                        errorMessage.value = ""
                    },
                    label = { Text(stringResource(R.string.height_cm), color = MaterialTheme.colorScheme.onBackground) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                )

                OutlinedTextField(
                    value = password.value,
                    onValueChange = {
                        password.value = it
                        errorMessage.value = ""
                    },
                    label = { Text(stringResource(R.string.password), color = MaterialTheme.colorScheme.onBackground) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                if (errorMessage.value.isNotEmpty()) {
                    Text(
                        text = errorMessage.value,
                        color = MaterialTheme.colorScheme.error,
                        style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }

            Button(
                onClick = {
                    coroutineScope.launch {
                        errorMessage.value = ""

                        if (firstName.value.isEmpty() || lastName.value.isEmpty() ||
                            email.value.isEmpty() || address.value.isEmpty() ||
                            city.value.isEmpty() || password.value.isEmpty()
                        ) {
                            errorMessage.value = fillAllFieldsStr
                        } else if (!isEmailValid(email.value)) {
                            errorMessage.value = emailInvalidStr // Erro para email inválido
                        } else if (!isHeightValid(height.value)) {
                            errorMessage.value = heightInvalidStr // Erro para altura inválida
                        } else {
                            val existingUser = userDao.getUserByEmail(email.value)

                            if (existingUser != null) {
                                errorMessage.value = emailAlreadyRegisteredStr
                            } else {
                                val hashedPassword = BCrypt.withDefaults().hashToString(12, password.value.toCharArray())

                                val newUser = User(
                                    firstName = firstName.value,
                                    lastName = lastName.value,
                                    email = email.value,
                                    address = address.value,
                                    city = city.value,
                                    height = height.value.toIntOrNull() ?: 0,
                                    password = hashedPassword
                                )

                                val userId = userDao.insert(newUser).toInt()

                                // Salve o userId no SharedPreferences
                                val sharedPref = navController.context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
                                sharedPref.edit().putInt("userId", userId).apply()

                                navController.navigate("dailyTasks")
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(registerStr, color = MaterialTheme.colorScheme.onPrimary)
            }

            OutlinedButton(
                onClick = { navController.navigate("loginScreen") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(signInStr, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}



