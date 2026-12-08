package com.example.fdl.pamsimasbilling.ui.dialogs

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.fdl.pamsimasbilling.data.DataManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportPelangganDialog(
    onDismiss: () -> Unit,
    onImported: (Int) -> Unit
) {
    val context = LocalContext.current
    val dataManager = remember { DataManager(context) }
    val isIndonesian = Locale.getDefault().language == "in" || Locale.getDefault().language == "id"

    var textInput by remember { mutableStateOf("") }
    var showPreview by remember { mutableStateOf(false) }
    var previewList by remember { mutableStateOf<List<DataManager.Pelanggan>>(emptyList()) }
    var errorLines by remember { mutableStateOf<List<String>>(emptyList()) }
    var isImporting by remember { mutableStateOf(false) }
    var isReadingFile by remember { mutableStateOf(false) }

    val textTitle = if (isIndonesian) "Import Pelanggan / CSV" else "Import from AI / CSV"
    val textDesc = if (isIndonesian)
        "Paste data atau pilih file CSV dengan format:\nNama,Alamat,NoMeter,NoWA(Opsional)\n\nContoh:\nBudi,Jl. Mawar 1,MTR001,08123456789"
    else
        "Paste data or choose CSV file with format:\nName,Address,MeterNo,WA(Optional)"
    val textHint = if (isIndonesian) "Paste data CSV di sini..." else "Paste CSV data here..."
    val textPreview = if (isIndonesian) "Preview (${previewList.size} pelanggan)" else "Preview (${previewList.size} customers)"
    val textImport = if (isIndonesian) "IMPORT ${previewList.size} PELANGGAN" else "IMPORT ${previewList.size} CUSTOMERS"
    val textBerhasil = if (isIndonesian) "Berhasil import %d pelanggan!" else "Successfully imported %d customers!"
    val textError = if (isIndonesian) "Ada %d baris error / duplikat (dilewati)" else "%d lines skipped (errors/duplicates)"
    val textImporting = if (isIndonesian) "Mengimport..." else "Importing..."
    val textReading = if (isIndonesian) "Membaca file..." else "Reading file..."

    // ✅ LAUNCHER FILE PICKER (Storage Access Framework - tidak perlu permission)
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            isReadingFile = true
            try {
                val fileName = getFileName(context, uri)
                val content = readCsvFile(context, uri)
                
                if (content.isNotBlank()) {
                    textInput = content
                    Toast.makeText(
                        context,
                        "File '$fileName' berhasil dibaca! (${content.lines().size} baris)",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(
                        context,
                        "File kosong atau tidak valid!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Gagal membaca file: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                isReadingFile = false
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = textTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B4F72)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FF)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = textDesc,
                        fontSize = 11.sp,
                        color = Color(0xFF2C3E50),
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text(textHint, fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    shape = RoundedCornerShape(10.dp),
                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                    maxLines = 100
                )

                Spacer(modifier = Modifier.height(12.dp))

                // ✅ TOMBOL PILIH FILE CSV (CARA 2)
                Button(
                    onClick = {
                        if (isReadingFile) return@Button
                        filePickerLauncher.launch(arrayOf("text/csv", "text/plain", "text/comma-separated-values", "*/*"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E44AD)),
                    enabled = !isReadingFile
                ) {
                    Text(text = if (isReadingFile) "⏳" else "📁", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isReadingFile) textReading else "PILIH FILE CSV",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // TOMBOL PREVIEW DATA (CARA 1)
                Button(
                    onClick = {
                        try {
                            val parsed = parseImportData(textInput, dataManager)
                            previewList = parsed.first
                            errorLines = parsed.second
                            if (previewList.isNotEmpty()) {
                                showPreview = true
                            } else {
                                Toast.makeText(
                                    context,
                                    if (isIndonesian) "Tidak ada data valid / semua duplikat!" else "No valid data or all duplicates!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Error: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3498DB)),
                    enabled = textInput.isNotBlank()
                ) {
                    Text(text = "📋", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PREVIEW DATA",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (showPreview && previewList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = textPreview,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B4F72)
                    )

                    if (errorLines.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = String.format(textError, errorLines.size),
                            fontSize = 11.sp,
                            color = Color(0xFFE74C3C)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    previewList.take(5).forEachIndexed { index, pelanggan ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${index + 1}.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray,
                                    modifier = Modifier.width(24.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pelanggan.nama,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B4F72)
                                    )
                                    Text(
                                        text = "${pelanggan.alamat} • ${pelanggan.noMeter}",
                                        fontSize = 10.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }

                    if (previewList.size > 5) {
                        Text(
                            text = if (isIndonesian) "... dan ${previewList.size - 5} lainnya" else "... and ${previewList.size - 5} more",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (isImporting) return@Button
                            isImporting = true
                            try {
                                dataManager.tambahPelangganBatch(previewList)
                                
                                Toast.makeText(
                                    context,
                                    String.format(textBerhasil, previewList.size),
                                    Toast.LENGTH_LONG
                                ).show()
                                
                                isImporting = false
                                onImported(previewList.size)
                            } catch (e: Exception) {
                                isImporting = false
                                Toast.makeText(
                                    context,
                                    "Error saat import: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isImporting) Color.Gray else Color(0xFF27AE60)
                        ),
                        enabled = !isImporting
                    ) {
                        Text(
                            text = if (isImporting) textImporting else textImport,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// FUNGSI BANTUAN: Baca File CSV
// ==========================================

/**
 * Membaca isi file dari URI menggunakan ContentResolver
 */
fun readCsvFile(context: Context, uri: Uri): String {
    val contentResolver = context.contentResolver
    val inputStream = contentResolver.openInputStream(uri)
    
    if (inputStream == null) {
        throw Exception("Tidak bisa membuka file")
    }

    val bufferedReader = inputStream.bufferedReader()
    val content = bufferedReader.readText()
    bufferedReader.close()
    inputStream.close()
    
    return content
}

/**
 * Mendapatkan nama file dari URI
 */
fun getFileName(context: Context, uri: Uri): String {
    var result: String? = null
    
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    result = it.getString(index)
                }
            }
        }
    }
    
    if (result == null) {
        result = uri.path
        val cut = result?.lastIndexOf('/')
        if (cut != null && cut != -1) {
            result = result?.substring(cut + 1)
        }
    }
    
    return result ?: "file.csv"
}

// ==========================================
// FUNGSI PARSE DATA (SAMA SEPERTI SEBELUMNYA)
// ==========================================

fun parseImportData(
    text: String,
    dataManager: DataManager
): Pair<List<DataManager.Pelanggan>, List<String>> {
    val validList = mutableListOf<DataManager.Pelanggan>()
    val errorLines = mutableListOf<String>()
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    val existingPelangganList = try { dataManager.getPelangganList() } catch (e: Exception) { emptyList() }
    val existingMeterIds = existingPelangganList.map { it.noMeter }.toMutableSet()

    var counter = existingPelangganList.size + 1

    val lines = text.lines().filter { it.isNotBlank() }

    lines.forEach { line ->
        try {
            val cleaned = line.trim()
            if (cleaned.lowercase().contains("nama") && cleaned.lowercase().contains("alamat")) {
                return@forEach
            }

            val parts = cleaned.split(",").map { it.trim() }

            if (parts.size >= 3) {
                val nama = parts[0]
                val alamat = parts[1]
                val noMeter = parts[2]

                if (nama.isNotBlank() && alamat.isNotBlank() && noMeter.isNotBlank()) {
                    if (!existingMeterIds.contains(noMeter)) {
                        val pelanggan = DataManager.Pelanggan(
                            id = "CUST_${String.format("%03d", counter++)}",
                            nama = nama,
                            noRumah = "",
                            alamat = alamat,
                            noMeter = noMeter,
                            whatsapp = if (parts.size >= 4) parts[3] else "",
                            kategoriId = "warga",
                            meterAwal = 0,
                            status = "aktif",
                            tanggalDaftar = today
                        )
                        validList.add(pelanggan)
                        existingMeterIds.add(noMeter)
                    } else {
                        errorLines.add(cleaned)
                    }
                } else {
                    errorLines.add(cleaned)
                }
            } else {
                errorLines.add(cleaned)
            }
        } catch (e: Exception) {
            errorLines.add(line)
        }
    }

    return Pair(validList, errorLines)
}