package com.example.ui.security

import com.example.ui.components.FullScreenAlertDialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.data.entity.AppSettingEntity

@Composable
fun EditPasswordDialog(
    settings: List<AppSettingEntity>,
    onDismiss: () -> Unit,
    onGranted: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val configured = EditAccess.isConfigured(settings)
    FullScreenAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("صلاحية تعديل البيانات") },
        text = {
            Column {
                Text(if (configured) "أدخل كلمة مرور التعديل للمتابعة." else "لم يتم إعداد كلمة مرور التعديل. انتقل إلى الإعدادات وأنشئ كلمة مرور أولاً.")
                if (configured) OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    label = { Text("كلمة المرور") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                error?.let { Text(it) }
            }
        },
        confirmButton = {
            if (configured) Button(onClick = {
                if (EditAccess.verify(password, settings)) onGranted()
                else error = "كلمة المرور غير صحيحة."
            }) { Text("تحقق واسمح بالتعديل") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } }
    )
}
