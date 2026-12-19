package com.example.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.viewmodel.MainViewModel
import com.example.ui.security.EditAccess
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: MainViewModel, onNavigateToAiSettings: () -> Unit) {
    val settings by viewModel.settings.collectAsState(initial = emptyList())
    val darkModeSetting = settings.find { it.key == "dark_mode" }?.value == "true"
    val scope = rememberCoroutineScope()

    var language by remember { mutableStateOf("العربية (Arabic)") }
    var currency by remember { mutableStateOf("YER (ريال)") }
    var oldEditPassword by remember { mutableStateOf("") }
    var newEditPassword by remember { mutableStateOf("") }
    var confirmEditPassword by remember { mutableStateOf("") }
    var editPasswordMessage by remember { mutableStateOf<String?>(null) }
    val editPasswordConfigured = EditAccess.isConfigured(settings)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إعدادات التطبيق", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "الذكاء الاصطناعي والمزودون",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToAiSettings() },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.SmartToy, contentDescription = "AI", tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("إعدادات مزودي الذكاء الاصطناعي", fontWeight = FontWeight.Bold)
                                Text("إضافة وضبط مفاتيح API ونماذج OpenAI / DeepSeek / Gemini", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            }
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = "Go")
                    }
                }
            }

            item {
                Text(
                    text = "التفضيلات العامة",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Default.DarkMode, contentDescription = "Dark Mode")
                                Column {
                                    Text("الوضع الداكن / الفاتح")
                                    Text("افتراضي: الوضع الفاتح", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            }
                            Switch(
                                checked = darkModeSetting,
                                onCheckedChange = { isChecked ->
                                    scope.launch {
                                        viewModel.updateSetting("dark_mode", isChecked.toString())
                                    }
                                }
                            )
                        }
                        Divider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Default.Language, contentDescription = "Language")
                                Text("لغة التطبيق (Language)")
                            }
                            Text(language, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Divider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Default.AttachMoney, contentDescription = "Currency")
                                Text("العملة الافتراضية")
                            }
                            Text(currency, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item { Text("حماية تعديل الأصناف والموردين", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (editPasswordConfigured) "كلمة مرور التعديل مفعّلة" else "لم يتم تعيين كلمة مرور بعد")
                        if (editPasswordConfigured) OutlinedTextField(value = oldEditPassword, onValueChange = { oldEditPassword = it }, label = { Text("كلمة المرور الحالية") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(value = newEditPassword, onValueChange = { newEditPassword = it }, label = { Text("كلمة المرور الجديدة (4 أحرف على الأقل)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(value = confirmEditPassword, onValueChange = { confirmEditPassword = it }, label = { Text("تأكيد كلمة المرور") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Button(onClick = {
                            when {
                                editPasswordConfigured && !EditAccess.verify(oldEditPassword, settings) -> editPasswordMessage = "كلمة المرور الحالية غير صحيحة."
                                newEditPassword.length < 4 -> editPasswordMessage = "استخدم 4 أحرف أو أرقام على الأقل."
                                newEditPassword != confirmEditPassword -> editPasswordMessage = "كلمتا المرور غير متطابقتين."
                                else -> {
                                    val salt = EditAccess.createSalt()
                                    scope.launch {
                                        viewModel.updateSetting(EditAccess.SALT_KEY, salt)
                                        viewModel.updateSetting(EditAccess.HASH_KEY, EditAccess.hash(newEditPassword, salt))
                                    }
                                    oldEditPassword = ""; newEditPassword = ""; confirmEditPassword = ""
                                    editPasswordMessage = "تم حفظ كلمة المرور. سيُطلب إدخالها قبل تعديل الأصناف أو الموردين."
                                }
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text(if (editPasswordConfigured) "تغيير كلمة مرور التعديل" else "إنشاء كلمة مرور التعديل") }
                        editPasswordMessage?.let { Text(it, color = if (it.startsWith("تم")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) }
                        Text("إضافة الأصناف والموردين متاحة كالمعتاد. كلمة المرور مطلوبة فقط لتعديل السجلات الموجودة.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                Text(
                    text = "النسخ الاحتياطي والبيانات",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.CloudUpload, contentDescription = "Backup", modifier = Modifier.padding(end = 8.dp))
                            Text("تصدير النسخة الاحتياطية (Backup Data)")
                        }
                        OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.CloudDownload, contentDescription = "Restore", modifier = Modifier.padding(end = 8.dp))
                            Text("استعادة البيانات (Restore)")
                        }
                    }
                }
            }

            item {
                Text(
                    text = "حول التطبيق",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("NAHBAL PHARMA", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("Enterprise Medical Supply & Tender Management System", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        Text("الإصدار: 1.0.0 (Build 2026)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
