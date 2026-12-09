package com.example.duochat.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.duochat.model.navigation.Destination
import com.example.duochat.model.navigation.getBottomMenuItemList
import com.example.duochat.screen.AddUserScreen
import com.example.duochat.screen.AuthScreen
import com.example.duochat.screen.ChatListScreen
import com.example.duochat.screen.ChatScreen
import com.example.duochat.screen.CheckOtherProfile
import com.example.duochat.screen.EditProfileScreen
import com.example.duochat.screen.ProfileScreen
import com.example.duochat.screen.RegisterScreen
import com.example.duochat.template.UnifiedBottomMenu

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DuoChatNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomMenuItems = getBottomMenuItemList()
    val showBottomMenu = currentRoute in bottomMenuItems.map {
        it.route
    }

    Scaffold(
        bottomBar = {
            if (showBottomMenu) {
                val selectedRoute = when (currentRoute) {
                    Destination.AddNewUser.route -> Destination.AddNewUser.route
                    Destination.Profile.route -> Destination.Profile.route
                    else -> Destination.ChatList.route
                }

                UnifiedBottomMenu(
                    bottomMenuItems = bottomMenuItems,
                    selectedRoute = selectedRoute,
                    onItemSelected = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Auth.route,
            modifier = Modifier
                .padding(paddingValues = innerPadding)
        ) {
            composable(Destination.Auth.route) {
                AuthScreen(
                    onLogin = {
                        navController.navigate(Destination.ChatList.route) {
                            popUpTo(Destination.Auth.route) { inclusive = true }
                        }
                    },
                    onRegister = {
                        navController.navigate(Destination.Register.route)
                    }
                )
            }

            composable(Destination.Register.route) {
                RegisterScreen(
                    onLogin = {
                        navController.popBackStack()
                    },
                    onRegister = {
                        navController.navigate(Destination.ChatList.route) {
                            popUpTo(Destination.Auth.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(Destination.ChatList.route) {
                ChatListScreen(
                    onSearch = {
                        navController.navigate(Destination.AddNewUser.route)
                    },
                    onOpenChat = { chatId ->
                        navController.navigate(Destination.Chat.createRoute(chatId))
                    }
                )
            }

            composable(Destination.AddNewUser.route) {
                AddUserScreen(
                    onBack = {
                        navController.popBackStack()
                    },
                    onOpenChat = { chatId ->
                        navController.navigate(Destination.Chat.createRoute(chatId)) {
                            popUpTo(Destination.ChatList.route)
                        }
                    }
                )
            }

            composable(
                route = Destination.Chat.route,
                arguments = listOf(
                    navArgument("chatId") {
                        type = NavType.LongType
                    }
                )
            ) {
                ChatScreen(
                    onBack = {
                        navController.popBackStack()
                    },
                    onOpenProfile = { userId: Long ->
                        navController.navigate(
                            Destination.CheckOtherProfile.createRoute(userId)
                        )
                    }
                )
            }

            composable(
                route = Destination.CheckOtherProfile.route,
                arguments = listOf(
                    navArgument("userId") {
                        type = NavType.LongType
                    }
                )
            ) {
                CheckOtherProfile(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Destination.Profile.route) {
                ProfileScreen(
                    onEdit = {
                        navController.navigate(Destination.EditProfile.route)
                    },
                    onExit = {
                        navController.navigate(Destination.Auth.route) {
                            popUpTo(0) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(Destination.EditProfile.route) {
                EditProfileScreen(
                    onBack = {
                        navController.popBackStack()
                    },
                    onSaved = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}