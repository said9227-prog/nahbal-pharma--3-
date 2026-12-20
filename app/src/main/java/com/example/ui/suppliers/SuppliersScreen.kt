package com.example.ui.suppliers

import com.example.ui.components.FullScreenAlertDialog

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import com.example.ui.security.EditAccess
import com.example.ui.security.EditPasswordDialog
import com.example.data.entity.SupplierEntity
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuppliersScreen(viewModel: MainViewModel) {
    val suppliers by viewModel.suppliers.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedSupplier by remember { mutableStateOf<SupplierEntity?>(null) }
    var supplierToEdit by remember { mutableStateOf<SupplierEntity?>(null) }
    var showEditPassword by remember { mutableStateOf(false) }
    var editUnlocked by remember { mutableStateOf(false) }
    val settings by viewModel.settings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إدارة الموردين", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Supplier")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Supplier")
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
            items(suppliers) { supplier ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedSupplier = supplier },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Business,
                                        contentDescription = "Supplier",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column {
                                    Text(
                                        text = supplier.nameAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = supplier.nameEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Person, contentDescription = "Contact", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text(text = supplier.contactPerson, style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Phone, contentDescription = "Phone", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text(text = supplier.phone, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = "Address", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(text = supplier.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddSupplierDialog(
            onDismiss = { showAddDialog = false },
            onSave = { supplier ->
                viewModel.addSupplier(supplier)
                showAddDialog = false
            }
        )
    }

    selectedSupplier?.let { supplier ->
        SupplierDetailDialog(
            supplier = supplier,
            onDismiss = { selectedSupplier = null },
            onDelete = {
                viewModel.deleteSupplier(supplier)
                selectedSupplier = null
            },
            onEdit = {
                supplierToEdit = supplier
                selectedSupplier = null
                if (EditAccess.isConfigured(settings)) editUnlocked = true else showEditPassword = true
            }
        )
    }
    if (showEditPassword) {
        EditPasswordDialog(settings = settings, onDismiss = { showEditPassword = false; supplierToEdit = null },
            onGranted = { showEditPassword = false; editUnlocked = true })
    }
    supplierToEdit?.takeIf { editUnlocked }?.let { target ->
        AddSupplierDialog(initialSupplier = target, onDismiss = { supplierToEdit = null; editUnlocked = false },
            onSave = { viewModel.updateSupplier(it); supplierToEdit = null; editUnlocked = false })
    }
}

@Composable
fun AddSupplierDialog(initialSupplier: SupplierEntity? = null, onDismiss: () -> Unit, onSave: (SupplierEntity) -> Unit) {
    var nameAr by remember(initialSupplier) { mutableStateOf(initialSupplier?.nameAr ?: "") }
    var nameEn by remember(initialSupplier) { mutableStateOf(initialSupplier?.nameEn ?: "") }
    var phone by remember(initialSupplier) { mutableStateOf(initialSupplier?.phone ?: "") }
    var whatsapp by remember(initialSupplier) { mutableStateOf(initialSupplier?.whatsapp ?: "") }
    var email by remember(initialSupplier) { mutableStateOf(initialSupplier?.email ?: "") }
    var address by remember(initialSupplier) { mutableStateOf(initialSupplier?.address ?: "") }
    var contactPerson by remember(initialSupplier) { mutableStateOf(initialSupplier?.contactPerson ?: "") }
    var notes by remember(initialSupplier) { mutableStateOf(initialSupplier?.notes ?: "") }

    FullScreenAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialSupplier == null) "إضافة مورد جديد" else "تعديل بيانات المورد", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { OutlinedTextField(value = nameAr, onValueChange = { nameAr = it }, label = { Text("اسم المورد بالعربية") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("اسم المورد بالإنجليزية") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = contactPerson, onValueChange = { contactPerson = it }, label = { Text("الشخص المسؤول") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("رقم الهاتف") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("رقم واتساب") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("البريد الإلكتروني") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("العنوان") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("ملاحظات") }, modifier = Modifier.fillMaxWidth()) }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (nameAr.isNotBlank() || nameEn.isNotBlank()) {
                    onSave(
                        (initialSupplier ?: SupplierEntity(
                            nameAr = nameAr, nameEn = nameEn, phone = phone, whatsapp = whatsapp,
                            email = email, address = address, contactPerson = contactPerson, notes = notes
                        )).copy(
                            nameAr = nameAr, nameEn = nameEn, phone = phone, whatsapp = whatsapp,
                            email = email, address = address, contactPerson = contactPerson, notes = notes
                        )
                    )
                }
            }) {
                Text(if (initialSupplier == null) "حفظ المورد" else "حفظ التعديلات")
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
fun SupplierDetailDialog(supplier: SupplierEntity, onDismiss: () -> Unit, onDelete: () -> Unit, onEdit: () -> Unit) {
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val whatsappNumber = supplier.whatsapp.filter { it.isDigit() }
    FullScreenAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(supplier.nameAr, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("الاسم بالإنجليزية: ${supplier.nameEn}")
                Text("الشخص المسؤول: ${supplier.contactPerson}")
                Text("الهاتف: ${supplier.phone}")
                Text("واتساب: ${supplier.whatsapp}")
                Text("البريد: ${supplier.email}")
                Text("العنوان: ${supplier.address}")
                if (supplier.notes.isNotBlank()) {
                    Text("ملاحظات: ${supplier.notes}")
                }
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = {
                    if (whatsappNumber.isNotBlank()) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${whatsappNumber}"))
                        try { context.startActivity(intent) } catch (_: Exception) { }
                    }
                }, enabled = whatsappNumber.isNotBlank()) { Icon(Icons.Default.Chat, null); Text("واتساب") }
                TextButton(onClick = onEdit) { Icon(Icons.Default.Edit, null); Text("تعديل") }
                TextButton(onClick = onDismiss) { Text("إغلاق") }
            }
        },
        dismissButton = {
            TextButton(onClick = { showDeleteConfirm = true }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("حذف المورد") }
        }
    )
    if (showDeleteConfirm) {
        FullScreenAlertDialog(onDismissRequest = { showDeleteConfirm = false }, title = { Text("تأكيد حذف المورد") },
            text = { Text("هل تريد حذف المورد ${supplier.nameAr}؟ لا يمكن التراجع عن هذه العملية.") },
            confirmButton = { TextButton(onClick = { showDeleteConfirm = false; onDelete() }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("نعم، احذف") } },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("إلغاء") } })
    }
}
