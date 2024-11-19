package com.cmu.a75hard.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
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
    Font(R.font.sport_font) // Substitua "sport_font" pelo nome do arquivo de fonte
)

@Composable
fun LoginScreen(navController: NavController, userDao: UserDao) {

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
            // Placeholder for the text "75"
            Box(
                modifier = Modifier
                    .padding(bottom = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "75",
                    style = TextStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 150.sp,
                        fontFamily = customFont,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // Email TextField
            OutlinedTextField(
                value = email.value,
                onValueChange = {
                    email.value = it
                    errorMessage.value = "" // Limpa a mensagem de erro
                },
                label = { Text("Email", color = MaterialTheme.colorScheme.onBackground) },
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

            // Password TextField
            OutlinedTextField(
                value = password.value,
                onValueChange = {
                    password.value = it
                    errorMessage.value = "" // Limpa a mensagem de erro
                },
                label = { Text("Password", color = MaterialTheme.colorScheme.onBackground) },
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

            // Error Message
            if (errorMessage.value.isNotEmpty()) {
                Text(
                    text = errorMessage.value,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp),
                    style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(100.dp))

            // Login Button
            Button(
                onClick = {
                    coroutineScope.launch {
                        val user = userDao.getUserByEmail(email.value)

                        if (user != null) {
                            val result = BCrypt.verifyer().verify(password.value.toCharArray(), user.password)

                            if (result.verified) {
                                navController.navigate("dailyTasks")
                            } else {
                                errorMessage.value = "Credenciais inválidas. Por favor, tente novamente."
                            }
                        } else {
                            errorMessage.value = "Credenciais inválidas. Por favor, tente novamente."
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Login", color = MaterialTheme.colorScheme.onPrimary)
            }

            // Sign Up Button
            OutlinedButton(
                onClick = { navController.navigate("SignUpScreen") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Sign Up", color = MaterialTheme.colorScheme.primary)
            }

            // Sign in with Google Button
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
                        contentDescription = "Google Icon",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign in with Google", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}



@Composable
fun SignUpScreen(navController: NavController, userDao: UserDao) {

    val firstName = remember { mutableStateOf("") }
    val lastName = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val address = remember { mutableStateOf("") }
    val city = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val height = remember { mutableStateOf("") }

    // Estado para armazenar a mensagem de erro geral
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Inputs at the top
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 25.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Primeiro Nome TextField
                OutlinedTextField(
                    value = firstName.value,
                    onValueChange = {
                        firstName.value = it
                        errorMessage.value = "" // Limpa a mensagem de erro ao editar
                    },
                    label = { Text("Firstname", color = MaterialTheme.colorScheme.onBackground) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                )

                // Sobrenome TextField
                OutlinedTextField(
                    value = lastName.value,
                    onValueChange = {
                        lastName.value = it
                        errorMessage.value = "" // Limpa a mensagem de erro ao editar
                    },
                    label = { Text("LastName", color = MaterialTheme.colorScheme.onBackground) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                )

                // Email TextField
                OutlinedTextField(
                    value = email.value,
                    onValueChange = {
                        email.value = it
                        errorMessage.value = "" // Limpa a mensagem de erro ao editar
                    },
                    label = { Text("Email", color = MaterialTheme.colorScheme.onBackground) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                )

                // Address TextField
                OutlinedTextField(
                    value = address.value,
                    onValueChange = {
                        address.value = it
                        errorMessage.value = "" // Limpa a mensagem de erro ao editar
                    },
                    label = { Text("Address", color = MaterialTheme.colorScheme.onBackground) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                )

                // City TextField
                OutlinedTextField(
                    value = city.value,
                    onValueChange = {
                        city.value = it
                        errorMessage.value = "" // Limpa a mensagem de erro ao editar
                    },
                    label = { Text("City", color = MaterialTheme.colorScheme.onBackground) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                )

                // Altura TextField
                OutlinedTextField(
                    value = height.value,
                    onValueChange = {
                        height.value = it
                        errorMessage.value = "" // Limpa a mensagem de erro ao editar
                    },
                    label = { Text("Height (cm)", color = MaterialTheme.colorScheme.onBackground) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp)
                )

                // Palavra-Passe TextField
                OutlinedTextField(
                    value = password.value,
                    onValueChange = {
                        password.value = it
                        errorMessage.value = "" // Limpa a mensagem de erro ao editar
                    },
                    label = { Text("Password", color = MaterialTheme.colorScheme.onBackground) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                // Error Message
                if (errorMessage.value.isNotEmpty()) {
                    Text(
                        text = errorMessage.value,
                        color = MaterialTheme.colorScheme.error,
                        style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    )
                }

            }

            // Botão de Registro
            Button(
                onClick = {
                    coroutineScope.launch {
                        // Reset no estado de erro
                        errorMessage.value = ""

                        // Validações
                        if (firstName.value.isEmpty() || lastName.value.isEmpty() ||
                            email.value.isEmpty() || address.value.isEmpty() ||
                            city.value.isEmpty() || password.value.isEmpty()
                        ) {
                            errorMessage.value = "Por favor, preencha todos os campos."
                        } else {
                            val existingUser = userDao.getUserByEmail(email.value)

                            if (existingUser != null) {
                                errorMessage.value = "Email já registrado. Tente outro."
                            } else {
                                val hashedPassword = BCrypt.withDefaults().hashToString(12, password.value.toCharArray())

                                val newUser = User(
                                    firstName = firstName.value,
                                    lastName = lastName.value,
                                    email = email.value,
                                    address = address.value,
                                    city = city.value,
                                    height = height.value.toIntOrNull() ?: 0, // Converte para Int, padrão 0 se inválido
                                    password = hashedPassword
                                )

                                userDao.insert(newUser) // Adiciona o usuário ao banco de dados
                                navController.navigate("dailyTasks") // Navega para outra tela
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
                Text("Register", color = MaterialTheme.colorScheme.onPrimary)
            }

            // Botão de Login
            OutlinedButton(
                onClick = { navController.navigate("loginScreen") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Sign In", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}



