package com.example.barcodeinventory.data

import kotlinx.coroutines.flow.Flow

class ProductRepository(private val productDao: ProductDao) {
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()

    fun getProductByBarcode(barcode: String): Flow<Product?> {
        return productDao.getProductByBarcode(barcode)
    }

    suspend fun insertProduct(product: Product) {
        productDao.insertProduct(product)
    }

    suspend fun updateProduct(product: Product) {
        productDao.updateProduct(product)
    }

    suspend fun deleteProduct(barcode: String) {
        productDao.deleteProduct(barcode)
    }
}
