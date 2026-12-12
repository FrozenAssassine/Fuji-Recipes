package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.QrDialog
import com.example.ui.components.QrScannerDialog
import com.example.ui.screens.RecipeDetailScreen
import com.example.ui.screens.RecipeEditScreen
import com.example.ui.screens.RecipeListScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.FujiRecipesTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FujiRecipesTheme {
                val navController = rememberNavController()
                val snackbarHostState = remember { SnackbarHostState() }

                val activeQrRecipe by mainViewModel.activeQrRecipe.collectAsState()
                val showQrScanner by mainViewModel.showQrScannerDialog.collectAsState()
                val snackbarMessage by mainViewModel.snackbarMessage.collectAsState()

                LaunchedEffect(snackbarMessage) {
                    snackbarMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        mainViewModel.clearSnackbar()
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = "recipes_list",
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable("recipes_list") {
                            RecipeListScreen(
                                viewModel = mainViewModel,
                                onNavigateToDetail = { id -> navController.navigate("recipe_detail/$id") },
                                onNavigateToCreate = { navController.navigate("recipe_edit/0") },
                                onNavigateToSettings = { navController.navigate("settings") }
                            )
                        }

                        composable(
                            route = "recipe_detail/{recipeId}",
                            arguments = listOf(navArgument("recipeId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getLong("recipeId") ?: 0L
                            RecipeDetailScreen(
                                recipeId = id,
                                viewModel = mainViewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToEdit = { editId -> navController.navigate("recipe_edit/$editId") }
                            )
                        }

                        composable(
                            route = "recipe_edit/{recipeId}",
                            arguments = listOf(navArgument("recipeId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getLong("recipeId") ?: 0L
                            RecipeEditScreen(
                                recipeId = id,
                                viewModel = mainViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable("settings") {
                            SettingsScreen(
                                viewModel = mainViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )

                    // Dialog Host for QR Code Display
                    activeQrRecipe?.let { recipe ->
                        QrDialog(
                            recipe = recipe,
                            onDismiss = { mainViewModel.hideQrCode() }
                        )
                    }

                    // Dialog Host for QR Scanner / Import
                    if (showQrScanner) {
                        QrScannerDialog(
                            onDismiss = { mainViewModel.showQrScannerDialog.value = false },
                            onRecipeImported = { rawInput ->
                                mainViewModel.importFromJsonString(rawInput) {
                                    mainViewModel.showQrScannerDialog.value = false
                                }
                            },
                            onError = { errorMsg ->
                                mainViewModel.showSnackbar(errorMsg)
                            }
                        )
                    }
                }
            }
        }
    }
}
