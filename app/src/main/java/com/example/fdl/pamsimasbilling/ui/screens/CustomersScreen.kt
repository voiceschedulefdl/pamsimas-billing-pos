package com.example.fdl.pamsimasbilling.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.fdl.pamsimasbilling.data.DataManager
import com.example.fdl.pamsimasbilling.ui.dialogs.ImportPelangganDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersScreen() {
    val context = LocalContext.current
    val dataManager = remember { DataManager(context) }
    val isIndonesian = Locale.getDefault().language == "in" || Locale.getDefault().language == "id"

    // === CEK STATUS TRIAL & AKTIVASI ===
    val isTrialActive = remember { dataManager.isTrialActive() }
    val isActivated = remember { dataManager.isActivated() }
    val isLocked = !isTrialActive && !isActivated
    // =====================================

    var pelangganList by remember { mutableStateOf(emptyList<DataManager.Pelanggan>()) }
    var kategoriList by remember { mutableStateOf(emptyList<DataManager.KategoriItem>()) }

    LaunchedEffect(Unit) {
        try {
            pelangganList = dataManager.getPelangganList().sortedBy { it.noMeter.toIntOrNull() ?: 0 }
            kategoriList = dataManager.getKategoriList()
        } catch (e: Exception) {
            pelangganList = emptyList()
            kategoriList = emptyList()
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var filterStatus by remember { mutableStateOf("semua") }

    var showFormDialog by remember { mutableStateOf(false) }
    var editPelanggan by remember { mutableStateOf<DataManager.Pelanggan?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleteTargetId by remember { mutableStateOf<String?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }

    val textTitle = if (isIndonesian) "Daftar Pelanggan" else "Customer List"
    val textSearch = if (isIndonesian) "Cari nama atau alamat..." else "Search name or address..."
    val textAdd = if (isIndonesian) "Tambah Pelanggan" else "Add Customer"
    val textDelete = if (isIndonesian) "Hapus Pelanggan" else "Delete Customer"
    val textDeleteConfirm = if (isIndonesian) "Yakin hapus pelanggan ini?" else "Sure to delete this customer?"
    val textYes = if (isIndonesian) "Ya, Hapus" else "Yes, Delete"
    val textNo = if (isIndonesian) "Batal" else "Cancel"
    val textEmpty = if (isIndonesian) "Belum ada pelanggan. Tap + untuk tambah." else "No customers yet. Tap + to add."
    val textTotal = if (isIndonesian) "Total" else "Total"
    val textAktif = if (isIndonesian) "Aktif" else "Active"
    val textNonaktif = if (isIndonesian) "Nonaktif" else "Inactive"
    val textSemua = if (isIndonesian) "Semua" else "All"

    val filteredList = remember(pelangganList, searchQuery, filterStatus) {
        pelangganList.filter { p ->
            val matchSearch = searchQuery.isEmpty() ||
                p.nama.contains(searchQuery, ignoreCase = true) ||
                p.alamat.contains(searchQuery, ignoreCase = true) ||
                p.noMeter.contains(searchQuery, ignoreCase = true)
            val matchStatus = filterStatus == "semua" || p.status == filterStatus
            matchSearch && matchStatus
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FBFE))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = textTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B4F72)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$textTotal: ${pelangganList.size} | $textAktif: ${pelangganList.count { it.status == "aktif" }}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showImportDialog = true },
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27AE60)),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(text = "📋", fontSize = 20.sp)
                        }

                        IconButton(
                            onClick = {
                                editPelanggan = null
                                showFormDialog = true
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFF3498DB), RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = textAdd,
                                tint = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(textSearch, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray)
                    },
                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("semua" to textSemua, "aktif" to textAktif, "nonaktif" to textNonaktif).forEach { (value, label) ->
                        FilterChip(
                            selected = filterStatus == value,
                            onClick = { filterStatus = value },
                            label = { Text(label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF3498DB),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color(0xFFBDC3C7),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = textEmpty,
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredList.forEach { pelanggan ->
                    PelangganCard(
                        pelanggan = pelanggan,
                        kategoriList = kategoriList,
                        dataManager = dataManager,
                        isIndonesian = isIndonesian,
                        isLocked = isLocked,
                        onEdit = {
                            if (isLocked) {
                                Toast.makeText(context, "Masa trial berakhir. Aktifkan PRO untuk mengedit data pelanggan.", Toast.LENGTH_SHORT).show()
                                return@PelangganCard
                            }
                            editPelanggan = pelanggan
                            showFormDialog = true
                        },
                        onDelete = {
                            if (isLocked) {
                                Toast.makeText(context, "Masa trial berakhir. Aktifkan PRO untuk menghapus data pelanggan.", Toast.LENGTH_SHORT).show()
                                return@PelangganCard
                            }
                            deleteTargetId = pelanggan.id
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }

    if (showFormDialog) {
        val pelangganForEdit = editPelanggan
        PelangganFormDialog(
            pelanggan = pelangganForEdit,
            kategoriList = kategoriList,
            dataManager = dataManager,
            isIndonesian = isIndonesian,
            onDismiss = {
                showFormDialog = false
                editPelanggan = null
            },
            onSave = { p ->
                try {
                    if (pelangganForEdit == null) {
                        dataManager.tambahPelanggan(p)
                        Toast.makeText(context, if (isIndonesian) "Pelanggan ditambahkan!" else "Customer added!", Toast.LENGTH_SHORT).show()
                    } else {
                        dataManager.updatePelanggan(p)
                        Toast.makeText(context, if (isIndonesian) "Pelanggan diperbarui!" else "Customer updated!", Toast.LENGTH_SHORT).show()
                    }
                    pelangganList = dataManager.getPelangganList().sortedBy { it.noMeter.toIntOrNull() ?: 0 }
                    kategoriList = dataManager.getKategoriList()
                } catch (e: Exception) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
                showFormDialog = false
                editPelanggan = null
            }
        )
    }

    if (showDeleteDialog) {
        val targetId = deleteTargetId
        if (targetId != null) {
            val targetPelanggan = pelangganList.find { it.id == targetId }
            if (targetPelanggan != null) {
                AlertDialog(
                    onDismissRequest = {
                        showDeleteDialog = false
                        deleteTargetId = null
                    },
                    title = { Text(textDelete) },
                    text = {
                        Column {
                            Text(text = textDeleteConfirm, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${targetPelanggan.nama} (${targetPelanggan.alamat.ifBlank { "-" }})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE74C3C)
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                try {
                                    dataManager.hapusPelanggan(targetId)
                                    pelangganList = dataManager.getPelangganList().sortedBy { it.noMeter.toIntOrNull() ?: 0 }
                                    Toast.makeText(context, if (isIndonesian) "Pelanggan dihapus" else "Customer deleted", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                                showDeleteDialog = false
                                deleteTargetId = null
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE74C3C))
                        ) {
                            Text(textYes, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showDeleteDialog = false
                            deleteTargetId = null
                        }) {
                            Text(textNo)
                        }
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    showDeleteDialog = false
                    deleteTargetId = null
                }
            }
        }
    }

    if (showImportDialog) {
        ImportPelangganDialog(
            onDismiss = { showImportDialog = false },
            onImported = { _ ->
                showImportDialog = false
                try {
                    pelangganList = dataManager.getPelangganList().sortedBy { it.noMeter.toIntOrNull() ?: 0 }
                    kategoriList = dataManager.getKategoriList()
                } catch (e: Exception) {
                    // Ignore
                }
            }
        )
    }
}

@Composable
fun PelangganCard(
    pelanggan: DataManager.Pelanggan,
    kategoriList: List<DataManager.KategoriItem>,
    dataManager: DataManager,
    isIndonesian: Boolean,
    isLocked: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val kategori = kategoriList.find { it.id == pelanggan.kategoriId }
    val statusColor = if (pelanggan.status == "aktif") Color(0xFF27AE60) else Color(0xFFE74C3C)
    val statusText = if (pelanggan.status == "aktif")
        (if (isIndonesian) "Aktif" else "Active")
    else
        (if (isIndonesian) "Nonaktif" else "Inactive")

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pelanggan.nama,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B4F72),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = pelanggan.noMeter,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
                Row {
                    IconButton(
                        onClick = {
                            if (isLocked) {
                                onEdit()
                                return@IconButton
                            }
                            try { onEdit() } catch (e: Exception) {}
                        },
                        modifier = Modifier.size(32.dp),
                        enabled = !isLocked
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = if (isLocked) Color(0xFFBDC3C7) else Color(0xFF3498DB),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (isLocked) {
                                onDelete()
                                return@IconButton
                            }
                            try { onDelete() } catch (e: Exception) {}
                        },
                        modifier = Modifier.size(32.dp),
                        enabled = !isLocked
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = if (isLocked) Color(0xFFBDC3C7) else Color(0xFFE74C3C),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (pelanggan.whatsapp.isNotBlank()) {
                        Text(
                            text = "WA: ${pelanggan.whatsapp}",
                            fontSize = 10.sp,
                            color = Color(0xFF27AE60)
                        )
                    }
                    if (pelanggan.alamat.isNotBlank()) {
                        Text(
                            text = pelanggan.alamat,
                            fontSize = 10.sp,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(statusColor, RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = statusText,
                        fontSize = 10.sp,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    if (kategori != null) {
                        Text(
                            text = dataManager.getNamaKategoriTampil(kategori),
                            fontSize = 10.sp,
                            color = Color(0xFF3498DB),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PelangganFormDialog(
    pelanggan: DataManager.Pelanggan?,
    kategoriList: List<DataManager.KategoriItem>,
    dataManager: DataManager,
    isIndonesian: Boolean,
    onDismiss: () -> Unit,
    onSave: (DataManager.Pelanggan) -> Unit
) {
    val context = LocalContext.current

    var nama by remember { mutableStateOf(pelanggan?.nama ?: "") }
    var alamat by remember { mutableStateOf(pelanggan?.alamat ?: "") }
    var noMeter by remember { mutableStateOf(pelanggan?.noMeter ?: "") }
    var whatsapp by remember { mutableStateOf(pelanggan?.whatsapp ?: "") }
    var kategoriId by remember { mutableStateOf(pelanggan?.kategoriId ?: (kategoriList.firstOrNull()?.id ?: "warga")) }
    var meterAwal by remember { mutableStateOf(pelanggan?.meterAwal?.toString() ?: "0") }
    var status by remember { mutableStateOf(pelanggan?.status ?: "aktif") }

    val textTitle = if (pelanggan == null)
        (if (isIndonesian) "Tambah Pelanggan Baru" else "Add New Customer")
    else
        (if (isIndonesian) "Edit Pelanggan" else "Edit Customer")

    val textNama = if (isIndonesian) "Nama Pelanggan *" else "Customer Name *"
    val textAlamat = if (isIndonesian) "Alamat *" else "Address *"
    val textNoMeter = if (isIndonesian) "No. Meter (ID) *" else "Meter No. (ID) *"
    val textWA = if (isIndonesian) "No. WhatsApp" else "WhatsApp No."
    val textKategori = if (isIndonesian) "Kategori *" else "Category *"
    val textMeterAwal = if (isIndonesian) "Meteran Awal (m³)" else "Initial Meter (m³)"
    val textStatus = if (isIndonesian) "Status" else "Status"
    val textSimpan = if (isIndonesian) "Simpan" else "Save"
    val textBatal = if (isIndonesian) "Batal" else "Cancel"
    val textWajib = if (isIndonesian) "Lengkapi field wajib (*)" else "Fill required fields (*)"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .imePadding()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 600.dp)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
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

                    FormField(label = textNama, value = nama, onValueChange = { nama = it })
                    FormField(label = textAlamat, value = alamat, onValueChange = { alamat = it })
                    FormField(label = textNoMeter, value = noMeter, onValueChange = { noMeter = it })
                    FormField(label = textWA, value = whatsapp, onValueChange = { whatsapp = it }, keyboardType = KeyboardType.Phone)

                    Text(
                        text = textKategori,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2C3E50),
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                    var expanded by remember { mutableStateOf(false) }
                    val selectedKategori = kategoriList.find { it.id == kategoriId }
                    Box {
                        OutlinedButton(
                            onClick = { expanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = selectedKategori?.let { dataManager.getNamaKategoriTampil(it) } ?: "-",
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Start
                            )
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            kategoriList.forEach { kat ->
                                DropdownMenuItem(
                                    text = {
                                        val katNamaTampil = dataManager.getNamaKategoriTampil(kat)
                                        val tarifText = if (kat.mode == "tier") {
                                            "0-${kat.tier1Batas}: Rp ${kat.tier1Harga}, >${kat.tier1Batas}: Rp ${kat.tier2Harga}"
                                        } else {
                                            "Rp ${kat.tarifFlat}/m³"
                                        }
                                        Text("$katNamaTampil ($tarifText)", fontSize = 11.sp)
                                    },
                                    onClick = {
                                        kategoriId = kat.id
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    FormField(
                        label = textMeterAwal,
                        value = meterAwal,
                        onValueChange = { newValue ->
                            if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                                meterAwal = newValue
                            }
                        },
                        keyboardType = KeyboardType.Number
                    )

                    Text(
                        text = textStatus,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2C3E50),
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "aktif" to (if (isIndonesian) "Aktif" else "Active"),
                            "nonaktif" to (if (isIndonesian) "Nonaktif" else "Inactive")
                        ).forEach { (value, label) ->
                            FilterChip(
                                selected = status == value,
                                onClick = { status = value },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(25.dp)
                        ) {
                            Text(textBatal, fontSize = 14.sp)
                        }
                        Button(
                            onClick = {
                                if (nama.isBlank() || alamat.isBlank() || noMeter.isBlank()) {
                                    Toast.makeText(context, textWajib, Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                try {
                                    val existingList = dataManager.getPelangganList()
                                    val isDuplicate = existingList.any { existing ->
                                        existing.noMeter.trim().equals(noMeter.trim(), ignoreCase = true) &&
                                            existing.id != pelanggan?.id
                                    }

                                    if (isDuplicate) {
                                        Toast.makeText(
                                            context,
                                            if (isIndonesian) "Gagal! Nomor Meter tersebut sudah terdaftar." else "Failed! Meter Number already exists.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        return@Button
                                    }

                                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                    val p = DataManager.Pelanggan(
                                        id = pelanggan?.id ?: dataManager.generatePelangganId(),
                                        nama = nama.trim(),
                                        noRumah = "",
                                        alamat = alamat.trim(),
                                        noMeter = noMeter.trim(),
                                        whatsapp = whatsapp.trim(),
                                        kategoriId = kategoriId,
                                        meterAwal = meterAwal.toIntOrNull() ?: 0,
                                        status = status,
                                        tanggalDaftar = pelanggan?.tanggalDaftar ?: today
                                    )
                                    onSave(p)
                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Error: ${e.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(25.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3498DB))
                        ) {
                            Text(textSimpan, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2C3E50),
            modifier = Modifier.padding(bottom = 4.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
        )
    }
}
