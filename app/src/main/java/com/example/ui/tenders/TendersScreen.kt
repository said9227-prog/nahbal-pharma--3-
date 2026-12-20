package com.example.ui.tenders

import com.example.ui.components.FullScreenAlertDialog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.data.entity.TenderItemEntity
import com.example.data.entity.TenderProjectEntity
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.MatchStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TendersScreen(viewModel: MainViewModel) {
    val tenders by viewModel.tenders.collectAsState()
    val products by viewModel.products.collectAsState()
    val offers by viewModel.priceOffers.collectAsState()

    var showAddTenderDialog by remember { mutableStateOf(false) }
    var selectedTender by remember { mutableStateOf<TenderProjectEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إدارة المناقصات الدولية", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showAddTenderDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Tender")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddTenderDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Tender")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tenders) { tender ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedTender = tender },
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
                                text = tender.organizationName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = tender.tenderNumber,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tender.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("شروط التوريد: ${tender.supplyTerms}", style = MaterialTheme.typography.bodySmall)
                            Text("العملية: ${tender.currency}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showAddTenderDialog) {
        AddTenderDialog(
            onDismiss = { showAddTenderDialog = false },
            onSave = { tender ->
                viewModel.addTender(tender)
                showAddTenderDialog = false
            }
        )
    }

    selectedTender?.let { tender ->
        TenderDetailDialog(
            tender = tender,
            viewModel = viewModel,
            onDismiss = { selectedTender = null },
            onDelete = {
                viewModel.deleteTender(tender)
                selectedTender = null
            }
        )
    }
}

@Composable
fun AddTenderDialog(onDismiss: () -> Unit, onSave: (TenderProjectEntity) -> Unit) {
    var organizationName by remember { mutableStateOf("") }
    var tenderNumber by remember { mutableStateOf("") }
    var supplyTerms by remember { mutableStateOf("CIF") }
    var currency by remember { mutableStateOf("USD") }
    var notes by remember { mutableStateOf("") }

    FullScreenAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إنشاء مناقصة جديدة", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = organizationName, onValueChange = { organizationName = it }, label = { Text("اسم المنظمة / الجهة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = tenderNumber, onValueChange = { tenderNumber = it }, label = { Text("رقم المناقصة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = supplyTerms, onValueChange = { supplyTerms = it }, label = { Text("شروط التوريد") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = currency, onValueChange = { currency = it }, label = { Text("العملة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("ملاحظات / وصف") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                if (organizationName.isNotBlank() && tenderNumber.isNotBlank()) {
                    onSave(
                        TenderProjectEntity(
                            organizationName = organizationName,
                            tenderNumber = tenderNumber,
                            deadlineDate = System.currentTimeMillis() + 30L * 24 * 3600 * 1000L,
                            currency = currency,
                            supplyTerms = supplyTerms,
                            notes = notes
                        )
                    )
                }
            }) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun TenderDetailDialog(tender: TenderProjectEntity, viewModel: MainViewModel, onDismiss: () -> Unit, onDelete: () -> Unit) {
    val items by viewModel.getItemsForTender(tender.id).collectAsState(initial = emptyList())
    val products by viewModel.products.collectAsState()

    var showAddItemDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    FullScreenAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tender.organizationName, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("رقم المناقصة: ${tender.tenderNumber}")
                Text("شروط التوريد: ${tender.supplyTerms}")
                Divider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("بنود المناقصة (${items.size}):", fontWeight = FontWeight.Bold)
                    TextButton(onClick = { showAddItemDialog = true }) {
                        Text("إضافة بند")
                    }
                }
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items) { item ->
                        // AI Matching evaluation simulation
                        val matchedProduct = products.find {
                            it.tradeNameEn.contains(item.itemNameOrSearch, ignoreCase = true) ||
                            it.scientificNameEn.contains(item.itemNameOrSearch, ignoreCase = true)
                        }

                        val status = if (matchedProduct != null) MatchStatus.GREEN else MatchStatus.RED
                        val statusColor = if (status == MatchStatus.GREEN) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(item.itemNameOrSearch, fontWeight = FontWeight.Bold)
                                    Text("الكمية: ${item.quantity} ${item.unit}", fontWeight = FontWeight.Bold)
                                }
                                Text("التركيز: ${item.strength} | الشكل: ${item.dosageForm}", style = MaterialTheme.typography.bodySmall)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (matchedProduct != null) "مطابق: ${matchedProduct.tradeNameEn} (${matchedProduct.countryOfOrigin})" else "غير مطابق أو غير متوفر في النظام",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        },
        dismissButton = {
            TextButton(onClick = { showDeleteConfirm = true }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                Text("حذف المناقصة")
            }
        }
    )

    if (showDeleteConfirm) {
        FullScreenAlertDialog(onDismissRequest = { showDeleteConfirm = false }, title = { Text("تأكيد حذف المناقصة") },
            text = { Text("هل تريد حذف هذه المناقصة؟ لا يمكن التراجع عن العملية.") },
            confirmButton = { TextButton(onClick = { showDeleteConfirm = false; onDelete() }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("نعم، احذف") } },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("إلغاء") } })
    }

    if (showAddItemDialog) {
        AddTenderItemDialog(
            tenderId = tender.id,
            viewModel = viewModel,
            onDismiss = { showAddItemDialog = false }
        )
    }
}

@Composable
fun AddTenderItemDialog(tenderId: Long, viewModel: MainViewModel, onDismiss: () -> Unit) {
    var itemName by remember { mutableStateOf("") }
    var strength by remember { mutableStateOf("") }
    var dosageForm by remember { mutableStateOf("Vial") }
    var quantity by remember { mutableStateOf("1000") }
    var unit by remember { mutableStateOf("Box") }
    var country by remember { mutableStateOf("India") }

    FullScreenAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة بند للمناقصة", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = itemName, onValueChange = { itemName = it }, label = { Text("اسم الصنف / البحث") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = strength, onValueChange = { strength = it }, label = { Text("التركيز") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dosageForm, onValueChange = { dosageForm = it }, label = { Text("الشكل الصيدلاني") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text("الكمية المطلوبة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("وحدة القياس") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("بلد المنشأ المطلوب") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                if (itemName.isNotBlank()) {
                    viewModel.addTenderItem(
                        TenderItemEntity(
                            tenderId = tenderId,
                            itemNameOrSearch = itemName,
                            strength = strength,
                            dosageForm = dosageForm,
                            quantity = quantity.toIntOrNull() ?: 1000,
                            unit = unit,
                            requiredCountryOfOrigin = country
                        )
                    )
                    onDismiss()
                }
            }) {
                Text("إضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
