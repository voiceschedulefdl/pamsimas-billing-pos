package com.example.fdl.pamsimasbilling.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.fdl.pamsimasbilling.R
import com.example.fdl.pamsimasbilling.data.DataManager
import com.example.fdl.pamsimasbilling.ui.dialogs.MeterEditDialog
import com.example.fdl.pamsimasbilling.ui.dialogs.MeterHapusDialog
import com.example.fdl.pamsimasbilling.ui.dialogs.MeterKonfirmasiDialog
import com.example.fdl.pamsimasbilling.ui.dialogs.MeterPelangganPicker
import com.example.fdl.pamsimasbilling.ui.dialogs.PrintDialog
import java.util.Locale

data class RingkasanPeriode(
    val lunasCount: Int,
    val belumLunasCount: Int,
    val belumDicatatCount: Int,
    val totalPendapatan: Int,
    val daftarLunas: List<String>,
    val daftarBelumLunas: List<String>,
    val daftarBelumDicatat: List<String>
)

@Composable
fun MeterScreen() {
    val context = LocalContext.current
    val dataManager = remember { DataManager(context) }
    val isIndonesian = Locale.getDefault().language == "in" || Locale.getDefault().language == "id"

    val isTrialActive = remember { dataManager.isTrialActive() }
    val isActivated = remember { dataManager.isActivated() }
    val isLocked = !isTrialActive && !isActivated

    var showPrintDialog by remember { mutableStateOf(false) }
    var lastPrintedTagihan by remember { mutableStateOf<DataManager.Tagihan?>(null) }

    var periodeSaatIni by remember { mutableStateOf(dataManager.getPeriodeSaatIni()) }
    var showPeriodPicker by remember { mutableStateOf(false) }
    var dataRefreshTrigger by remember { mutableStateOf(0) }

    LaunchedEffect(periodeSaatIni) {
        dataManager.setPeriodeTersimpan(periodeSaatIni)
    }

    val pelangganList by remember {
        mutableStateOf(dataManager.getPelangganList().filter { it.status == "aktif" })
    }
    var showPilihDialog by remember { mutableStateOf(false) }
    var selectedPelanggan by remember { mutableStateOf<DataManager.Pelanggan?>(null) }
    var meterBaru by remember { mutableStateOf("") }
    var fotoPath by remember { mutableStateOf<String?>(null) }
    var showKonfirmasi by remember { mutableStateOf(false) }
    var modeSimpan by remember { mutableStateOf("") }
    var showEditDialog by remember { mutableStateOf(false) }
    var showHapusDialog by remember { mutableStateOf(false) }

    val ringkasan: RingkasanPeriode = remember(periodeSaatIni, dataRefreshTrigger, isIndonesian) {
        var lunasCount = 0
        var belumLunasCount = 0
        var belumDicatatCount = 0
        var totalPendapatan = 0

        val daftarLunas = mutableListOf<String>()
        val daftarBelumLunas = mutableListOf<String>()
        val daftarBelumDicatat = mutableListOf<String>()

        pelangganList.forEach { p ->
            val tagihan = dataManager.getTagihanByPelangganDanPeriode(p.id, periodeSaatIni)
            if (tagihan != null && tagihan.status == "lunas") {
                lunasCount++
                totalPendapatan += tagihan.total
                daftarLunas.add("✅ ${p.nama} - ${dataManager.formatRupiah(tagihan.total)}")
            } else if (tagihan != null) {
                belumLunasCount++
                daftarBelumLunas.add("⚠️ ${p.nama} - ${dataManager.formatRupiah(tagihan.total)}")
            } else {
                belumDicatatCount++
                daftarBelumDicatat.add("➖ ${p.nama}")
            }
        }
        RingkasanPeriode(
            lunasCount = lunasCount,
            belumLunasCount = belumLunasCount,
            belumDicatatCount = belumDicatatCount,
            totalPendapatan = totalPendapatan,
            daftarLunas = daftarLunas,
            daftarBelumLunas = daftarBelumLunas,
            daftarBelumDicatat = daftarBelumDicatat
        )
    }

    val formattedPeriode = getBulanTahun(context, periodeSaatIni)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FBFE))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.ms_title),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1B4F72),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        MeterPeriodCard(
            periodeSaatIni = periodeSaatIni,
            isIndonesian = isIndonesian,
            onClick = { showPeriodPicker = true }
        )

        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FB)),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.ms_summary_title, formattedPeriode),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B4F72),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(stringResource(R.string.ms_paid_count, ringkasan.lunasCount), fontSize = 13.sp, color = Color(0xFF27AE60))
                Text(stringResource(R.string.ms_unpaid_count, ringkasan.belumLunasCount), fontSize = 13.sp, color = Color(0xFFE67E22))
                Text(stringResource(R.string.ms_unrecorded_count, ringkasan.belumDicatatCount), fontSize = 13.sp, color = Color(0xFF95A5A6))

                Text(
                    text = stringResource(R.string.ms_total_revenue, dataManager.formatRupiah(ringkasan.totalPendapatan)),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C3E50),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Button(
            onClick = {
                if (isLocked) {
                    Toast.makeText(context, context.getString(R.string.ms_toast_share_locked), Toast.LENGTH_LONG).show()
                    return@Button
                }
                val pamsName = context.getSharedPreferences("pamsimas_prefs", Context.MODE_PRIVATE)
                    .getString("PAMS_NAME", "PAMSIMAS") ?: "PAMSIMAS"

                var waText = context.getString(R.string.ms_wa_report_header, formattedPeriode) + "\n"
                waText += "🏞️ $pamsName\n\n"
                waText += "━━━━━━━━━━━━━━━━━━━━\n"
                waText += context.getString(R.string.ms_wa_paid_line, ringkasan.lunasCount) + "\n"
                waText += context.getString(R.string.ms_wa_unpaid_line, ringkasan.belumLunasCount) + "\n"
                waText += context.getString(R.string.ms_wa_unrecorded_line, ringkasan.belumDicatatCount) + "\n"
                waText += context.getString(R.string.ms_wa_revenue_line, dataManager.formatRupiah(ringkasan.totalPendapatan)) + "\n"
                waText += "━━━━━━━━━━━━━━━━━━━━\n\n"

                if (ringkasan.daftarLunas.isNotEmpty()) {
                    waText += context.getString(R.string.ms_wa_paid_list_header) + "\n" + ringkasan.daftarLunas.joinToString("\n") + "\n\n"
                }
                if (ringkasan.daftarBelumLunas.isNotEmpty()) {
                    waText += context.getString(R.string.ms_wa_unpaid_list_header) + "\n" + ringkasan.daftarBelumLunas.joinToString("\n") + "\n\n"
                }
                if (ringkasan.daftarBelumDicatat.isNotEmpty()) {
                    waText += context.getString(R.string.ms_wa_unrecorded_list_header) + "\n" + ringkasan.daftarBelumDicatat.joinToString("\n") + "\n\n"
                }

                waText += context.getString(R.string.ms_wa_footer)

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, waText)
                }
                context.startActivity(Intent.createChooser(intent, context.getString(R.string.ms_share_chooser_title)))
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isLocked) Color(0xFFBDC3C7) else Color(0xFF25D366)
            ),
            shape = RoundedCornerShape(8.dp),
            enabled = !isLocked
        ) {
            Text(
                text = if (isLocked) stringResource(R.string.ms_btn_share_wa_locked) else stringResource(R.string.ms_btn_share_wa),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        MeterPelangganCard(
            pelanggan = selectedPelanggan,
            isIndonesian = isIndonesian,
            onClick = { showPilihDialog = true },
            onClear = {
                selectedPelanggan = null
                meterBaru = ""
                fotoPath = null
            }
        )

        val pelangganAktif = selectedPelanggan

        if (pelangganAktif != null) {
            val tagihanExisting = dataManager.getTagihanByPelangganDanPeriode(
                pelangganAktif.id, periodeSaatIni
            )

            if (tagihanExisting != null) {
                MeterExistingBillSection(
                    tagihan = tagihanExisting,
                    pelanggan = pelangganAktif,
                    dataManager = dataManager,
                    isIndonesian = isIndonesian,
                    isLocked = isLocked,
                    onEdit = { showEditDialog = true },
                    onHapus = { showHapusDialog = true }
                )
            } else {
                MeterNewBillSection(
                    pelanggan = pelangganAktif,
                    periode = periodeSaatIni,
                    meterBaru = meterBaru,
                    onMeterBaruChange = { meterBaru = it },
                    dataManager = dataManager,
                    isIndonesian = isIndonesian,
                    onSimpanHutang = {
                        modeSimpan = "hutang"
                        showKonfirmasi = true
                    },
                    onSimpanLunas = {
                        modeSimpan = "lunas"
                        showKonfirmasi = true
                    },
                    fotoPath = fotoPath,
                    onFotoPathChange = { newPath -> fotoPath = newPath }
                )
            }
        } else {
            Spacer(modifier = Modifier.height(8.dp))
            MeterEmptyState(
                dataManager = dataManager,
                periodeSaatIni = periodeSaatIni,
                isIndonesian = isIndonesian,
                onPilihPelanggan = { pelanggan ->
                    selectedPelanggan = pelanggan
                    meterBaru = ""
                    fotoPath = null
                }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showPilihDialog) {
        MeterPelangganPicker(
            pelangganList = pelangganList,
            dataManager = dataManager,
            periodeSaatIni = periodeSaatIni,
            isIndonesian = isIndonesian,
            onDismiss = { showPilihDialog = false },
            onPilih = { pelanggan ->
                selectedPelanggan = pelanggan
                meterBaru = ""
                fotoPath = null
                showPilihDialog = false
            }
        )
    }

    val pelangganForDialog = selectedPelanggan
    if (showKonfirmasi && pelangganForDialog != null && meterBaru.isNotBlank()) {
        MeterKonfirmasiDialog(
            pelanggan = pelangganForDialog,
            meterBaru = meterBaru,
            fotoPath = fotoPath,
            modeSimpan = modeSimpan,
            dataManager = dataManager,
            periodeSaatIni = periodeSaatIni,
            isIndonesian = isIndonesian,
            onDismiss = { showKonfirmasi = false },
            onSaved = {
                dataRefreshTrigger++
                val newTagihan = dataManager.getTagihanByPelangganDanPeriode(pelangganForDialog.id, periodeSaatIni)
                if (modeSimpan == "lunas" && newTagihan != null) {
                    if (isLocked) {
                        Toast.makeText(context, context.getString(R.string.ms_toast_print_locked), Toast.LENGTH_LONG).show()
                    } else {
                        lastPrintedTagihan = newTagihan
                        showPrintDialog = true
                    }
                }
                showKonfirmasi = false
                selectedPelanggan = null
                meterBaru = ""
                fotoPath = null
            }
        )
    }

    if (showEditDialog) {
        val pelangganForEdit = selectedPelanggan
        if (pelangganForEdit != null) {
            val tagihan = dataManager.getTagihanByPelangganDanPeriode(pelangganForEdit.id, periodeSaatIni)
            if (tagihan != null) {
                MeterEditDialog(
                    tagihan = tagihan,
                    pelanggan = pelangganForEdit,
                    dataManager = dataManager,
                    isIndonesian = isIndonesian,
                    onDismiss = { showEditDialog = false },
                    onSaved = {
                        dataRefreshTrigger++
                        showEditDialog = false
                    }
                )
            }
        }
    }

    if (showHapusDialog) {
        val pelangganForHapus = selectedPelanggan
        if (pelangganForHapus != null) {
            val tagihan = dataManager.getTagihanByPelangganDanPeriode(pelangganForHapus.id, periodeSaatIni)
            if (tagihan != null) {
                MeterHapusDialog(
                    tagihan = tagihan,
                    pelanggan = pelangganForHapus,
                    dataManager = dataManager,
                    isIndonesian = isIndonesian,
                    onDismiss = { showHapusDialog = false },
                    onDeleted = {
                        dataRefreshTrigger++
                        showHapusDialog = false
                        selectedPelanggan = null
                        fotoPath = null
                    }
                )
            }
        }
    }

    if (showPrintDialog && lastPrintedTagihan != null) {
        val tagihan = lastPrintedTagihan!!
        val pelanggan = dataManager.getPelangganById(tagihan.pelangganId)
        if (pelanggan != null) {
            val namaPamsimas = context.getSharedPreferences("pamsimas_prefs", Context.MODE_PRIVATE)
                .getString("PAMS_NAME", "PAMSIMAS") ?: "PAMSIMAS"

            PrintDialog(
                tagihan = tagihan,
                pelanggan = pelanggan,
                namaPamsimas = namaPamsimas,
                onDismiss = { showPrintDialog = false },
                onShared = { showPrintDialog = false }
            )
        }
    }

    if (showPeriodPicker) {
        PeriodPickerDialog(
            currentPeriode = periodeSaatIni,
            onDismiss = { showPeriodPicker = false },
            onPeriodeSelected = { newPeriode: String ->
                periodeSaatIni = newPeriode
                selectedPelanggan = null
                meterBaru = ""
                fotoPath = null
                showPeriodPicker = false
            }
        )
    }
}

private fun getBulanList(context: Context): List<String> = listOf(
    context.getString(R.string.ms_month_1), context.getString(R.string.ms_month_2),
    context.getString(R.string.ms_month_3), context.getString(R.string.ms_month_4),
    context.getString(R.string.ms_month_5), context.getString(R.string.ms_month_6),
    context.getString(R.string.ms_month_7), context.getString(R.string.ms_month_8),
    context.getString(R.string.ms_month_9), context.getString(R.string.ms_month_10),
    context.getString(R.string.ms_month_11), context.getString(R.string.ms_month_12)
)

fun getBulanTahun(context: Context, periode: String): String {
    val parts = periode.split("-")
    if (parts.size == 2) {
        val year = parts[0]
        val month = parts[1].toIntOrNull() ?: 1
        val bulanList = getBulanList(context)
        return "${bulanList.getOrNull(month - 1) ?: context.getString(R.string.ms_month_fallback)} $year"
    }
    return periode
}

fun getBulanTahun(periode: String): String {
    val parts = periode.split("-")
    if (parts.size == 2) {
        val year = parts[0]
        val month = parts[1].toIntOrNull() ?: 1
        val isIndonesian = Locale.getDefault().language == "in" || Locale.getDefault().language == "id"
        val bulanList = if (isIndonesian) {
            listOf(
                "Januari", "Februari", "Maret", "April", "Mei", "Juni",
                "Juli", "Agustus", "September", "Oktober", "November", "Desember"
            )
        } else {
            listOf(
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
            )
        }
        val fallback = if (isIndonesian) "Bulan" else "Month"
        return "${bulanList.getOrNull(month - 1) ?: fallback} $year"
    }
    return periode
}

@Composable
fun PeriodPickerDialog(
    currentPeriode: String,
    onDismiss: () -> Unit,
    onPeriodeSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val calendar = java.util.Calendar.getInstance()
    val parts = currentPeriode.split("-")
    val currentYear = parts.getOrNull(0)?.toIntOrNull() ?: calendar.get(java.util.Calendar.YEAR)
    val currentMonth = parts.getOrNull(1)?.toIntOrNull()?.minus(1) ?: calendar.get(java.util.Calendar.MONTH)

    var selectedYear by remember { mutableStateOf(currentYear) }
    var selectedMonth by remember { mutableStateOf(currentMonth) }

    val bulanList = remember(context) { getBulanList(context) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.pp_title),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B4F72)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.pp_close_desc),
                            tint = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.pp_active_period, bulanList[currentMonth], currentYear),
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Text(
                    text = stringResource(R.string.pp_year_label),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C3E50),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { if (selectedYear > 2020) selectedYear-- },
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("◀", fontSize = 14.sp)
                    }
                    Text(
                        text = selectedYear.toString(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B4F72),
                        modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(
                        onClick = { if (selectedYear < 2099) selectedYear++ },
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("▶", fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.pp_month_label),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C3E50),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                val rows = listOf(
                    bulanList.subList(0, 3),
                    bulanList.subList(3, 6),
                    bulanList.subList(6, 9),
                    bulanList.subList(9, 12)
                )

                rows.forEach { rowBulan ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowBulan.forEach { bulan ->
                            val monthIndex = bulanList.indexOf(bulan)
                            val isSelected = selectedMonth == monthIndex

                            Button(
                                onClick = { selectedMonth = monthIndex },
                                modifier = Modifier.weight(1f).height(40.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) Color(0xFF3498DB) else Color(0xFFEBF5FF)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(text = bulan.take(3), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color(0xFF1B4F72))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val newPeriode = String.format("%04d-%02d", selectedYear, selectedMonth + 1)
                        onPeriodeSelected(newPeriode)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27AE60))
                ) {
                    Text(text = stringResource(R.string.pp_use_period), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
