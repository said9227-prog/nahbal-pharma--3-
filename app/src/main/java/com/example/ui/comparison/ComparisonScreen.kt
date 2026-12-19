package com.example.ui.comparison

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.entity.PriceOfferEntity
import com.example.data.entity.ProductEntity
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparisonScreen(viewModel: MainViewModel) {
    val products by viewModel.products.collectAsState()
    val offers by viewModel.priceOffers.collectAsState()
    val suppliers by viewModel.suppliers.collectAsState()

    var selectedProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var sortBy by remember { mutableStateOf("price") } // price, duration, qty

    val relevantOffers = if (selectedProduct != null) {
        offers.filter { it.productId == selectedProduct!!.id }
    } else {
        offers
    }

    val sortedOffers = when (sortBy) {
        "price" -> relevantOffers.sortedBy { it.price }
        "duration" -> relevantOffers.sortedBy { it.supplyDurationDays }
        "qty" -> relevantOffers.sortedByDescending { it.availableQty }
        else -> relevantOffers
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("مقارنة أسعار الموردين", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Product Selector Dropdown / Bar
            Column(modifier = Modifier.padding(16.dp)) {
                Text("اختر الصنف للمقارنة:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                // Dropdown or Chips for products
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedProduct == null,
                            onClick = { selectedProduct = null },
                            label = { Text("جميع العروض") }
                        )
                    }
                    items(products) { product ->
                        FilterChip(
                            selected = selectedProduct?.id == product.id,
                            onClick = { selectedProduct = product },
                            label = { Text(product.tradeNameAr.ifBlank { product.tradeNameEn }) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("الترتيب حسب:", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = sortBy == "price", onClick = { sortBy = "price" }, label = { Text("أقل سعر") })
                        FilterChip(selected = sortBy == "duration", onClick = { sortBy = "duration" }, label = { Text("أسرع توريد") })
                        FilterChip(selected = sortBy == "qty", onClick = { sortBy = "qty" }, label = { Text("الكمية") })
                    }
                }
            }

            // Comparison List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(sortedOffers) { offer ->
                    val product = products.find { it.id == offer.productId }
                    val supplier = suppliers.find { it.id == offer.supplierId }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = product?.tradeNameAr?.ifBlank { product.tradeNameEn } ?: "صنف غير معروف",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${offer.price} ${offer.currency}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "المورد: ${supplier?.nameAr ?: "مورد غير معروف"} (${supplier?.nameEn ?: ""})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("المنشأ: ${offer.countryOfOrigin}", style = MaterialTheme.typography.bodySmall)
                                Text("المصنع: ${offer.manufacturer}", style = MaterialTheme.typography.bodySmall)
                                Text("مدة التوريد: ${offer.supplyDurationDays} يوم", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("الكمية المتاحة: ${offer.availableQty}", style = MaterialTheme.typography.bodySmall)
                                Text("شروط الدفع: ${offer.paymentTerms}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
