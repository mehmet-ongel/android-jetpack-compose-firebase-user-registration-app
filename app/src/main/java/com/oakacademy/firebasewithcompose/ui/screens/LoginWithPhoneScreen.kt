package com.oakacademy.firebasewithcompose.ui.screens

import android.app.Activity
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.oakacademy.firebasewithcompose.enums.UserEnums
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginWithPhoneScreen(
    navController: NavController,
    auth: FirebaseAuth = FirebaseAuth.getInstance(),
    context: Activity
){

    var phoneNumber by remember { mutableStateOf("") }
    var verificationCode by remember { mutableStateOf("") }
    var isSMSSent by remember { mutableStateOf(false) }
    var isVerified by remember { mutableStateOf(false) }
    var verificationId by remember { mutableStateOf("") }

    val mCallbacks = remember {

        object : PhoneAuthProvider.OnVerificationStateChangedCallbacks(){

            override fun onVerificationCompleted(p0: PhoneAuthCredential) {
                TODO("Not yet implemented")
            }

            override fun onVerificationFailed(firebaseException: FirebaseException) {

                Log.d("PhoneAuthError",firebaseException.toString())
                isSMSSent = false

            }

            override fun onCodeSent(codeId: String, p1: PhoneAuthProvider.ForceResendingToken) {
                super.onCodeSent(codeId, p1)

                verificationId = codeId
                isSMSSent = false
                Log.d("PhoneAuthVerificationId",verificationId)

            }


        }

    }

    Scaffold(

        topBar = {
            TopAppBar(
                title = {
                    Text("Login with Phone", color = MaterialTheme.colorScheme.onPrimary)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = "Go Login",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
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
                value = phoneNumber,
                onValueChange = {phoneNumber = it},
                label = {Text("Enter phone number")},
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {

                    isSMSSent = true

                    val options = PhoneAuthOptions.newBuilder(auth)
                        .setPhoneNumber(phoneNumber)
                        .setTimeout(60L, TimeUnit.SECONDS)
                        .setActivity(context)
                        .setCallbacks(mCallbacks)
                        .build()

                    PhoneAuthProvider.verifyPhoneNumber(options)

                },
                enabled = phoneNumber.isNotEmpty() && !isSMSSent
            ) {
                Text("Send SMS Code")
            }

            Spacer(Modifier.height(30.dp))
            OutlinedTextField(
                value = verificationCode,
                onValueChange = {verificationCode = it},
                label = {Text("Enter verification code")},
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {

                    isVerified = true

                    val credential = PhoneAuthProvider.getCredential(verificationId,verificationCode)

                    signInWithPhoneAuthCredential(
                        auth,
                        credential,
                        navController,
                        context,
                        onTaskCompleted = {isVerified = false}
                    )


                },
                enabled = verificationCode.isNotEmpty() && !isVerified
            ) {
                Text("Verify to Login")
            }
        }

    }

}

private fun signInWithPhoneAuthCredential(
    auth: FirebaseAuth,
    credential : PhoneAuthCredential,
    navController: NavController,
    context: Activity,
    onTaskCompleted:()-> Unit
){

    auth.signInWithCredential(credential).addOnCompleteListener { task ->

        onTaskCompleted()

        if (task.isSuccessful){

            navController.navigate(UserEnums.USER_LISTING_PAGE.route){

                popUpTo(route = UserEnums.LOGIN_SCREEN.route) { inclusive = true }

            }

            Toast.makeText(
                context,
                "Login successful",
                Toast.LENGTH_SHORT
            ).show()

        }else{
            Log.d("PhoneAuthError",task.exception.toString())
            Toast.makeText(
                context,
                task.exception?.localizedMessage,
                Toast.LENGTH_SHORT
            ).show()
        }

    }

}


















