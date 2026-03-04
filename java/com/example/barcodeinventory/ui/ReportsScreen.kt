package com.example.barcodeinventory.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.barcodeinventory.data.Product

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: InventoryViewModel,
    onBackClick: () -> Unit
) {
    val products by viewModel.allProducts.collectAsState()
    val primaryColor = Color(0xFF004AAD)

    val totalItems = products.sumOf { it.quantity }
    val totalValue = products.sumOf { it.quantity * it.price }
    val outOfStock = products.count { it.quantity == 0 }
    val lowStockProducts = remember(products) { products.filter { it.quantity in 1..4 } }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("ANALYTICS", fontWeight = FontWeight.Bold, letterSpacing = 1.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = primaryColor,
                    navigationIconContentColor = primaryColor
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(20.dp)
        ) {
            Text(
                text = "Inventory Overview",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Summary Grid
            Row(modifier = Modifier.fillMaxWidth()) {
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Total Value",
                    value = "${String.format("%.0f", totalValue)} Frs",
                    icon = Icons.Default.Payments,
                    color = Color(0xFF2D6A4F)
                )
                Spacer(modifier = Modifier.width(12.dp))
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Stock Count",
                    value = totalItems.toString(),
                    icon = Icons.Default.Inventory,
                    color = primaryColor
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth()) {
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Out of Stock",
                    value = outOfStock.toString(),
                    icon = Icons.Default.Block,
                    color = Color.Red
                )
                Spacer(modifier = Modifier.width(12.dp))
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Low Alerts",
                    value = lowStockProducts.size.toString(),
                    icon = Icons.Default.Warning,
                    color = Color(0xFFFFB703)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Critical Stock Items",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                if (lowStockProducts.isEmpty() && outOfStock == 0) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("All stock levels are healthy", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(products.filter { it.quantity < 5 }) { product ->
                            ListItem(
                                headlineContent = { Text(product.name, fontWeight = FontWeight.Bold) },
                                supportingContent = { Text("Barcode: ${product.barcode}") },
                                trailingContent = { 
                                    Surface(
                                        color = if (product.quantity == 0) Color.Red.copy(alpha = 0.1f) else Color(0xFFFFB703).copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "${product.quantity} left",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            color = if (product.quantity == 0) Color.Red else Color(0xFFCC8E00),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                            )
                            HorizontalDivider(color = Color(0xFFF1F3F5))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryCard(modifier: Modifier, title: String, value: String, icon: ImageVector, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(
                shape = CircleShape,
                color = color.copy(alpha = 0.1f),
                modifier = Modifier.size(36.dp)
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.padding(8.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
            Text(text = title, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        }
    }
}
