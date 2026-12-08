package com.example.fdl.pamsimasbilling.utils

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fdl.pamsimasbilling.MainActivity // <-- IMPORT INI SUDAH BENAR

// ==========================================
// 1. FUNGSI RESTART APP (VERSI PALING AMPUH)
// ==========================================
fun restartApp(context: Context) {
    // 1. Buat Intent langsung ke MainActivity
    val intent = Intent(context, MainActivity::class.java)
    
    // 2. Hapus semua tumpukan layar sebelumnya (CLEAR_TASK sangat penting)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    
    // 3. Jalankan Intent
    context.startActivity(intent)
    
    // 4. MATIKAN PROSES JVM SECARA LANGSUNG
    // Runtime.exit(0) lebih dijamin berhasil mematikan total dibanding killProcess 
    // agar Android tidak mencoba me-restore state layar sebelumnya.
    Runtime.getRuntime().exit(0)
}

// ==========================================
// 2. KOMPONEN SETTINGS SECTION
// ==========================================
@Composable
fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3498DB),
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

// ==========================================
// 3. KOMPONEN NUMBER INPUT
// ==========================================
@Composable
fun NumberInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    suffix: String = "",
    enabled: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                        onValueChange(newValue)
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                enabled = enabled,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color(0xFFD6EAF8),
                    focusedBorderColor = Color(0xFF3498DB),
                    disabledBorderColor = Color(0xFFE0E0E0),
                    disabledTextColor = Color.Gray
                )
            )
            if (suffix.isNotBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = suffix,
                    fontSize = 12.sp,
                    color = if (enabled) Color.Black else Color.Gray
                )
            }
        }
    }
}