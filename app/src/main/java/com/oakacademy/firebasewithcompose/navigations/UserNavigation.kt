package com.oakacademy.firebasewithcompose.navigations

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.oakacademy.firebasewithcompose.enums.UserEnums
import com.oakacademy.firebasewithcompose.ui.screens.AddUpdateUserScreen
import com.oakacademy.firebasewithcompose.ui.screens.LoginScreen
import com.oakacademy.firebasewithcompose.ui.screens.LoginWithPhoneScreen
import com.oakacademy.firebasewithcompose.ui.screens.ResetPasswordScreen
import com.oakacademy.firebasewithcompose.ui.screens.SignupScreen
import com.oakacademy.firebasewithcompose.ui.screens.UserListingScreen
import com.oakacademy.firebasewithcompose.viewmodels.UserViewModel

@Composable
fun UserNavigation(
    userViewModel: UserViewModel = viewModel(),
    context : Activity
){

    val navHostController = rememberNavController()

    NavHost(
        navController = navHostController,
        startDestination = UserEnums.LOGIN_SCREEN.route
    ) {

        composable(
            route = UserEnums.LOGIN_SCREEN.route
        ){
            LoginScreen(
                navController = navHostController
            )
        }

        composable(
            route = UserEnums.SIGNUP_SCREEN.route
        ){
            SignupScreen(
                navController = navHostController
            )
        }

        composable(
            route = UserEnums.RESET_PASSWORD_SCREEN.route
        ){
            ResetPasswordScreen(
                navController = navHostController
            )
        }

        composable(
            route = UserEnums.LOGIN_WITH_PHONE_SCREEN.route
        ){
            LoginWithPhoneScreen(
                navController = navHostController,
                context = context
            )
        }

        composable(
            route = UserEnums.USER_LISTING_PAGE.route
        ){
            UserListingScreen(
                navController = navHostController,
                userViewModel = userViewModel
            )
        }

        composable(
            route = UserEnums.ADD_USER_PAGE.route
        ){
            AddUpdateUserScreen(
                navController = navHostController,
                userViewModel = userViewModel,
                context = context
            )
        }

        /*
        composable(
            route = UserEnums.UPDATE_USER_PAGE.route
        ){
            AddUpdateUserScreen(
                id = null,
                navController = navHostController,
                userViewModel = userViewModel
            )
        }*/

    }

}