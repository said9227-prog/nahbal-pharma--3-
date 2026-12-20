package com.example.ui.ai

import com.example.ui.components.FullScreenAlertDialog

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
import com.example.data.entity.AiProviderEntity
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiProviderSettingsScreen(viewModel: MainViewModel) {
    val providers by viewModel.aiProviders.collectAsState(initial = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedProviderForEdit by remember { mutableStateOf<AiProviderEntity?>(null) }
    var providerToDelete by remember { mutableStateOf<AiProviderEntity?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إعدادات مزودي الذكاء الاصطناعي (AI Providers)", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Provider")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Provider")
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
            item {
                Text(
                    text = "يدعم النظام أي واجهة متوافقة مع OpenAI API (مثل OpenAI, DeepSeek, Gemini, Anthropic, Ollama والمزيد).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            items(providers) { provider ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (provider.isDefault) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.SmartToy, contentDescription = "AI", tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = provider.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (provider.isDefault) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = "الافتراضي",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Base URL: ${provider.baseUrl}", style = MaterialTheme.typography.bodySmall)
                        Text("Model ID: ${provider.modelId}", style = MaterialTheme.typography.bodySmall)
                        Text("API Key: ${if (provider.apiKey.isNotBlank()) "••••••••••••" else "غير مسجل"}", style = MaterialTheme.typography.bodySmall)
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!provider.isDefault) {
                                TextButton(onClick = {
                                    scope.launch {
                                        viewModel.setDefaultAiProvider(provider)
                                    }
                                }) {
                                    Text("تعيين كافتراضي")
                                }
                            }
                            TextButton(onClick = { selectedProviderForEdit = provider }) {
                                Text("تعديل")
                            }
                            IconButton(onClick = { providerToDelete = provider }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    providerToDelete?.let { target ->
        FullScreenAlertDialog(onDismissRequest = { providerToDelete = null },
            title = { Text("تأكيد حذف مزود الذكاء الاصطناعي") },
            text = { Text("هل تريد حذف المزود ${target.name}؟") },
            confirmButton = { TextButton(onClick = { scope.launch { viewModel.deleteAiProvider(target); providerToDelete = null } }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("نعم، احذف") } },
            dismissButton = { TextButton(onClick = { providerToDelete = null }) { Text("إلغاء") } })
    }

    if (showAddDialog) {
        AddEditAiProviderDialog(
            provider = null,
            onDismiss = { showAddDialog = false },
            onSave = { newProvider ->
                scope.launch {
                    viewModel.saveAiProvider(newProvider)
                    showAddDialog = false
                }
            }
        )
    }

    selectedProviderForEdit?.let { provider ->
        AddEditAiProviderDialog(
            provider = provider,
            onDismiss = { selectedProviderForEdit = null },
            onSave = { updated ->
                scope.launch {
                    viewModel.saveAiProvider(updated)
                    selectedProviderForEdit = null
                }
            }
        )
    }
}

@Composable
fun AddEditAiProviderDialog(provider: AiProviderEntity?, onDismiss: () -> Unit, onSave: (AiProviderEntity) -> Unit) {
    var name by remember { mutableStateOf(provider?.name ?: "") }
    var baseUrl by remember { mutableStateOf(provider?.baseUrl ?: "https://api.openai.com/v1") }
    var apiKey by remember { mutableStateOf(provider?.apiKey ?: "") }
    var modelId by remember { mutableStateOf(provider?.modelId ?: "gpt-4o") }
    var temperature by remember { mutableStateOf(provider?.temperature?.toString() ?: "0.7") }
    var maxTokens by remember { mutableStateOf(provider?.maxTokens?.toString() ?: "1500") }

    FullScreenAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (provider == null) "إضافة مزود ذكاء اصطناعي" else "تعديل مزود الذكاء الاصطناعي", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Provider Name (اسم المزود)") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it }, label = { Text("API Base URL") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = apiKey, onValueChange = { apiKey = it }, label = { Text("API Key") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = modelId, onValueChange = { modelId = it }, label = { Text("Model ID (معرف النموذج)") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = temperature, onValueChange = { temperature = it }, label = { Text("Temperature (الإبداع)") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = maxTokens, onValueChange = { maxTokens = it }, label = { Text("Max Tokens (الحد الأقصى)") }, modifier = Modifier.fillMaxWidth()) }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank() && baseUrl.isNotBlank()) {
                    onSave(
                        AiProviderEntity(
                            id = provider?.id ?: 0L,
                            name = name,
                            baseUrl = baseUrl,
                            apiKey = apiKey,
                            modelId = modelId,
                            temperature = temperature.toFloatOrNull() ?: 0.7f,
                            maxTokens = maxTokens.toIntOrNull() ?: 1500,
                            isDefault = provider?.isDefault ?: false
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
