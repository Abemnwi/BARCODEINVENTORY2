package com.example.barcodeinventory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.barcodeinventory.data.AppDatabase
import com.example.barcodeinventory.data.ProductRepository
import com.example.barcodeinventory.ui.*
import com.example.barcodeinventory.ui.theme.BARCODEINVENTORYTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = AppDatabase.getDatabase(this)
        val repository = ProductRepository(database.productDao())
        val factory = InventoryViewModelFactory(repository)

        enableEdgeToEdge()
        setContent {
            BARCODEINVENTORYTheme {
                val navController = rememberNavController()
                val viewModel: InventoryViewModel = viewModel(factory = factory)

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            LoginScreen(onLoginSuccess = {
                                navController.navigate("product_list") {
                                    popUpTo("login") { inclusive = true }
                                }
                            })
                        }
                        composable("product_list") {
                            ProductListScreen(
                                viewModel = viewModel,
                                onProductClick = { barcode ->
                                    navController.navigate("product_details/$barcode")
                                },
                                onAddProductClick = {
                                    navController.navigate("scanner")
                                },
                                onReportsClick = {
                                    navController.navigate("reports")
                                }
                            )
                        }
                        composable("scanner") {
                            ScannerScreen(onBarcodeScanned = { barcode ->
                                navController.navigate("stock_update/$barcode") {
                                    popUpTo("scanner") { inclusive = true }
                                }
                            })
                        }
                        composable("product_details/{barcode}") { backStackEntry ->
                            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
                            ProductDetailsScreen(
                                barcode = barcode,
                                viewModel = viewModel,
                                onEditClick = { b -> navController.navigate("stock_update/$b") },
                                onBackClick = { navController.popBackStack() }
                            )
                        }
                        composable("stock_update/{barcode}") { backStackEntry ->
                            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
                            StockUpdateScreen(
                                barcode = barcode,
                                viewModel = viewModel,
                                onBackClick = { navController.popBackStack() }
                            )
                        }
                        composable("reports") {
                            ReportsScreen(
                                viewModel = viewModel,
                                onBackClick = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
