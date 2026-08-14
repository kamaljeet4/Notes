package com.example.alphanotes.navigation

sealed class NavScreensRoute(val route: String) {
    object SplashScreen : NavScreensRoute("splash")
    object LoginScreen : NavScreensRoute("login")
    object NoteScreen : NavScreensRoute("home")
    object InsertData : NavScreensRoute("createAlphaNote")
}