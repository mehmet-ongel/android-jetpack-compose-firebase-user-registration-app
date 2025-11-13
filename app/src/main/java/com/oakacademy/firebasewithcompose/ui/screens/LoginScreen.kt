package com.oakacademy.firebasewithcompose.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.oakacademy.firebasewithcompose.enums.UserEnums

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navController: NavController,
    auth : FirebaseAuth = FirebaseAuth.getInstance(),
    context: Context = LocalContext.current
){

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var buttonEnabled by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {

        val currentUser = auth.currentUser

        if (currentUser != null){
            navController.navigate(UserEnums.USER_LISTING_PAGE.route){
                popUpTo(route = UserEnums.LOGIN_SCREEN.route){inclusive = true}
            }
        }

    }

    Scaffold(

        topBar = {
            TopAppBar(
                title = {
                    Text("Login Screen", color = MaterialTheme.colorScheme.onPrimary)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(30.dp))
            OutlinedTextField(
                value = email,
                onValueChange = {email = it},
                label = {Text("Enter email")},
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            Spacer(Modifier.height(3.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {password = it},
                label = {Text("Enter password")},
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {

                    val icon = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff

                    IconButton(
                        onClick = {

                            passwordVisible = !passwordVisible

                        }
                    ) {
                        Icon(imageVector = icon, contentDescription = if (passwordVisible) "Hide Password" else "Show Password")
                    }

                }
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    //Handle the login process
                    buttonEnabled = true

                    auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                // Sign in success, update UI with the signed-in user's information
                                buttonEnabled = false
                                Toast.makeText(
                                    context,
                                    "Login successful",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navController.navigate(UserEnums.USER_LISTING_PAGE.route){
                                    popUpTo(route = UserEnums.LOGIN_SCREEN.route){inclusive = true}
                                }
                            } else {
                                // If sign in fails, display a message to the user.
                                Toast.makeText(
                                    context,
                                    task.exception?.localizedMessage,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }


                },
                enabled = email.isNotEmpty() && password.isNotEmpty() && !buttonEnabled
            ) {
                Text("Login")
            }
            Spacer(Modifier.height(3.dp))
            Button(
                onClick = {
                    navController.navigate(UserEnums.SIGNUP_SCREEN.route)
                }
            ) {
                Text("Signup")
            }

            Spacer(Modifier.height(3.dp))
            Button(
                onClick = {
                    navController.navigate(route = UserEnums.RESET_PASSWORD_SCREEN.route)
                }
            ) {
                Text("Forgot My Password")
            }

            Spacer(Modifier.height(3.dp))
            Button(
                onClick = {
                    navController.navigate(route = UserEnums.LOGIN_WITH_PHONE_SCREEN.route)
                }
            ) {
                Text("Login with Phone")
            }

        }

    }

}

















