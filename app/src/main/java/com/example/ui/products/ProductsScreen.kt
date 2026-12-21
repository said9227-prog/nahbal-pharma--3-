package com.example.ui.products

import com.example.ui.components.FullScreenAlertDialog

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.entity.ProductEntity
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.MatchStatus
import com.example.ui.security.EditAccess
import com.example.ui.security.EditPasswordDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(viewModel: MainViewModel) {
    val products by viewModel.products.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val countryFilter by viewModel.countryFilter.collectAsState()

    var selectedCategory by remember { mutableStateOf("الكل") }
    var countrySearch by remember { mutableStateOf("") }
    var manufacturerSearch by remember { mutableStateOf("") }
    var selectedManufacturer by remember { mutableStateOf("الكل") }
    var categorySearch by remember { mutableStateOf("") }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showCountryPicker by remember { mutableStateOf(false) }
    var showManufacturerPicker by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    var showBulkExport by remember { mutableStateOf(false) }
    val categories = remember(allProducts) { listOf("الكل") + allProducts.map { it.category.trim() }.filter { it.isNotBlank() }.distinct().sorted() }
    val countries = remember(allProducts) { listOf("الكل") + allProducts.map { it.countryOfOrigin.trim() }.filter { it.isNotBlank() }.distinct().sorted() }
    val manufacturers = remember(allProducts) { listOf("الكل") + allProducts.map { it.manufacturer.trim() }.filter { it.isNotBlank() }.distinct().sorted() }

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedProductForDetail by remember { mutableStateOf<ProductEntity?>(null) }
    var productToEdit by remember { mutableStateOf<ProductEntity?>(null) }
    var showEditPassword by remember { mutableStateOf(false) }
    var editUnlocked by remember { mutableStateOf(false) }
    val settings by viewModel.settings.collectAsState()

    val filteredProducts = products.filter {
        (selectedCategory == "الكل" || it.category.contains(selectedCategory, ignoreCase = true)) &&
        (selectedManufacturer == "الكل" || it.manufacturer.equals(selectedManufacturer, ignoreCase = true)) &&
        (manufacturerSearch.isBlank() || it.manufacturer.contains(manufacturerSearch, ignoreCase = true))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إدارة الأصناف الطبية", fontWeight = FontWeight.Bold) },
                actions = {
                    if (selectedIds.isNotEmpty()) {
                        IconButton(onClick = { showBulkExport = true }) { Icon(Icons.Default.Share, contentDescription = "مشاركة المحدد") }
                        IconButton(onClick = { selectedIds = emptySet() }) { Icon(Icons.Default.Close, contentDescription = "إلغاء التحديد") }
                    }
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Product")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Product")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("بحث عن صنف، اسم علمي، تركيز، شركة...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = manufacturerSearch,
                onValueChange = { manufacturerSearch = it; selectedManufacturer = "الكل" },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp),
                singleLine = true,
                placeholder = { Text("عدسة البحث عن الشركة المصنّعة") },
                leadingIcon = { Icon(Icons.Default.Factory, null) },
                trailingIcon = { IconButton(onClick = { showManufacturerPicker = true }) { Icon(Icons.Default.ArrowDropDown, "قائمة الشركات") } }
            )
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showCategoryPicker = true }, modifier = Modifier.weight(1f)) { Icon(Icons.Default.Category, null); Text("تصنيفات الأصناف") }
                OutlinedButton(onClick = { showCountryPicker = true }, modifier = Modifier.weight(1f)) { Icon(Icons.Default.Public, null); Text("بلد المنشأ") }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("الأصناف: " + filteredProducts.size, fontWeight = FontWeight.Bold)
                TextButton(onClick = { selectedIds = if (selectedIds.size == filteredProducts.size) emptySet() else filteredProducts.map { it.id }.toSet() }) { Text("تحديد الكل") }
            }

            // Country of Origin Search Lens Filter Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Public, contentDescription = "Country Lens", modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("عدسة المنشأ:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            }
            OutlinedTextField(
                value = countrySearch,
                onValueChange = { countrySearch = it; viewModel.setCountryFilter(if (it.isBlank()) "الكل" else it) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                singleLine = true,
                label = { Text("ابحث أو اكتب بلد المنشأ يدوياً") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { if (countrySearch.isNotBlank()) IconButton(onClick = { countrySearch = ""; viewModel.setCountryFilter("الكل") }) { Icon(Icons.Default.Clear, null) } }
            )
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(countries.filter { countrySearch.isBlank() || it.contains(countrySearch, ignoreCase = true) }) { country ->
                    FilterChip(
                        selected = countryFilter == country,
                        onClick = { countrySearch = if (country == "الكل") "" else country; viewModel.setCountryFilter(country) },
                        label = { Text(country) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Category Filter Chips
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Products List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(filteredProducts) { product ->
                    val shelfLife = viewModel.calculateShelfLifeStatus(product.expiryDate, product.minRequiredShelfLifeMonths)
                    val statusColor = when (shelfLife.first) {
                        MatchStatus.GREEN -> MaterialTheme.colorScheme.primary
                        MatchStatus.YELLOW -> MaterialTheme.colorScheme.tertiary
                        MatchStatus.RED -> MaterialTheme.colorScheme.error
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (selectedIds.isNotEmpty()) selectedIds = if (product.id in selectedIds) selectedIds - product.id else selectedIds + product.id else selectedProductForDetail = product },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                Checkbox(checked = product.id in selectedIds, onCheckedChange = { checked ->
                                    selectedIds = if (checked) selectedIds + product.id else selectedIds - product.id
                                })
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = product.tradeNameAr.ifBlank { product.tradeNameEn },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = statusColor.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = product.category,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "الاسم العلمي: ${product.scientificNameEn} (${product.scientificNameAr})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "التركيز: ${product.strength} | الشكل: ${product.dosageForm}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = "المنشأ: ${product.countryOfOrigin}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = shelfLife.second,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor
                                )
                                Text(
                                    text = "العبوة: ${product.packSize} (${product.unit})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                            Text(
                                text = if (!product.imageUri.isNullOrBlank() && File(product.imageUri).isFile) "✓ توجد صورة للصنف" else "لا توجد صورة للصنف",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!product.imageUri.isNullOrBlank() && File(product.imageUri).isFile) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCategoryPicker) ProductFilterDialog("تصنيفات الأصناف", categories, categorySearch,
        onQuery = { categorySearch = it }, onSelect = { selectedCategory = it; showCategoryPicker = false; categorySearch = "" }, onDismiss = { showCategoryPicker = false })
    if (showCountryPicker) ProductFilterDialog("بلدان المنشأ", countries, countrySearch,
        onQuery = { countrySearch = it }, onSelect = { viewModel.setCountryFilter(it); showCountryPicker = false }, onDismiss = { showCountryPicker = false })
    if (showManufacturerPicker) ProductFilterDialog("الشركات المصنّعة", manufacturers, manufacturerSearch,
        onQuery = { manufacturerSearch = it }, onSelect = { selectedManufacturer = it; manufacturerSearch = if (it == "الكل") "" else it; showManufacturerPicker = false }, onDismiss = { showManufacturerPicker = false })
    if (showBulkExport) BulkProductExportDialog(allProducts.filter { it.id in selectedIds }, onDismiss = { showBulkExport = false; selectedIds = emptySet() })

    if (showAddDialog) {
        AddEditProductDialog(
            onDismiss = { showAddDialog = false },
            onSave = { product ->
                viewModel.addProduct(product)
                showAddDialog = false
            }
        )
    }

    selectedProductForDetail?.let { product ->
        ProductDetailDialog(
            product = product,
            viewModel = viewModel,
            onDismiss = { selectedProductForDetail = null },
            onDelete = {
                viewModel.deleteProduct(product)
                selectedProductForDetail = null
            },
            onEdit = {
                productToEdit = product
                selectedProductForDetail = null
                if (EditAccess.isConfigured(settings)) editUnlocked = true else showEditPassword = true
            }
        )
    }
    if (showEditPassword) {
        EditPasswordDialog(settings = settings, onDismiss = { showEditPassword = false; productToEdit = null },
            onGranted = { showEditPassword = false; editUnlocked = true })
    }
    productToEdit?.takeIf { editUnlocked }?.let { target ->
        AddEditProductDialog(initialProduct = target, existingCountries = countries.drop(1),
            onDismiss = { productToEdit = null; editUnlocked = false },
            onSave = { viewModel.updateProduct(it); productToEdit = null; editUnlocked = false })
    }
}

@Composable
private fun ProductFilterDialog(title: String, values: List<String>, query: String, onQuery: (String) -> Unit, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = {
        Column(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
            OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(), placeholder = { Text("بحث في القائمة") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
            LazyColumn(Modifier.weight(1f)) {
                items(values.filter { query.isBlank() || it.contains(query, true) }) { value -> ListItem(headlineContent = { Text(value) }, modifier = Modifier.fillMaxWidth().clickable { onSelect(value) }); Divider() }
            }
        }
    }, confirmButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } })
}

@Composable
private fun BulkProductExportDialog(products: List<ProductEntity>, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var format by remember { mutableStateOf("text") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("مشاركة " + products.size + " أصناف") },
        text = { Column { Text("اختر صيغة المشاركة"); listOf("text" to "نصوص", "pdf" to "PDF", "xlsx" to "Excel").forEach { (key, label) -> Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(selected = format == key, onClick = { format = key }); Text(label) } } } },
        confirmButton = { Button(onClick = {
            try {
                if (format == "text") {
                    val body = products.joinToString("\n\n--------------------\n\n") { ProductExportService.buildText(it, emptyList()) }
                    val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(android.content.Intent.EXTRA_TEXT, body) }
                    context.startActivity(android.content.Intent.createChooser(send, "مشاركة الأصناف"))
                } else {
                    val file = if (format == "pdf") ProductExportService.createMultiPdf(context, products) else ProductExportService.createMultiXlsx(context, products)
                    ProductImageStorage.shareExportFile(context, file, if (format == "pdf") "application/pdf" else "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "مشاركة الأصناف")
                }
                onDismiss()
            } catch (e: Exception) { android.widget.Toast.makeText(context, e.localizedMessage ?: "تعذر التصدير", android.widget.Toast.LENGTH_LONG).show() }
        }) { Text("مشاركة الآن") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } })
}

