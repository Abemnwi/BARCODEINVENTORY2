package com.example.barcodeinventory.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.barcodeinventory.data.Product

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockUpdateScreen(
    barcode: String,
    viewModel: InventoryViewModel,
    onBackClick: () -> Unit
) {
    val existingProduct by viewModel.getProductByBarcode(barcode).observeAsState()
    val primaryColor = Color(0xFF004AAD)
    
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }

    LaunchedEffect(existingProduct) {
        existingProduct?.let {
            name = it.name
            description = it.description
            category = it.category
            price = it.price.toString()
            quantity = it.quantity.toString()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        if (existingProduct != null) "EDIT PRODUCT" else "NEW PRODUCT", 
                        fontWeight = FontWeight.Bold, 
                        letterSpacing = 1.sp
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Cancel")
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Barcode Info Header
            Surface(
                color = primaryColor.copy(alpha = 0.05f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.QrCode, contentDescription = null, tint = primaryColor)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Active Barcode", fontSize = 12.sp, color = Color.Gray)
                        Text(barcode, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = primaryColor)
                    }
                }
            }

            Text("Product Details", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

            // Form Fields
            ModernTextField(value = name, onValueChange = { name = it }, label = "Product Name", icon = Icons.Default.Inventory2)
            ModernTextField(value = category, onValueChange = { category = it }, label = "Category", icon = Icons.Default.Category)
            ModernTextField(value = description, onValueChange = { description = it }, label = "Description", icon = Icons.Default.Notes, singleLine = false)
            
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.weight(1f)) {
                    ModernTextField(
                        value = price, 
                        onValueChange = { price = it }, 
                        label = "Price (Frs)",
                        icon = Icons.Default.AttachMoney,
                        keyboardType = KeyboardType.Decimal
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(modifier = Modifier.weight(1f)) {
                    ModernTextField(
                        value = quantity, 
                        onValueChange = { quantity = it }, 
                        label = "Stock Qty", 
                        icon = Icons.Default.AddShoppingCart,
                        keyboardType = KeyboardType.Number
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    val product = Product(
                        barcode = barcode,
                        name = name,
                        description = description,
                        category = category,
                        price = price.toDoubleOrNull() ?: 0.0,
                        quantity = quantity.toIntOrNull() ?: 0
                    )
                    if (existingProduct != null) {
                        viewModel.updateProduct(product)
                    } else {
                        viewModel.insertProduct(product)
                    }
                    onBackClick()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("SAVE PRODUCT TO INVENTORY", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ModernTextField(
    value: String, 
    onValueChange: (String) -> Unit, 
    label: String, 
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true
) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = { Icon(icon, contentDescription = null, size = 20.dp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF004AAD),
                unfocusedBorderColor = Color.LightGray,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 3
        )
    }
}

@Composable
private fun Icon(icon: ImageVector, contentDescription: String?, size: androidx.compose.ui.unit.Dp) {
    androidx.compose.material3.Icon(imageVector = icon, contentDescription = contentDescription, modifier = Modifier.size(size))
}
