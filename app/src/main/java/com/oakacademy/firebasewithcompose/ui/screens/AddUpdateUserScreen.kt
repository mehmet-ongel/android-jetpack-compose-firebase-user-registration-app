package com.oakacademy.firebasewithcompose.ui.screens


import android.Manifest
import android.app.Activity
import android.app.Activity.RESULT_OK
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.oakacademy.firebasewithcompose.models.User
import com.oakacademy.firebasewithcompose.viewmodels.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUpdateUserScreen(
    navController: NavController,
    userViewModel: UserViewModel,
    context: Activity
){

    val user = userViewModel.selectedUser.value

    var userName by remember(user) { mutableStateOf(user?.userName ?: "") }
    var userEmail by remember(user) { mutableStateOf(user?.userEmail ?: "") }
    var userAge by remember(user) { mutableStateOf(user?.userAge?.toString() ?: "") }
    var userPhotoUrl by remember(user) { mutableStateOf(user?.userPhotoUrl ?: "") }

    Log.d("UserPhotoUrl:",userPhotoUrl)

    LaunchedEffect(Unit) {

        //collecting emitted messages
        userViewModel.uiEvent.collect { message ->
            Toast.makeText(
                context,
                message,
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->

        val resultCode = result.resultCode
        val intent = result.data

        if (resultCode == RESULT_OK){

            intent?.let { imageData ->

                userPhotoUrl = imageData.data.toString()

            }

        }

    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->

        if (isGranted){
            //open photo picker
            openPhotoPicker(photoPickerLauncher)
        }

    }

    Scaffold(

        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = "Go Main Screen",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                title = {
                    Text(
                        text = if (user == null) "Add User" else "Update User",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            //Image
            SubcomposeAsyncImage(
                model = userPhotoUrl.ifEmpty { null },
                contentDescription = null,
                modifier = Modifier
                    .size(250.dp)
                    .clickable(onClick = {
                       //request permission
                        hasPermission(
                            context = context,
                            permissionLauncher = permissionLauncher,
                            photoPickerLauncher = photoPickerLauncher
                        )
                    }
                ),
                loading = {
                    Box(
                        modifier = Modifier.size(100.dp),
                        contentAlignment = Alignment.Center
                    ){
                        CircularProgressIndicator(
                            strokeWidth = 3.dp
                        )
                    }
                },
                error = {
                    Icon(
                        imageVector = Icons.Default.AccountBox,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(250.dp)
                    )
                },
                success = {
                    SubcomposeAsyncImageContent()
                }
            )

            Text("Tap on the image to choose a profile photo", fontSize = 12.sp)

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = userName,
                onValueChange = {userName = it},
                label = {Text("Name")}
            )

            Spacer(Modifier.height(1.dp))

            OutlinedTextField(
                value = userEmail,
                onValueChange = {userEmail = it},
                label = {Text("Email")},
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(Modifier.height(1.dp))

            OutlinedTextField(
                value = userAge,
                onValueChange = {userAge = it},
                label = {Text("Age")},
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {

                    val newUser = User(
                        userId = user?.userId ?: "",
                        userName = userName,
                        userEmail = userEmail,
                        userAge = userAge.toInt(),
                        userPhotoUrl = userPhotoUrl,
                        userPhotoName = user?.userPhotoName ?: ""
                    )

                    if (newUser.userId.isEmpty()){
                        //add user to database
                        userViewModel.uploadPhoto(newUser){navController.popBackStack()}
                    }else{
                        //update user
                        userViewModel.updateUploadedPhoto(newUser){navController.popBackStack()}
                    }



                },
                enabled = userName.isNotEmpty() && userEmail.isNotEmpty() && userAge.isNotEmpty() && !userViewModel.isLoading.value

            ) {

                Text(
                    text = if (user == null) "Add User" else "Update User",
                    color = MaterialTheme.colorScheme.onPrimary
                )

            }

            Spacer(Modifier.height(3.dp))

            if (userViewModel.isLoading.value){
                CircularProgressIndicator()
            }

        }

    }

}


private fun hasPermission(
    context: Activity,
    permissionLauncher : ActivityResultLauncher<String>,
    photoPickerLauncher : ActivityResultLauncher<Intent>,
){

    val permission = if (Build.VERSION.SDK_INT >= 33){
        Manifest.permission.READ_MEDIA_IMAGES
    }else{
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    if (ContextCompat.checkSelfPermission(context,permission) == PackageManager.PERMISSION_GRANTED){
        //open photo picker
        openPhotoPicker(photoPickerLauncher)
    }else{
        permissionLauncher.launch(permission)
    }

}

private fun openPhotoPicker(
    photoPickerLauncher : ActivityResultLauncher<Intent>
){

    val intent = Intent().apply {
        action = Intent.ACTION_GET_CONTENT
        type = "image/*"
    }

    photoPickerLauncher.launch(intent)

}


