@Composable
fun AddEditProductDialog(initialProduct: ProductEntity? = null, existingCountries: List<String> = emptyList(), onDismiss: () -> Unit, onSave: (ProductEntity) -> Unit) {
    var tradeNameAr by remember(initialProduct) { mutableStateOf(initialProduct?.tradeNameAr ?: "") }
    var tradeNameEn by remember(initialProduct) { mutableStateOf(initialProduct?.tradeNameEn ?: "") }
    var scientificNameAr by remember(initialProduct) { mutableStateOf(initialProduct?.scientificNameAr ?: "") }
    var scientificNameEn by remember(initialProduct) { mutableStateOf(initialProduct?.scientificNameEn ?: "") }
    var strength by remember(initialProduct) { mutableStateOf(initialProduct?.strength ?: "") }
    var dosageForm by remember(initialProduct) { mutableStateOf(initialProduct?.dosageForm ?: "Vial") }
    var packSize by remember(initialProduct) { mutableStateOf(initialProduct?.packSize ?: "") }
    var unit by remember(initialProduct) { mutableStateOf(initialProduct?.unit ?: "Box") }
    var description by remember(initialProduct) { mutableStateOf(initialProduct?.description ?: "") }
    var category by remember(initialProduct) { mutableStateOf(initialProduct?.category ?: "Antibiotics") }
    var manufacturer by remember(initialProduct) { mutableStateOf(initialProduct?.manufacturer ?: "") }
    var countryOfOrigin by remember(initialProduct) { mutableStateOf(initialProduct?.countryOfOrigin ?: "الهند (India)") }
    var brandName by remember(initialProduct) { mutableStateOf(initialProduct?.brandName ?: "") }
    var registrationNo by remember(initialProduct) { mutableStateOf(initialProduct?.registrationNo ?: "") }
    var qualityCertificates by remember(initialProduct) { mutableStateOf(initialProduct?.qualityCertificates ?: "WHO-GMP") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var imagePath by remember(initialProduct) { mutableStateOf(initialProduct?.imageUri) }
    var imageBusy by remember { mutableStateOf(false) }
    var imageError by remember { mutableStateOf<String?>(null) }

    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val capturedUri = cameraUri
        if (success && capturedUri != null) scope.launch {
            imageBusy = true
            imageError = null
            try { imagePath = withContext(Dispatchers.IO) { ProductImageStorage.saveUri(context, capturedUri) } }
            catch (e: Exception) { imageError = "تعذر حفظ صورة الكاميرا: ${e.localizedMessage ?: "خطأ غير معروف"}" }
            finally { imageBusy = false }
        }
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            imageBusy = true
            imageError = null
            try {
                try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
                imagePath = withContext(Dispatchers.IO) { ProductImageStorage.saveUri(context, uri) }
            }
            catch (e: Exception) { imageError = "تعذر قراءة الصورة: ${e.localizedMessage ?: "صيغة غير مدعومة"}" }
            finally { imageBusy = false }
        }
    }

    FullScreenAlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = { Text(if (initialProduct == null) "إضافة صنف طبي جديد" else "تعديل بيانات الصنف", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text("صورة الصنف", fontWeight = FontWeight.Bold)
                        if (imagePath != null) AsyncImage(model = File(imagePath!!), contentDescription = "معاينة صورة الصنف", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().height(190.dp))
                        else Surface(Modifier.fillMaxWidth().height(90.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(34.dp)) }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { try { val captureUri = ProductImageStorage.createCameraCaptureUri(context); cameraUri = captureUri; cameraLauncher.launch(captureUri) } catch (e: Exception) { imageError = "تعذر فتح الكاميرا: ${e.localizedMessage}" } }, enabled = !imageBusy, modifier = Modifier.weight(1f)) { Icon(Icons.Default.PhotoCamera, null); Text("التقاط") }
                            OutlinedButton(onClick = { galleryLauncher.launch(arrayOf("image/*")) }, enabled = !imageBusy, modifier = Modifier.weight(1f)) { Icon(Icons.Default.PhotoLibrary, null); Text("المعرض") }
                        }
                        if (imagePath != null) TextButton(onClick = { imagePath = null }) { Text("إزالة الصورة") }
                        if (imageBusy) LinearProgressIndicator(Modifier.fillMaxWidth())
                        imageError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        Text("تُضغط الصورة وتُحفظ داخل بيانات التطبيق، ولا تزيد حجم APK.", style = MaterialTheme.typography.bodySmall)
                    }
                    item { OutlinedTextField(value = tradeNameAr, onValueChange = { tradeNameAr = it }, label = { Text("الاسم التجاري بالعربية") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = tradeNameEn, onValueChange = { tradeNameEn = it }, label = { Text("الاسم التجاري بالإنجليزية") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = scientificNameEn, onValueChange = { scientificNameEn = it }, label = { Text("الاسم العلمي (English)") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = scientificNameAr, onValueChange = { scientificNameAr = it }, label = { Text("الاسم العلمي بالعربية") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("وصف الصنف") }, modifier = Modifier.fillMaxWidth(), minLines = 2) }
                    item { OutlinedTextField(value = strength, onValueChange = { strength = it }, label = { Text("التركيز Strength (e.g. 1g)") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = dosageForm, onValueChange = { dosageForm = it }, label = { Text("الشكل الصيدلاني (Vial / Tablet)") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = packSize, onValueChange = { packSize = it }, label = { Text("حجم العبوة Pack Size") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("وحدة القياس Unit (Box / Vial)") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("التصنيف الطبي Category") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = manufacturer, onValueChange = { manufacturer = it }, label = { Text("الشركة المصنعة Manufacturer") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = countryOfOrigin, onValueChange = { countryOfOrigin = it }, label = { Text("بلد المنشأ Country of Origin") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = brandName, onValueChange = { brandName = it }, label = { Text("العلامة التجارية") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = registrationNo, onValueChange = { registrationNo = it }, label = { Text("رقم التسجيل") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = qualityCertificates, onValueChange = { qualityCertificates = it }, label = { Text("شهادات الجودة") }, modifier = Modifier.fillMaxWidth()) }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (tradeNameEn.isNotBlank() || tradeNameAr.isNotBlank()) {
                    onSave(
                        (initialProduct ?: ProductEntity(
                            tradeNameAr = tradeNameAr, tradeNameEn = tradeNameEn,
                            scientificNameAr = scientificNameAr, scientificNameEn = scientificNameEn,
                            strength = strength, dosageForm = dosageForm, packSize = packSize, unit = unit,
                            description = description, category = category, manufacturer = manufacturer,
                            countryOfOrigin = countryOfOrigin, brandName = brandName,
                            registrationNo = registrationNo, qualityCertificates = qualityCertificates
                        )).copy(
                            imageUri = imagePath, tradeNameAr = tradeNameAr, tradeNameEn = tradeNameEn,
                            scientificNameAr = scientificNameAr, scientificNameEn = scientificNameEn,
                            strength = strength, dosageForm = dosageForm, packSize = packSize, unit = unit,
                            description = description, category = category, manufacturer = manufacturer,
                            countryOfOrigin = countryOfOrigin, brandName = brandName,
                            registrationNo = registrationNo, qualityCertificates = qualityCertificates,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }
            }) {
                Text(if (initialProduct == null) "حفظ الصنف" else "حفظ التعديلات")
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
fun ProductDetailDialog(product: ProductEntity, viewModel: MainViewModel, onDismiss: () -> Unit, onDelete: () -> Unit, onEdit: () -> Unit) {
    val offers by viewModel.getOffersForProduct(product.id).collectAsState(initial = emptyList())
    val suppliers by viewModel.suppliers.collectAsState()
    val supplierNames = remember(suppliers) { suppliers.associate { it.id to (it.nameAr.ifBlank { it.nameEn }) } }
    var showExportDialog by remember { mutableStateOf(false) }
    var showImagePreview by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    FullScreenAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(product.tradeNameAr.ifBlank { product.tradeNameEn }, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!product.imageUri.isNullOrBlank() && File(product.imageUri).isFile) {
                    AsyncImage(model = File(product.imageUri), contentDescription = "صورة الصنف - اضغط للتكبير", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp)).clickable { showImagePreview = true })
                    Text("اضغط على الصورة لعرضها بالحجم الكامل", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                } else {
                    Text("لا توجد صورة لهذا الصنف", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("الاسم التجاري: ${product.tradeNameEn}")
                Text("الاسم العلمي: ${product.scientificNameEn} / ${product.scientificNameAr}")
                Text("التركيز والشكل: ${product.strength} - ${product.dosageForm}")
                Text("المصنع: ${product.manufacturer} (${product.countryOfOrigin})")
                Text("التصنيف: ${product.category}")
                Text("حجم العبوة: ${product.packSize} | الوحدة: ${product.unit}")
                Text("بلد المنشأ: ${product.countryOfOrigin}")
                Text("العلامة التجارية: ${product.brandName}")
                Text("رقم التسجيل: ${product.registrationNo}")
                Text("شهادات الجودة: ${product.qualityCertificates}")
                Text("الوصف: ${product.description}")
                Divider()
                Text("عروض الأسعار المتاحة (${offers.size}):", fontWeight = FontWeight.Bold)
                if (offers.isEmpty()) {
                    Text("لا توجد عروض أسعار مسجلة لهذا الصنف حالياً.", style = MaterialTheme.typography.bodySmall)
                } else {
                    offers.forEach { offer ->
                        Text("• ${offer.price} ${offer.currency} | الكمية: ${offer.availableQty} | التوريد: ${offer.supplyDurationDays} يوم")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { showExportDialog = true }) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("مشاركة / تصدير")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onEdit) { Icon(Icons.Default.Edit, null); Text("تعديل") }
                TextButton(onClick = { showDeleteConfirm = true }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("حذف الصنف") }
            }
        }
    )
    if (showImagePreview && !product.imageUri.isNullOrBlank()) {
        Dialog(onDismissRequest = { showImagePreview = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(Modifier.fillMaxWidth().fillMaxHeight(0.9f), shape = RoundedCornerShape(16.dp)) {
                Box(Modifier.fillMaxSize()) {
                    AsyncImage(model = File(product.imageUri), contentDescription = "صورة الصنف بالحجم الكامل", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(10.dp))
                    IconButton(onClick = { showImagePreview = false }, modifier = Modifier.align(Alignment.TopEnd)) { Icon(Icons.Default.Close, "إغلاق") }
                }
            }
        }
    }
    if (showDeleteConfirm) {
        FullScreenAlertDialog(onDismissRequest = { showDeleteConfirm = false },
            title = { Text("تأكيد حذف الصنف") },
            text = { Text("هل أنت متأكد من حذف هذا الصنف؟ لا يمكن التراجع عن هذه العملية.") },
            confirmButton = { TextButton(onClick = { showDeleteConfirm = false; onDelete() }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("نعم، احذف") } },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("إلغاء") } })
    }
    if (showExportDialog) {
        ProductExportDialog(product, offers, supplierNames, onDismiss = { showExportDialog = false })
    }
}

@Composable
fun ProductExportDialog(
    product: ProductEntity,
    offers: List<com.example.data.entity.PriceOfferEntity>,
    supplierNames: Map<Long, String>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedFormat by remember { mutableStateOf("pdf") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var textShareReturned by remember { mutableStateOf(false) }
    val hasImage = !product.imageUri.isNullOrBlank() && File(product.imageUri!!).isFile

    val textShareLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        // The Sharesheet returns control after the user leaves the target app.
        // Ask explicitly before opening the separate image share flow.
        if (hasImage) textShareReturned = true else onDismiss()
    }

    FullScreenAlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = {
            Text(
                if (textShareReturned) "مشاركة صورة الصنف" else "طريقة مشاركة الصنف",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (textShareReturned) {
                    Text("إذا انتهيت من إرسال النص، يمكنك الآن مشاركة صورة الصنف بشكل منفصل.")
                    Text("ستفتح قائمة المشاركة لاختيار واتساب أو أي تطبيق آخر.")
                } else {
                    Text("اختر الصيغة المناسبة. سيتم تضمين بيانات الصنف وعروض الأسعار في الملفات.")
                    listOf(
                        Triple("pdf", "PDF", "تقرير منسق للطباعة والحفظ، مع صورة الصنف."),
                        Triple("xlsx", "Excel", "جدول قابل للفرز والتصفية والتعديل، مع صورة الصنف."),
                        Triple("text", "نص عادي", "مشاركة التفاصيل كنص، ثم مشاركة الصورة برسالة منفصلة.")
                    ).forEach { (value, title, description) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedFormat == value,
                                onClick = { selectedFormat = value },
                                enabled = !busy
                            )
                            Column(Modifier.weight(1f)) {
                                Text(title, fontWeight = FontWeight.SemiBold)
                                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                if (busy) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text("جارٍ تجهيز الملف...", style = MaterialTheme.typography.bodySmall)
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                enabled = !busy,
                onClick = {
                    if (textShareReturned) {
                        try {
                            ProductImageStorage.shareImage(context, product)
                            onDismiss()
                        } catch (e: Exception) {
                            error = "تعذرت مشاركة الصورة: ${e.localizedMessage ?: "خطأ غير معروف"}"
                        }
                    } else when (selectedFormat) {
                        "text" -> {
                            val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_SUBJECT, "بيانات الصنف: ${product.tradeNameEn.ifBlank { product.tradeNameAr }}")
                                putExtra(android.content.Intent.EXTRA_TEXT, ProductExportService.buildText(product, offers, supplierNames))
                            }
                            textShareLauncher.launch(android.content.Intent.createChooser(send, "مشاركة بيانات الصنف كنص"))
                        }
                        "pdf", "xlsx" -> {
                            busy = true
                            error = null
                            scope.launch {
                                try {
                                    val file = withContext(Dispatchers.IO) {
                                        if (selectedFormat == "pdf") ProductExportService.createPdf(context, product, offers, supplierNames)
                                        else ProductExportService.createXlsx(context, product, offers, supplierNames)
                                    }
                                    val mime = if (selectedFormat == "pdf") "application/pdf"
                                    else "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                    ProductImageStorage.shareExportFile(
                                        context, file, mime,
                                        if (selectedFormat == "pdf") "مشاركة تقرير PDF" else "مشاركة ملف Excel"
                                    )
                                    onDismiss()
                                } catch (e: Exception) {
                                    error = "تعذر إنشاء الملف: ${e.localizedMessage ?: "خطأ غير معروف"}"
                                } finally {
                                    busy = false
                                }
                            }
                        }
                    }
                }
            ) {
                Text(if (textShareReturned) "مشاركة الصورة الآن" else if (selectedFormat == "text") "مشاركة النص" else "إنشاء ومشاركة الملف")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) {
                Text(if (textShareReturned) "إنهاء" else "إلغاء")
            }
        }
    )
}
