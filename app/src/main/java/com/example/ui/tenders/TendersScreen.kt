package com.example.ui.tenders

import coil.compose.AsyncImage
import com.example.ui.components.FullScreenAlertDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.entity.ProductEntity
import com.example.data.entity.TenderItemEntity
import com.example.data.entity.TenderProjectEntity
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TendersScreen(viewModel: MainViewModel) {
    val tenders by viewModel.tenders.collectAsState()
    var showAddTenderDialog by remember { mutableStateOf(false) }
    var selectedTender by remember { mutableStateOf<TenderProjectEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إدارة المناقصات", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showAddTenderDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "إضافة مناقصة")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddTenderDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "إضافة مناقصة")
            }
        }
    ) { innerPadding ->
        if (tenders.isEmpty()) {
            Box(
                Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Assignment, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(52.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("لا توجد مناقصات حتى الآن", style = MaterialTheme.typography.titleMedium)
                    Text("أنشئ مناقصة ثم أضف إليها الأصناف من قاعدة بياناتك", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { showAddTenderDialog = true }) { Text("إنشاء أول مناقصة") }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding).background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tenders, key = { it.id }) { tender ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selectedTender = tender },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(tender.organizationName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                    Text(tender.tenderNumber, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(tender.notes.ifBlank { "لا يوجد وصف للمناقصة" }, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                LabelValue("شروط التوريد", tender.supplyTerms)
                                LabelValue("العملة", tender.currency)
                                LabelValue("الحالة", tender.status)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddTenderDialog) {
        AddTenderDialog(
            onDismiss = { showAddTenderDialog = false },
            onSave = { viewModel.addTender(it); showAddTenderDialog = false }
        )
    }

    selectedTender?.let { tender ->
        TenderDetailDialog(
            tender = tender,
            viewModel = viewModel,
            onDismiss = { selectedTender = null },
            onDelete = { viewModel.deleteTender(tender); selectedTender = null }
        )
    }
}

@Composable
private fun LabelValue(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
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
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(organizationName, { organizationName = it }, label = { Text("اسم المنظمة / الجهة") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(tenderNumber, { tenderNumber = it }, label = { Text("رقم المناقصة") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(supplyTerms, { supplyTerms = it }, label = { Text("شروط التوريد") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(currency, { currency = it }, label = { Text("العملة") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("ملاحظات / وصف") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            }
        },
        confirmButton = {
            Button(
                enabled = organizationName.isNotBlank() && tenderNumber.isNotBlank(),
                onClick = {
                    onSave(TenderProjectEntity(
                        organizationName = organizationName.trim(),
                        tenderNumber = tenderNumber.trim(),
                        deadlineDate = System.currentTimeMillis() + 30L * 24 * 3600 * 1000L,
                        currency = currency.trim().ifBlank { "USD" },
                        supplyTerms = supplyTerms.trim(),
                        notes = notes.trim()
                    ))
                }
            ) { Text("حفظ المناقصة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
fun TenderDetailDialog(
    tender: TenderProjectEntity,
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val tenderItems by viewModel.getItemsForTender(tender.id).collectAsState(initial = emptyList())
    val products by viewModel.allProducts.collectAsState()
    var showProductPicker by remember { mutableStateOf(false) }
    var showManualItemDialog by remember { mutableStateOf(false) }
    var itemBeingEdited by remember { mutableStateOf<TenderItemEntity?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    FullScreenAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tender.organizationName, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth().fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("رقم المناقصة: ${tender.tenderNumber}", fontWeight = FontWeight.SemiBold)
                Text("شروط التوريد: ${tender.supplyTerms}  •  العملة: ${tender.currency}", style = MaterialTheme.typography.bodySmall)
                Text(tender.notes, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                Divider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("أصناف المناقصة", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("${tenderItems.size} صنف مضاف", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Button(onClick = { showProductPicker = true }) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("اختيار من الأصناف")
                        }
                        TextButton(onClick = { showManualItemDialog = true }) { Text("إضافة بند يدوي") }
                    }
                }
                if (tenderItems.isEmpty()) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Inventory2, null, modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text("لم تتم إضافة أصناف")
                            Text("اختر الأصناف من قاعدة بيانات التطبيق", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tenderItems, key = { it.id }) { item ->
                            val linkedProduct = products.firstOrNull { it.id == item.productId }
                            TenderItemCard(
                                item = item,
                                product = linkedProduct,
                                onEdit = { itemBeingEdited = item },
                                onDelete = { viewModel.deleteTenderItem(item) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } },
        dismissButton = {
            TextButton(onClick = { showDeleteConfirm = true }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                Text("حذف المناقصة")
            }
        }
    )

    if (showProductPicker) {
        TenderProductPickerDialog(
            alreadyAddedIds = tenderItems.mapNotNull { it.productId }.toSet(),
            viewModel = viewModel,
            onDismiss = { showProductPicker = false },
            onAddProducts = { selected ->
                selected.forEach { product ->
                    viewModel.addTenderItem(
                        TenderItemEntity(
                            tenderId = tender.id,
                            productId = product.id,
                            itemNameOrSearch = product.tradeNameEn.ifBlank { product.tradeNameAr },
                            strength = product.strength,
                            dosageForm = product.dosageForm,
                            quantity = 1,
                            unit = product.unit.ifBlank { product.packSize },
                            requiredCountryOfOrigin = product.countryOfOrigin,
                            acceptedManufacturer = product.manufacturer,
                            requiredQualityCerts = product.qualityCertificates,
                            minRemainingShelfLifeMonths = product.minRequiredShelfLifeMonths,
                            packagingTerms = product.packSize
                        )
                    )
                }
                showProductPicker = false
            }
        )
    }

    if (showManualItemDialog) {
        AddTenderItemDialog(tenderId = tender.id, viewModel = viewModel, onDismiss = { showManualItemDialog = false })
    }

    itemBeingEdited?.let { item ->
        EditTenderItemDialog(
            item = item,
            onDismiss = { itemBeingEdited = null },
            onSave = { viewModel.updateTenderItem(it); itemBeingEdited = null }
        )
    }

    if (showDeleteConfirm) {
        FullScreenAlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("تأكيد حذف المناقصة") },
            text = { Text("هل تريد حذف هذه المناقصة؟") },
            confirmButton = { TextButton(onClick = { showDeleteConfirm = false; onDelete() }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("نعم، احذف") } },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun TenderItemCard(
    item: TenderItemEntity,
    product: ProductEntity?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(product?.tradeNameAr?.takeIf { it.isNotBlank() } ?: item.itemNameOrSearch, fontWeight = FontWeight.Bold)
                    Text(product?.tradeNameEn?.takeIf { it.isNotBlank() } ?: item.itemNameOrSearch, style = MaterialTheme.typography.bodySmall)
                }
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                    Text("الكمية: ${item.quantity} ${item.unit}", Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelMedium)
                }
            }
            Spacer(Modifier.height(5.dp))
            Text(
                "التركيز: ${product?.strength ?: item.strength}  •  الشكل: ${product?.dosageForm ?: item.dosageForm}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                "الشركة: ${product?.manufacturer ?: item.acceptedManufacturer.orEmpty()}  •  المنشأ: ${product?.countryOfOrigin ?: item.requiredCountryOfOrigin.orEmpty()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEdit) { Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("الكمية والمواصفات") }
                TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("حذف") }
            }
        }
    }
}

@Composable
private fun TenderProductPickerDialog(
    alreadyAddedIds: Set<Long>,
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onAddProducts: (List<ProductEntity>) -> Unit
) {
    val products by viewModel.allProducts.collectAsState()
    var query by remember { mutableStateOf("") }
    var manufacturerQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf("") }
    var categoryMenu by remember { mutableStateOf(false) }
    var countryMenu by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }

    val categories = remember(products) { products.map { it.category.trim() }.filter { it.isNotBlank() }.distinct().sorted() }
    val countries = remember(products) { products.map { it.countryOfOrigin.trim() }.filter { it.isNotBlank() }.distinct().sorted() }
    val filtered = remember(products, query, manufacturerQuery, selectedCategory, selectedCountry) {
        products.filter { product ->
            val textMatch = query.isBlank() ||
                product.tradeNameAr.contains(query, true) ||
                product.tradeNameEn.contains(query, true) ||
                product.scientificNameAr.contains(query, true) ||
                product.scientificNameEn.contains(query, true) ||
                product.strength.contains(query, true)
            val manufacturerMatch = manufacturerQuery.isBlank() || product.manufacturer.contains(manufacturerQuery, true)
            val categoryMatch = selectedCategory.isBlank() || product.category == selectedCategory
            val countryMatch = selectedCountry.isBlank() || product.countryOfOrigin == selectedCountry
            textMatch && manufacturerMatch && categoryMatch && countryMatch
        }
    }

    FullScreenAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اختيار أصناف المناقصة", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth().fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    placeholder = { Text("بحث عن صنف أو اسم علمي أو تركيز") }
                )
                OutlinedTextField(
                    value = manufacturerQuery, onValueChange = { manufacturerQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Factory, null) },
                    placeholder = { Text("بحث عن الشركة المصنعة") }
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) {
                        FilterChip(selectedCategory.isNotBlank(), onClick = { categoryMenu = true }, label = { Text(selectedCategory.ifBlank { "التصنيفات" }, maxLines = 1) }, modifier = Modifier.fillMaxWidth())
                        DropdownMenu(expanded = categoryMenu, onDismissRequest = { categoryMenu = false }) {
                            DropdownMenuItem(text = { Text("كل التصنيفات") }, onClick = { selectedCategory = ""; categoryMenu = false })
                            categories.forEach { value -> DropdownMenuItem(text = { Text(value) }, onClick = { selectedCategory = value; categoryMenu = false }) }
                        }
                    }
                    Box(Modifier.weight(1f)) {
                        FilterChip(selectedCountry.isNotBlank(), onClick = { countryMenu = true }, label = { Text(selectedCountry.ifBlank { "بلد المنشأ" }, maxLines = 1) }, modifier = Modifier.fillMaxWidth())
                        DropdownMenu(expanded = countryMenu, onDismissRequest = { countryMenu = false }) {
                            DropdownMenuItem(text = { Text("كل البلدان") }, onClick = { selectedCountry = ""; countryMenu = false })
                            countries.forEach { value -> DropdownMenuItem(text = { Text(value) }, onClick = { selectedCountry = value; countryMenu = false }) }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("نتائج البحث: ${filtered.size}", style = MaterialTheme.typography.labelMedium)
                    Text("المحدد: ${selectedIds.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { Text("لا توجد أصناف مطابقة") }
                } else {
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filtered, key = { it.id }) { product ->
                            val alreadyAdded = product.id in alreadyAddedIds
                            val checked = product.id in selectedIds
                            Card(
                                Modifier.fillMaxWidth().clickable(enabled = !alreadyAdded) {
                                    selectedIds = if (checked) selectedIds - product.id else selectedIds + product.id
                                },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (alreadyAdded) MaterialTheme.colorScheme.surfaceVariant else if (checked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (!product.imageUri.isNullOrBlank()) {
                                        AsyncImage(model = product.imageUri, contentDescription = product.tradeNameEn, modifier = Modifier.size(62.dp), contentScale = ContentScale.Crop)
                                    } else {
                                        Surface(Modifier.size(62.dp), color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
                                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Medication, null, tint = MaterialTheme.colorScheme.primary) }
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(product.tradeNameAr.ifBlank { product.tradeNameEn }, fontWeight = FontWeight.Bold, maxLines = 1)
                                        Text(product.tradeNameEn, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                                        Text("${product.strength} • ${product.dosageForm}", style = MaterialTheme.typography.labelSmall)
                                        Text("${product.manufacturer} • ${product.countryOfOrigin}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    }
                                    if (alreadyAdded) {
                                        Text("مضاف", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                                    } else {
                                        Checkbox(checked = checked, onCheckedChange = { isChecked ->
                                            selectedIds = if (isChecked) selectedIds + product.id else selectedIds - product.id
                                        })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(enabled = selectedIds.isNotEmpty(), onClick = { onAddProducts(products.filter { it.id in selectedIds }) }) {
                Text("إضافة المحدد (${selectedIds.size})")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
fun AddTenderItemDialog(tenderId: Long, viewModel: MainViewModel, onDismiss: () -> Unit) {
    var itemName by remember { mutableStateOf("") }
    var strength by remember { mutableStateOf("") }
    var dosageForm by remember { mutableStateOf("Vial") }
    var quantity by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("Box") }
    var country by remember { mutableStateOf("") }

    FullScreenAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة بند يدوي", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(itemName, { itemName = it }, label = { Text("اسم الصنف") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(strength, { strength = it }, label = { Text("التركيز") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(dosageForm, { dosageForm = it }, label = { Text("الشكل الصيدلاني") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit) }, label = { Text("الكمية المطلوبة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(unit, { unit = it }, label = { Text("وحدة القياس") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(country, { country = it }, label = { Text("بلد المنشأ المطلوب") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(enabled = itemName.isNotBlank() && (quantity.toIntOrNull() ?: 0) > 0, onClick = {
                viewModel.addTenderItem(TenderItemEntity(
                    tenderId = tenderId,
                    itemNameOrSearch = itemName.trim(),
                    strength = strength.trim(),
                    dosageForm = dosageForm.trim(),
                    quantity = quantity.toIntOrNull() ?: 1,
                    unit = unit.trim(),
                    requiredCountryOfOrigin = country.trim().ifBlank { null }
                ))
                onDismiss()
            }) { Text("إضافة البند") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun EditTenderItemDialog(
    item: TenderItemEntity,
    onDismiss: () -> Unit,
    onSave: (TenderItemEntity) -> Unit
) {
    var quantity by remember(item.id) { mutableStateOf(item.quantity.toString()) }
    var unit by remember(item.id) { mutableStateOf(item.unit) }
    var country by remember(item.id) { mutableStateOf(item.requiredCountryOfOrigin.orEmpty()) }
    var manufacturer by remember(item.id) { mutableStateOf(item.acceptedManufacturer.orEmpty()) }
    var certificates by remember(item.id) { mutableStateOf(item.requiredQualityCerts.orEmpty()) }
    var packaging by remember(item.id) { mutableStateOf(item.packagingTerms.orEmpty()) }
    var shelfLife by remember(item.id) { mutableStateOf(item.minRemainingShelfLifeMonths.toString()) }

    FullScreenAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعديل بيانات الصنف في المناقصة") },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit) }, label = { Text("الكمية المطلوبة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(unit, { unit = it }, label = { Text("وحدة القياس") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(country, { country = it }, label = { Text("بلد المنشأ المقبول") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(manufacturer, { manufacturer = it }, label = { Text("الشركة المصنعة المقبولة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(certificates, { certificates = it }, label = { Text("شهادات الجودة المطلوبة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(shelfLife, { shelfLife = it.filter(Char::isDigit) }, label = { Text("الحد الأدنى للصلاحية المتبقية بالأشهر") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(packaging, { packaging = it }, label = { Text("شروط التعبئة والتغليف") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(enabled = (quantity.toIntOrNull() ?: 0) > 0, onClick = {
                onSave(item.copy(
                    quantity = quantity.toIntOrNull() ?: item.quantity,
                    unit = unit.trim(),
                    requiredCountryOfOrigin = country.trim().ifBlank { null },
                    acceptedManufacturer = manufacturer.trim().ifBlank { null },
                    requiredQualityCerts = certificates.trim().ifBlank { null },
                    minRemainingShelfLifeMonths = shelfLife.toIntOrNull() ?: item.minRemainingShelfLifeMonths,
                    packagingTerms = packaging.trim().ifBlank { null }
                ))
            }) { Text("حفظ التعديلات") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
