package com.example.fdl.pamsimasbilling.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.fdl.pamsimasbilling.R
import com.example.fdl.pamsimasbilling.data.DataManager

@Composable
fun KategoriRow(
    item: DataManager.KategoriItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    isIndonesian: Boolean,
    textHapus: String,
    isLocked: Boolean = false
) {
    val defaultTagText = if (isIndonesian) {
        stringResource(R.string.kc_default_tag_id)
    } else {
        stringResource(R.string.kc_default_tag_en)
    }

    val twoTierTagText = if (isIndonesian) {
        stringResource(R.string.kc_mode_2tier_tag_id)
    } else {
        stringResource(R.string.kc_mode_2tier_tag_en)
    }

    val threeTierTagText = if (isIndonesian) {
        stringResource(R.string.kc_mode_3tier_tag_id)
    } else {
        stringResource(R.string.kc_mode_3tier_tag_en)
    }

    val editDescText = if (isIndonesian) {
        stringResource(R.string.kc_edit_desc_id)
    } else {
        stringResource(R.string.kc_edit_desc_en)
    }

    val deleteDescText = if (isIndonesian) {
        stringResource(R.string.kc_delete_desc_id)
    } else {
        stringResource(R.string.kc_delete_desc_en)
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FBFE)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.nama,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B4F72)
                    )
                    if (item.isDefault) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = defaultTagText, fontSize = 9.sp, color = Color(0xFF27AE60))
                    }
                    val modeLabel = when (item.mode) {
                        "2tier", "tier" -> twoTierTagText
                        "3tier" -> threeTierTagText
                        else -> ""
                    }
                    if (modeLabel.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = modeLabel, fontSize = 9.sp, color = Color(0xFF3498DB))
                    }
                }

                val tarifText = when (item.mode) {
                    "flat" -> "Rp ${item.tarifFlat}/m³"
                    "2tier", "tier" -> "0-${item.tier1Batas}: Rp ${item.tier1Harga}, >${item.tier1Batas}: Rp ${item.tier2Harga}"
                    "3tier" -> "0-${item.tier1Batas}: Rp ${item.tier1Harga}, ${item.tier1Batas + 1}-${item.tier2Batas}: Rp ${item.tier2Harga}, >${item.tier2Batas}: Rp ${item.tier3Harga}"
                    else -> "Rp ${item.tarifFlat}/m³"
                }
                Text(text = tarifText, fontSize = 11.sp, color = Color(0xFF3498DB))
            }

            IconButton(onClick = onEdit, modifier = Modifier.size(32.dp), enabled = !isLocked) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = editDescText,
                    tint = if (isLocked) Color(0xFFBDC3C7) else Color(0xFF3498DB),
                    modifier = Modifier.size(18.dp)
                )
            }

            if (!item.isDefault || item.id != "warga") {
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp), enabled = !isLocked) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = if (textHapus.isNotBlank()) textHapus else deleteDescText,
                        tint = if (isLocked) Color(0xFFBDC3C7) else Color(0xFFE74C3C),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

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
    val ctx = LocalContext.current

    var nama by remember { mutableStateOf(item?.nama ?: "") }
    var mode by remember { mutableStateOf(item?.mode ?: "flat") }
    var tarifFlat by remember { mutableStateOf(item?.tarifFlat?.toString() ?: "3500") }
    var tier1Batas by remember { mutableStateOf(item?.tier1Batas?.toString() ?: "10") }
    var tier1Harga by remember { mutableStateOf(item?.tier1Harga?.toString() ?: "3000") }
    var tier2Batas by remember { mutableStateOf(item?.tier2Batas?.toString() ?: "9999") }
    var tier2Harga by remember { mutableStateOf(item?.tier2Harga?.toString() ?: "5000") }
    var tier3Batas by remember { mutableStateOf(item?.tier3Batas?.toString() ?: "9999") }
    var tier3Harga by remember { mutableStateOf(item?.tier3Harga?.toString() ?: "7000") }

    val textNama = if (isIndonesian) stringResource(R.string.kc_label_name_id) else stringResource(R.string.kc_label_name_en)
    val textMode = if (isIndonesian) stringResource(R.string.kc_label_mode_id) else stringResource(R.string.kc_label_mode_en)
    val textFlat = if (isIndonesian) stringResource(R.string.kc_mode_flat_id) else stringResource(R.string.kc_mode_flat_en)
    val textTwoTierChip = if (isIndonesian) stringResource(R.string.kc_chip_2tier_id) else stringResource(R.string.kc_chip_2tier_en)
    val textThreeTierChip = if (isIndonesian) stringResource(R.string.kc_chip_3tier_id) else stringResource(R.string.kc_chip_3tier_en)
    val textTarifFlat = if (isIndonesian) stringResource(R.string.kc_rate_flat_id) else stringResource(R.string.kc_rate_flat_en)
    val textTwoTierSchema = if (isIndonesian) stringResource(R.string.kc_schema_2tier_id) else stringResource(R.string.kc_schema_2tier_en)
    val textThreeTierSchema = if (isIndonesian) stringResource(R.string.kc_schema_3tier_id) else stringResource(R.string.kc_schema_3tier_en)
    val textTier1Batas = if (isIndonesian) stringResource(R.string.kc_tier1_limit_id) else stringResource(R.string.kc_tier1_limit_en)
    val textTier1Harga = if (isIndonesian) stringResource(R.string.kc_tier1_price_id) else stringResource(R.string.kc_tier1_price_en)
    val textTier2Batas = if (isIndonesian) stringResource(R.string.kc_tier2_limit_id) else stringResource(R.string.kc_tier2_limit_en)
    val textTier2Harga = if (isIndonesian) stringResource(R.string.kc_tier2_price_id) else stringResource(R.string.kc_tier2_price_en)
    val textTier3Batas = if (isIndonesian) stringResource(R.string.kc_tier3_limit_id) else stringResource(R.string.kc_tier3_limit_en)
    val textTier3Harga = if (isIndonesian) stringResource(R.string.kc_tier3_price_id) else stringResource(R.string.kc_tier3_price_en)
    val textWajib = if (isIndonesian) stringResource(R.string.kc_toast_name_required_id) else stringResource(R.string.kc_toast_name_required_en)
    val textCurrencyRp = if (isIndonesian) stringResource(R.string.kc_currency_rp_id) else stringResource(R.string.kc_currency_rp_en)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.75f).imePadding(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72))
                    TextButton(onClick = onDismiss) { Text(text = "✕", color = Color.Gray) }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Text(text = textNama, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2C3E50), modifier = Modifier.padding(bottom = 4.dp))
                OutlinedTextField(
                    value = nama,
                    onValueChange = { newValue -> nama = newValue },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    enabled = !namaReadOnly,
                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(text = textMode, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2C3E50), modifier = Modifier.padding(bottom = 4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = mode == "flat", onClick = { mode = "flat" }, label = { Text(textFlat, fontSize = 11.sp) })
                    FilterChip(selected = mode == "2tier", onClick = { mode = "2tier" }, label = { Text(textTwoTierChip, fontSize = 11.sp) })
                    FilterChip(selected = mode == "3tier", onClick = { mode = "3tier" }, label = { Text(textThreeTierChip, fontSize = 11.sp) })
                }
                Spacer(modifier = Modifier.height(12.dp))

                if (mode == "flat") {
                    Text(text = textTarifFlat, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2C3E50), modifier = Modifier.padding(bottom = 4.dp))
                    OutlinedTextField(
                        value = tarifFlat,
                        onValueChange = { newValue -> if (newValue.isEmpty() || newValue.all { it.isDigit() }) tarifFlat = newValue },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        trailingIcon = { Text(textCurrencyRp, fontSize = 12.sp, color = Color.Gray) }
                    )
                }

                if (mode == "2tier") {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FF)), shape = RoundedCornerShape(8.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = textTwoTierSchema, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72), modifier = Modifier.padding(bottom = 8.dp))
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = textTier1Batas, fontSize = 9.sp, color = Color.Gray)
                                    OutlinedTextField(
                                        value = tier1Batas,
                                        onValueChange = { newValue -> if (newValue.isEmpty() || newValue.all { it.isDigit() }) tier1Batas = newValue },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        singleLine = true,
                                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = textTier1Harga, fontSize = 9.sp, color = Color.Gray)
                                    OutlinedTextField(
                                        value = tier1Harga,
                                        onValueChange = { newValue -> if (newValue.isEmpty() || newValue.all { it.isDigit() }) tier1Harga = newValue },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        singleLine = true,
                                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        trailingIcon = { Text(textCurrencyRp, fontSize = 10.sp) }
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = textTier2Batas, fontSize = 9.sp, color = Color.Gray)
                                    OutlinedTextField(
                                        value = tier2Batas,
                                        onValueChange = { newValue -> if (newValue.isEmpty() || newValue.all { it.isDigit() }) tier2Batas = newValue },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        singleLine = true,
                                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = textTier2Harga, fontSize = 9.sp, color = Color.Gray)
                                    OutlinedTextField(
                                        value = tier2Harga,
                                        onValueChange = { newValue -> if (newValue.isEmpty() || newValue.all { it.isDigit() }) tier2Harga = newValue },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        singleLine = true,
                                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        trailingIcon = { Text(textCurrencyRp, fontSize = 10.sp) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (mode == "3tier") {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FF)), shape = RoundedCornerShape(8.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = textThreeTierSchema, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72), modifier = Modifier.padding(bottom = 8.dp))
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = textTier1Batas, fontSize = 9.sp, color = Color.Gray)
                                    OutlinedTextField(
                                        value = tier1Batas,
                                        onValueChange = { newValue -> if (newValue.isEmpty() || newValue.all { it.isDigit() }) tier1Batas = newValue },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        singleLine = true,
                                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = textTier1Harga, fontSize = 9.sp, color = Color.Gray)
                                    OutlinedTextField(
                                        value = tier1Harga,
                                        onValueChange = { newValue -> if (newValue.isEmpty() || newValue.all { it.isDigit() }) tier1Harga = newValue },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        singleLine = true,
                                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        trailingIcon = { Text(textCurrencyRp, fontSize = 10.sp) }
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = textTier2Batas, fontSize = 9.sp, color = Color.Gray)
                                    OutlinedTextField(
                                        value = tier2Batas,
                                        onValueChange = { newValue -> if (newValue.isEmpty() || newValue.all { it.isDigit() }) tier2Batas = newValue },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        singleLine = true,
                                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = textTier2Harga, fontSize = 9.sp, color = Color.Gray)
                                    OutlinedTextField(
                                        value = tier2Harga,
                                        onValueChange = { newValue -> if (newValue.isEmpty() || newValue.all { it.isDigit() }) tier2Harga = newValue },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        singleLine = true,
                                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        trailingIcon = { Text(textCurrencyRp, fontSize = 10.sp) }
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = textTier3Batas, fontSize = 9.sp, color = Color.Gray)
                                    OutlinedTextField(
                                        value = tier3Batas,
                                        onValueChange = { newValue -> if (newValue.isEmpty() || newValue.all { it.isDigit() }) tier3Batas = newValue },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        singleLine = true,
                                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = textTier3Harga, fontSize = 9.sp, color = Color.Gray)
                                    OutlinedTextField(
                                        value = tier3Harga,
                                        onValueChange = { newValue -> if (newValue.isEmpty() || newValue.all { it.isDigit() }) tier3Harga = newValue },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        singleLine = true,
                                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        trailingIcon = { Text(textCurrencyRp, fontSize = 10.sp) }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(25.dp)) {
                        Text(textBatal, fontSize = 14.sp)
                    }
                    Button(
                        onClick = {
                            if (nama.isBlank()) {
                                Toast.makeText(ctx, textWajib, Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val newItem = DataManager.KategoriItem(
                                id = item?.id ?: "cat_${System.currentTimeMillis()}",
                                nama = nama.trim(),
                                isDefault = item?.isDefault ?: false,
                                mode = mode,
                                tarifFlat = tarifFlat.toIntOrNull() ?: 3500,
                                tier1Batas = tier1Batas.toIntOrNull() ?: 10,
                                tier1Harga = tier1Harga.toIntOrNull() ?: 3000,
                                tier2Batas = tier2Batas.toIntOrNull() ?: 9999,
                                tier2Harga = tier2Harga.toIntOrNull() ?: 5000,
                                tier3Batas = tier3Batas.toIntOrNull() ?: 9999,
                                tier3Harga = tier3Harga.toIntOrNull() ?: 7000
                            )
                            onSave(newItem)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3498DB))
                    ) {
                        Text(textSimpan, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(120.dp))
            }
        }
    }
}