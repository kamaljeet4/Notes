package com.example.alphanotes.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.alphanotes.screens.InsertData
import com.example.alphanotes.screens.LoginScreen
import com.example.alphanotes.screens.NoteScreen
import com.example.alphanotes.screens.SplashScreen

@Composable
fun NoteNavigation(navHostController: NavHostController) {
    NavHost(navController = navHostController, startDestination = "splash"){
        composable(NavScreensRoute.SplashScreen.route){
            SplashScreen(navHostController)
        }

        composable(NavScreensRoute.LoginScreen.route) {
            LoginScreen(navHostController)
        }

        composable(NavScreensRoute.NoteScreen.route){
            NoteScreen(navHostController)
        }

        composable(NavScreensRoute.InsertData.route+"/{id}"){
            val id = it.arguments?.getString("id")
            InsertData(navHostController, id)
        }
        }
    }