package com.oakacademy.firebasewithcompose.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.google.firebase.auth.FirebaseAuth
import com.oakacademy.firebasewithcompose.enums.UserEnums
import com.oakacademy.firebasewithcompose.utils.SwipeToDismissContainer
import com.oakacademy.firebasewithcompose.viewmodels.UserViewModel
import kotlin.text.ifEmpty

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserListingScreen(
    navController: NavController,
    userViewModel: UserViewModel,
    context : Context = LocalContext.current
){

    var dialogToDeleteAllUsers by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        userViewModel.retrieveDataFromDatabase()

        //collecting emitted messages
        userViewModel.uiEvent.collect { message ->
            Toast.makeText(
                context,
                message,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Scaffold(

        topBar = {
            TopAppBar(
                title = {
                    Text("Users", color = MaterialTheme.colorScheme.onPrimary)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    IconButton(
                        onClick = {
                            if (userViewModel.userList.isEmpty()){
                                Toast.makeText(
                                    context,
                                    "There is no user",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }else{
                                dialogToDeleteAllUsers = true
                            }
                        }
                    ) {
                        Icon(Icons.Default.Delete, tint = MaterialTheme.colorScheme.onPrimary, contentDescription = "Delete All Users")
                    }

                    IconButton(
                        onClick = {

                            FirebaseAuth.getInstance().signOut()
                            navController.navigate(UserEnums.LOGIN_SCREEN.route){
                                popUpTo(route = UserEnums.USER_LISTING_PAGE.route){inclusive = true}
                            }
                            Toast.makeText(
                                context,
                                "Sign out successful",
                                Toast.LENGTH_SHORT
                            ).show()

                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Default.Logout,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            contentDescription = "Logout")
                    }

                }
            )
        },
        floatingActionButton = {

            FloatingActionButton(
                onClick = {
                    //open add user
                    userViewModel.selectedUser.value = null
                    navController.navigate(route = UserEnums.ADD_USER_PAGE.route)
                },
                containerColor = MaterialTheme.colorScheme.secondary
            ) { Icon(Icons.Default.Add, contentDescription = "Go Add User", tint = MaterialTheme.colorScheme.onSecondary)}

        }

    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when{
                userViewModel.isLoading.value ->{
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                userViewModel.isAllDeleted.value ->{
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                userViewModel.userList.isEmpty() -> {
                    Text("There is no user", modifier = Modifier.align(Alignment.Center))
                }
                else -> {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = userViewModel.userList,
                            key = {it.userId}
                        ){ user ->

                            SwipeToDismissContainer(
                                onDismiss = {
                                    userViewModel.deleteUser(user.userId, user.userPhotoName)
                                }
                            ) {

                                Card(
                                    onClick = {

                                        userViewModel.selectedUser.value = user
                                        navController.navigate(UserEnums.ADD_USER_PAGE.route)

                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {

                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        //Image
                                        SubcomposeAsyncImage(
                                            model = user.userPhotoUrl,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(100.dp)
                                                .padding(8.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                            contentScale = ContentScale.Crop,
                                            loading = {
                                                Box(
                                                    modifier = Modifier.size(100.dp),
                                                    contentAlignment = Alignment.Center
                                                ){
                                                    CircularProgressIndicator(
                                                        color = MaterialTheme.colorScheme.onPrimary,
                                                        strokeWidth = 3.dp
                                                    )
                                                }
                                            },
                                            error = {
                                                Icon(
                                                    imageVector = Icons.Default.AccountBox,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(250.dp)
                                                )
                                            },
                                            success = {
                                                SubcomposeAsyncImageContent()
                                            }
                                        )


                                        Column(
                                            modifier = Modifier.padding(16.dp)
                                        ) {
                                            Text(text = user.userName, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)
                                            Spacer(Modifier.height(3.dp))
                                            Text(text = user.userEmail, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary)
                                            Spacer(Modifier.height(3.dp))
                                            Text(text = user.userAge.toString(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary)
                                        }

                                    }


                                }

                            }

                        }
                    }

                }
            }



        }

    }

    if (dialogToDeleteAllUsers){
        AlertDialog(
            onDismissRequest = {dialogToDeleteAllUsers = false},
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(16.dp))
                    Text("Delete All Users")
                }
            },
            text = {
                Text("If you click 'Delete', all users will be deleted, if you want to delete a specific user, please swipe it to left or right.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        userViewModel.deleteAllUsers()
                        dialogToDeleteAllUsers = false
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        dialogToDeleteAllUsers = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

}












