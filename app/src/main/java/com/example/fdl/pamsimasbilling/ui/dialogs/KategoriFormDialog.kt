package com.example.fdl.pamsimasbilling.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fdl.pamsimasbilling.data.DataManager

@Composable
fun KategoriFormDialog(
    title: String,
    item: DataManager.KategoriItem?,
    isIndonesian: Boolean,
    textSimpan: String,
    textBatal: String,
    namaReadOnly: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (DataManager.KategoriItem) -> Unit
) {
    var nama by remember { mutableStateOf(item?.nama ?: "") }
    var mode by remember { mutableStateOf(item?.mode ?: "flat") }
    var tarifFlat by remember { mutableStateOf((item?.tarifFlat ?: 3500).toString()) }
    var tier1Batas by remember { mutableStateOf((item?.tier1Batas ?: 10).toString()) }
    var tier1Harga by remember { mutableStateOf((item?.tier1Harga ?: 3000).toString()) }
    var tier2Batas by remember { mutableStateOf((item?.tier2Batas ?: 9999).toString()) }
    var tier2Harga by remember { mutableStateOf((item?.tier2Harga ?: 5000).toString()) }
    var tier3Batas by remember { mutableStateOf((item?.tier3Batas ?: 9999).toString()) }
    var tier3Harga by remember { mutableStateOf((item?.tier3Harga ?: 7000).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Kategori") }, modifier = Modifier.fillMaxWidth(), readOnly = namaReadOnly, singleLine = true)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Mode: $mode", fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = tarifFlat, onValueChange = { if (it.isEmpty() || it.all { c -> c.isDigit() }) tarifFlat = it }, label = { Text("Tarif Flat") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val newItem = DataManager.KategoriItem(
                    id = item?.id ?: "cat_${System.currentTimeMillis()}",
                    nama = nama, isDefault = item?.isDefault ?: false, mode = mode,
                    tarifFlat = tarifFlat.toIntOrNull() ?: 3500,
                    tier1Batas = tier1Batas.toIntOrNull() ?: 10, tier1Harga = tier1Harga.toIntOrNull() ?: 3000,
                    tier2Batas = tier2Batas.toIntOrNull() ?: 9999, tier2Harga = tier2Harga.toIntOrNull() ?: 5000,
                    tier3Batas = tier3Batas.toIntOrNull() ?: 9999, tier3Harga = tier3Harga.toIntOrNull() ?: 7000
                )
                onSave(newItem)
            }) { Text(textSimpan) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(textBatal) } }
    )
}