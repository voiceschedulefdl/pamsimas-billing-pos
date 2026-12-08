package com.example.fdl.pamsimasbilling.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import com.example.fdl.pamsimasbilling.R
import com.example.fdl.pamsimasbilling.data.DataManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LaporanScreen() {
    val context = LocalContext.current
    val dataManager = remember { DataManager(context) }
    val isIndonesian = remember {
        val lang = Locale.getDefault().language.lowercase(Locale.ROOT)
        lang == "in" || lang == "id"
    }

    var refreshTrigger by remember { mutableStateOf(0) }

    val isTrialActive = remember(refreshTrigger) { dataManager.isTrialActive() }
    val isActivated = remember(refreshTrigger) { dataManager.isActivated() }
    val isLocked = !isTrialActive && !isActivated

    val periodeSaatIniReal = remember {
        SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
    }

    // ==========================================
    // 1. DATA AKUMULASI (SALDO KAS TOTAL)
    // ==========================================
    val saldoAwal = remember(refreshTrigger) { dataManager.getSaldoAwal() }

    val semuaTagihan = remember(refreshTrigger) { dataManager.getTagihanList() }
    val totalPemasukanSemua = remember(semuaTagihan) {
        semuaTagihan.filter { it.status == "lunas" }.sumOf { it.total }
    }

    val semuaPengeluaran = remember(refreshTrigger) { dataManager.getPengeluaranList() }
    val totalPengeluaranSemua = remember(semuaPengeluaran) {
        semuaPengeluaran.sumOf { it.nominal }
    }

    val saldoAkhir = saldoAwal + totalPemasukanSemua - totalPengeluaranSemua

    // ==========================================
    // 2. DATA PER PERIODE (RINGKASAN BULAN INI - OTOMATIS)
    // ==========================================
    val tagihanBulanIni = remember(semuaTagihan, periodeSaatIniReal) {
        semuaTagihan.filter { it.periode == periodeSaatIniReal }
    }

    val lunasBulanIni = tagihanBulanIni.filter { it.status == "lunas" }
    val belumLunasBulanIni = tagihanBulanIni.filter { it.status != "lunas" }
    val pemasukanBulanIni = lunasBulanIni.sumOf { it.total }

    val parts = periodeSaatIniReal.split("-")
    val targetMonthYear = "${parts[1]}/${parts[0]}"
    val pengeluaranBulanIniList = remember(semuaPengeluaran, periodeSaatIniReal) {
        semuaPengeluaran.filter { it.tanggal.contains(targetMonthYear) }
    }
    val pengeluaranBulanIni = pengeluaranBulanIniList.sumOf { it.nominal }

    val activePelanggan = remember(refreshTrigger) {
        dataManager.getPelangganList().filter { it.status == "aktif" }
    }
    val belumDicatatCount = activePelanggan.size - tagihanBulanIni.size

    // ==========================================
    // 3. DATA TUNGGAKAN (GROUPED BY PERIODE)
    // ==========================================
    val semuaHutang = remember(semuaTagihan) {
        semuaTagihan.filter { it.status != "lunas" }
    }
    val hutangGroupedByPeriode = remember(semuaHutang) {
        semuaHutang.groupBy { it.periode }
            .toSortedMap(compareByDescending { it })
    }

    // ==========================================
    // 4. PENGELUARAN (GROUPED BY PERIODE)
    // ==========================================
    val pengeluaranGroupedByPeriode = remember(semuaPengeluaran) {
        semuaPengeluaran.groupBy { pengeluaran ->
            val dateParts = pengeluaran.tanggal.split("/")
            if (dateParts.size >= 3) {
                val bulan = dateParts[1]
                val tahun = dateParts[2].split(" ")[0]
                "$bulan/$tahun"
            } else {
                "Unknown"
            }
        }.toSortedMap(compareByDescending { it })
    }

    val catOperational = if (isIndonesian) {
        stringResource(R.string.lap_cat_operational_id)
    } else {
        stringResource(R.string.lap_cat_operational_en)
    }
    val catOther = if (isIndonesian) {
        stringResource(R.string.lap_cat_other_id)
    } else {
        stringResource(R.string.lap_cat_other_en)
    }
    val kategoriPilihan = remember(catOperational, catOther) {
        listOf(catOperational, catOther)
    }

    // State untuk Dialog
    var showSaldoDialog by remember { mutableStateOf(false) }
    var inputSaldoAwalStr by remember { mutableStateOf(saldoAwal.toString()) }

    var showPengeluaranDialog by remember { mutableStateOf(false) }
    var inputNominalPengeluaran by remember { mutableStateOf("") }
    var inputKategoriPengeluaran by remember(catOperational) { mutableStateOf(catOperational) }
    var inputKeteranganPengeluaran by remember { mutableStateOf("") }

    var showEditPengeluaranDialog by remember { mutableStateOf(false) }
    var editPengeluaranItem by remember { mutableStateOf<DataManager.Pengeluaran?>(null) }
    var editNominal by remember { mutableStateOf("") }
    var editKategori by remember(catOperational) { mutableStateOf(catOperational) }
    var editKeterangan by remember { mutableStateOf("") }

    // String terlokalisasi
    val screenTitle = if (isIndonesian) stringResource(R.string.lap_title_id) else stringResource(R.string.lap_title_en)
    val exportBtnText = if (isIndonesian) stringResource(R.string.lap_btn_export_id) else stringResource(R.string.lap_btn_export_en)
    val exportLockedBtnText = if (isIndonesian) stringResource(R.string.lap_btn_export_locked_id) else stringResource(R.string.lap_btn_export_locked_en)
    val exportChooserTitle = if (isIndonesian) stringResource(R.string.lap_export_chooser_id) else stringResource(R.string.lap_export_chooser_en)
    val toastExportLocked = if (isIndonesian) stringResource(R.string.lap_toast_export_locked_id) else stringResource(R.string.lap_toast_export_locked_en)

    val accCashTitle = if (isIndonesian) stringResource(R.string.lap_acc_cash_title_id) else stringResource(R.string.lap_acc_cash_title_en)
    val openingBalanceLabel = if (isIndonesian) stringResource(R.string.lap_opening_balance_id) else stringResource(R.string.lap_opening_balance_en)
    val totalInLabel = if (isIndonesian) stringResource(R.string.lap_total_in_id) else stringResource(R.string.lap_total_in_en)
    val totalOutLabel = if (isIndonesian) stringResource(R.string.lap_total_out_id) else stringResource(R.string.lap_total_out_en)
    val setOpeningBtnText = if (isIndonesian) stringResource(R.string.lap_btn_set_opening_id) else stringResource(R.string.lap_btn_set_opening_en)

    val monthlySummaryPrefix = if (isIndonesian) stringResource(R.string.lap_monthly_summary_prefix_id) else stringResource(R.string.lap_monthly_summary_prefix_en)
    val incomeLabel = if (isIndonesian) stringResource(R.string.lap_income_id) else stringResource(R.string.lap_income_en)
    val expenseLabel = if (isIndonesian) stringResource(R.string.lap_expense_id) else stringResource(R.string.lap_expense_en)

    val arrearsTitle = if (isIndonesian) stringResource(R.string.lap_arrears_title_id) else stringResource(R.string.lap_arrears_title_en)
    val unknownCustomerText = if (isIndonesian) stringResource(R.string.lap_unknown_customer_id) else stringResource(R.string.lap_unknown_customer_en)

    val expenseHistoryTitle = if (isIndonesian) stringResource(R.string.lap_expense_history_title_id) else stringResource(R.string.lap_expense_history_title_en)
    val forMonthPrefix = if (isIndonesian) stringResource(R.string.lap_for_month_prefix_id) else stringResource(R.string.lap_for_month_prefix_en)
    val editExpenseDesc = if (isIndonesian) stringResource(R.string.lap_desc_edit_expense_id) else stringResource(R.string.lap_desc_edit_expense_en)
    val deleteExpenseDesc = if (isIndonesian) stringResource(R.string.lap_desc_delete_expense_id) else stringResource(R.string.lap_desc_delete_expense_en)
    val totalExpenseRowLabel = if (isIndonesian) stringResource(R.string.lap_total_expense_row_id) else stringResource(R.string.lap_total_expense_row_en)
    val noExpenseText = if (isIndonesian) stringResource(R.string.lap_no_expense_id) else stringResource(R.string.lap_no_expense_en)

    val addExpenseBtnText = if (isIndonesian) stringResource(R.string.lap_btn_add_expense_id) else stringResource(R.string.lap_btn_add_expense_en)
    val addExpenseLockedBtnText = if (isIndonesian) stringResource(R.string.lap_btn_add_expense_locked_id) else stringResource(R.string.lap_btn_add_expense_locked_en)

    val toastEditLocked = if (isIndonesian) stringResource(R.string.lap_toast_edit_locked_id) else stringResource(R.string.lap_toast_edit_locked_en)
    val toastDeleteLocked = if (isIndonesian) stringResource(R.string.lap_toast_delete_locked_id) else stringResource(R.string.lap_toast_delete_locked_en)
    val toastExpenseDeleted = if (isIndonesian) stringResource(R.string.lap_toast_expense_deleted_id) else stringResource(R.string.lap_toast_expense_deleted_en)
    val toastAddLocked = if (isIndonesian) stringResource(R.string.lap_toast_add_locked_id) else stringResource(R.string.lap_toast_add_locked_en)

    val saldoDialogTitle = if (isIndonesian) stringResource(R.string.lap_saldo_dialog_title_id) else stringResource(R.string.lap_saldo_dialog_title_en)
    val saldoDialogHint = if (isIndonesian) stringResource(R.string.lap_saldo_dialog_hint_id) else stringResource(R.string.lap_saldo_dialog_hint_en)
    val saldoFieldLabel = if (isIndonesian) stringResource(R.string.lap_saldo_field_label_id) else stringResource(R.string.lap_saldo_field_label_en)
    val toastSaldoSaved = if (isIndonesian) stringResource(R.string.lap_toast_saldo_saved_id) else stringResource(R.string.lap_toast_saldo_saved_en)

    val addExpDialogTitle = if (isIndonesian) stringResource(R.string.lap_add_exp_title_id) else stringResource(R.string.lap_add_exp_title_en)
    val editExpDialogTitle = if (isIndonesian) stringResource(R.string.lap_edit_exp_title_id) else stringResource(R.string.lap_edit_exp_title_en)
    val expCatLabel = if (isIndonesian) stringResource(R.string.lap_exp_cat_label_id) else stringResource(R.string.lap_exp_cat_label_en)
    val expChipOp = if (isIndonesian) stringResource(R.string.lap_exp_chip_op_id) else stringResource(R.string.lap_exp_chip_op_en)
    val expChipOther = if (isIndonesian) stringResource(R.string.lap_exp_chip_other_id) else stringResource(R.string.lap_exp_chip_other_en)
    val expNominalLabel = if (isIndonesian) stringResource(R.string.lap_exp_nominal_label_id) else stringResource(R.string.lap_exp_nominal_label_en)
    val expNotesLabel = if (isIndonesian) stringResource(R.string.lap_exp_notes_label_id) else stringResource(R.string.lap_exp_notes_label_en)
    val toastInvalidNominal = if (isIndonesian) stringResource(R.string.lap_toast_invalid_nominal_id) else stringResource(R.string.lap_toast_invalid_nominal_en)
    val toastNotesRequired = if (isIndonesian) stringResource(R.string.lap_toast_notes_required_id) else stringResource(R.string.lap_toast_notes_required_en)
    val toastExpAdded = if (isIndonesian) stringResource(R.string.lap_toast_exp_added_id) else stringResource(R.string.lap_toast_exp_added_en)
    val toastExpUpdated = if (isIndonesian) stringResource(R.string.lap_toast_exp_updated_id) else stringResource(R.string.lap_toast_exp_updated_en)
    val saveBtnText = if (isIndonesian) stringResource(R.string.lap_btn_save_id) else stringResource(R.string.lap_btn_save_en)
    val saveChangesBtnText = if (isIndonesian) stringResource(R.string.lap_btn_save_changes_id) else stringResource(R.string.lap_btn_save_changes_en)
    val cancelBtnText = if (isIndonesian) stringResource(R.string.lap_btn_cancel_id) else stringResource(R.string.lap_btn_cancel_en)

    fun formatMonthYear(periode: String): String {
        val p = periode.split("-")
        if (p.size == 2) {
            val monthNum = p[1].toIntOrNull() ?: 0
            val monthName = getMonthName(context, monthNum, isIndonesian)
            return "$monthName ${p[0]}"
        }
        return periode
    }

    fun formatMonthYearFromDate(tanggal: String): String {
        val dateParts = tanggal.split("/")
        if (dateParts.size >= 3) {
            val bulan = dateParts[1].toIntOrNull() ?: 0
            val tahun = dateParts[2].split(" ")[0]
            val monthName = getMonthName(context, bulan, isIndonesian)
            return "$monthName $tahun"
        }
        return if (isIndonesian) {
            context.getString(R.string.lap_invalid_date_id)
        } else {
            context.getString(R.string.lap_invalid_date_en)
        }
    }

    fun generateLaporanText(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val defaultPamsName = if (isIndonesian) {
            context.getString(R.string.lap_default_pams_name_id)
        } else {
            context.getString(R.string.lap_default_pams_name_en)
        }
        val namaPamsimas = context.getSharedPreferences("pamsimas_prefs", Context.MODE_PRIVATE)
            .getString("PAMS_NAME", defaultPamsName) ?: defaultPamsName

        fun centerText(text: String): String {
            val padding = (26 - text.length) / 2
            val leftSpaces = " ".repeat(maxOf(0, padding))
            return "$leftSpaces$text"
        }

        fun formatRow(label: String, value: String): String {
            val paddedLabel = label.padEnd(13)
            return "$paddedLabel: $value"
        }

        val paidCountStr = if (isIndonesian) {
            context.getString(R.string.lap_customer_count_format_id, lunasBulanIni.size)
        } else {
            context.getString(R.string.lap_customer_count_format_en, lunasBulanIni.size)
        }
        val unpaidCountStr = if (isIndonesian) {
            context.getString(R.string.lap_customer_count_format_id, belumLunasBulanIni.size)
        } else {
            context.getString(R.string.lap_customer_count_format_en, belumLunasBulanIni.size)
        }

        val reportHeader = if (isIndonesian) context.getString(R.string.lap_exp_header_id) else context.getString(R.string.lap_exp_header_en)
        val expPeriodLbl = if (isIndonesian) context.getString(R.string.lap_exp_period_id) else context.getString(R.string.lap_exp_period_en)
        val expPrintDateLbl = if (isIndonesian) context.getString(R.string.lap_exp_print_date_id) else context.getString(R.string.lap_exp_print_date_en)
        val expAccSection = if (isIndonesian) context.getString(R.string.lap_exp_acc_section_id) else context.getString(R.string.lap_exp_acc_section_en)
        val expOpeningLbl = if (isIndonesian) context.getString(R.string.lap_exp_opening_id) else context.getString(R.string.lap_exp_opening_en)
        val expTotalInLbl = if (isIndonesian) context.getString(R.string.lap_exp_total_in_id) else context.getString(R.string.lap_exp_total_in_en)
        val expTotalOutLbl = if (isIndonesian) context.getString(R.string.lap_exp_total_out_id) else context.getString(R.string.lap_exp_total_out_en)
        val expFinalBalLbl = if (isIndonesian) context.getString(R.string.lap_exp_final_bal_id) else context.getString(R.string.lap_exp_final_bal_en)
        val expMonthlySection = if (isIndonesian) context.getString(R.string.lap_exp_monthly_section_id) else context.getString(R.string.lap_exp_monthly_section_en)
        val expIncomeLbl = if (isIndonesian) context.getString(R.string.lap_exp_income_id) else context.getString(R.string.lap_exp_income_en)
        val expExpenseLbl = if (isIndonesian) context.getString(R.string.lap_exp_expense_id) else stringResourceSafe(context, R.string.lap_exp_expense_en)
        val expPaidLbl = if (isIndonesian) context.getString(R.string.lap_exp_paid_id) else context.getString(R.string.lap_exp_paid_en)
        val expUnpaidLbl = if (isIndonesian) context.getString(R.string.lap_exp_unpaid_id) else context.getString(R.string.lap_exp_unpaid_en)

        val sb = StringBuilder()
        val garisTebal = "=========================="

        sb.appendLine(garisTebal)
        sb.appendLine(centerText(reportHeader))
        sb.appendLine(centerText(namaPamsimas))
        sb.appendLine(garisTebal)

        sb.appendLine("$expPeriodLbl: ${formatMonthYear(periodeSaatIniReal)}")
        sb.appendLine("$expPrintDateLbl: ${sdf.format(Date())}")
        sb.appendLine(garisTebal)

        sb.appendLine(centerText(expAccSection))
        sb.appendLine(garisTebal)
        sb.appendLine(formatRow(expOpeningLbl, dataManager.formatRupiah(saldoAwal)))
        sb.appendLine(formatRow(expTotalInLbl, dataManager.formatRupiah(totalPemasukanSemua)))
        sb.appendLine(formatRow(expTotalOutLbl, dataManager.formatRupiah(totalPengeluaranSemua)))
        sb.appendLine(formatRow(expFinalBalLbl, dataManager.formatRupiah(saldoAkhir)))
        sb.appendLine(garisTebal)

        sb.appendLine(centerText(expMonthlySection))
        sb.appendLine(garisTebal)
        sb.appendLine(formatRow(expIncomeLbl, dataManager.formatRupiah(pemasukanBulanIni)))
        sb.appendLine(formatRow(expExpenseLbl, dataManager.formatRupiah(pengeluaranBulanIni)))
        sb.appendLine(formatRow(expPaidLbl, paidCountStr))
        sb.appendLine(formatRow(expUnpaidLbl, unpaidCountStr))
        sb.appendLine(garisTebal)

        return sb.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FBFE))
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = screenTitle,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B4F72)
            )

            Button(
                onClick = {
                    if (isLocked) {
                        Toast.makeText(context, toastExportLocked, Toast.LENGTH_LONG).show()
                        return@Button
                    }
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, generateLaporanText())
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(sendIntent, exportChooserTitle))
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLocked) Color(0xFFBDC3C7) else Color(0xFF27AE60)
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                enabled = !isLocked
            ) {
                Text(
                    text = if (isLocked) exportLockedBtnText else exportBtnText,
                    fontSize = 12.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Card Besar: Saldo Akhir Kas (Akumulasi)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B4F72)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(text = accCashTitle, fontSize = 12.sp, color = Color(0xFFAED6F1), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))

                        val warnaSaldo = if (saldoAkhir < 0) Color(0xFFFF6B6B) else Color.White

                        Text(text = dataManager.formatRupiah(saldoAkhir), fontSize = 28.sp, color = warnaSaldo, fontWeight = FontWeight.Bold)

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFF2E86C1))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = openingBalanceLabel, fontSize = 11.sp, color = Color(0xFFAED6F1))
                                Text(text = dataManager.formatRupiah(saldoAwal), fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = totalInLabel, fontSize = 11.sp, color = Color(0xFF7DCEA0))
                                Text(text = dataManager.formatRupiah(totalPemasukanSemua), fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = totalOutLabel, fontSize = 11.sp, color = Color(0xFFF1948A))
                                Text(text = dataManager.formatRupiah(totalPengeluaranSemua), fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                inputSaldoAwalStr = saldoAwal.toString()
                                showSaldoDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E86C1)),
                            modifier = Modifier.fillMaxWidth().height(36.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = setOpeningBtnText, fontSize = 12.sp, color = Color.White)
                        }
                    }
                }
            }

            // 2. Card Kecil: Ringkasan Periode Ini (OTOMATIS BULAN SEKARANG)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FB)),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "$monthlySummaryPrefix (${formatMonthYear(periodeSaatIniReal)})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B4F72)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(text = incomeLabel, fontSize = 11.sp, color = Color(0xFF27AE60))
                                Text(text = dataManager.formatRupiah(pemasukanBulanIni), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF27AE60))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = expenseLabel, fontSize = 11.sp, color = Color(0xFFC0392B))
                                Text(text = dataManager.formatRupiah(pengeluaranBulanIni), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC0392B))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color(0xFFBDC3C7))
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (isIndonesian) {
                                context.getString(R.string.lap_paid_summary_format_id, lunasBulanIni.size)
                            } else {
                                context.getString(R.string.lap_paid_summary_format_en, lunasBulanIni.size)
                            },
                            fontSize = 12.sp,
                            color = Color(0xFF27AE60),
                            fontWeight = FontWeight.Bold
                        )

                        if (belumLunasBulanIni.isNotEmpty()) {
                            Text(
                                text = if (isIndonesian) {
                                    context.getString(R.string.lap_unpaid_summary_format_id, belumLunasBulanIni.size)
                                } else {
                                    context.getString(R.string.lap_unpaid_summary_format_en, belumLunasBulanIni.size)
                                },
                                fontSize = 12.sp,
                                color = Color(0xFFE67E22),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (belumDicatatCount > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isIndonesian) {
                                    context.getString(R.string.lap_unrecorded_summary_format_id, belumDicatatCount)
                                } else {
                                    context.getString(R.string.lap_unrecorded_summary_format_en, belumDicatatCount)
                                },
                                fontSize = 12.sp,
                                color = Color(0xFF95A5A6),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 3. Card Daftar Tunggakan Per Periode
            if (hutangGroupedByPeriode.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = arrearsTitle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            hutangGroupedByPeriode.forEach { (periode, listHutang) ->
                                Text(
                                    text = "📅 ${formatMonthYear(periode)}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B4F72),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                listHutang.forEach { hutang ->
                                    val pelanggan = dataManager.getPelangganById(hutang.pelangganId)
                                    val sisaHutang = hutang.total - hutang.jumlahDibayar
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, bottom = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "❌ ${pelanggan?.nama ?: unknownCustomerText}",
                                            fontSize = 12.sp,
                                            color = Color(0xFF5D6D7E)
                                        )
                                        Text(
                                            text = dataManager.formatRupiah(sisaHutang),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFC0392B)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = Color(0xFFE65100).copy(alpha = 0.3f))
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }

            // 4. Card Riwayat Pengeluaran (Semua Periode)
            if (pengeluaranGroupedByPeriode.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = expenseHistoryTitle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B4F72)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            pengeluaranGroupedByPeriode.forEach { (periodeKey, listPengeluaran) ->
                                val periodeParts = periodeKey.split("/")
                                val periodeDisplay = if (periodeParts.size == 2) {
                                    val monthNum = periodeParts[0].toIntOrNull() ?: 0
                                    val monthName = getMonthName(context, monthNum, isIndonesian)
                                    "$monthName ${periodeParts[1]}"
                                } else {
                                    periodeKey
                                }

                                Text(
                                    text = "📅 $periodeDisplay",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B4F72),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                var totalPerBulan = 0
                                listPengeluaran.forEach { pengeluaran ->
                                    totalPerBulan += pengeluaran.nominal

                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = pengeluaran.kategori,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF2C3E50)
                                            )
                                            if (pengeluaran.keterangan.isNotBlank()) {
                                                Text(
                                                    text = pengeluaran.keterangan,
                                                    fontSize = 10.sp,
                                                    color = Color(0xFF7F8C8D)
                                                )
                                            }
                                            Text(
                                                text = "📅 $forMonthPrefix ${formatMonthYearFromDate(pengeluaran.tanggal)}",
                                                fontSize = 10.sp,
                                                color = Color(0xFF3498DB),
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                if (isLocked) {
                                                    Toast.makeText(context, toastEditLocked, Toast.LENGTH_SHORT).show()
                                                    return@IconButton
                                                }
                                                editPengeluaranItem = pengeluaran
                                                editNominal = pengeluaran.nominal.toString()
                                                editKategori = pengeluaran.kategori
                                                editKeterangan = pengeluaran.keterangan
                                                showEditPengeluaranDialog = true
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = editExpenseDesc,
                                                tint = Color(0xFF3498DB),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                if (isLocked) {
                                                    Toast.makeText(context, toastDeleteLocked, Toast.LENGTH_SHORT).show()
                                                    return@IconButton
                                                }
                                                dataManager.deletePengeluaran(pengeluaran.id)
                                                refreshTrigger++
                                                Toast.makeText(context, toastExpenseDeleted, Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = deleteExpenseDesc,
                                                tint = Color(0xFFE74C3C),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Text(
                                            text = "- ${dataManager.formatRupiah(pengeluaran.nominal)}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFC0392B),
                                            modifier = Modifier.padding(start = 8.dp)
                                        )
                                    }
                                }

                                HorizontalDivider(color = Color(0xFFBDC3C7), modifier = Modifier.padding(vertical = 6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = totalExpenseRowLabel,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B4F72)
                                    )
                                    Text(
                                        text = dataManager.formatRupiah(totalPerBulan),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE74C3C)
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = Color(0xFF1B4F72).copy(alpha = 0.2f))
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            } else {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = noExpenseText, fontSize = 13.sp, color = Color.Gray)
                        }
                    }
                }
            }

            // 5. Tombol Tambah Pengeluaran
            item {
                Button(
                    onClick = {
                        if (isLocked) {
                            Toast.makeText(context, toastAddLocked, Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        inputNominalPengeluaran = ""
                        inputKeteranganPengeluaran = ""
                        inputKategoriPengeluaran = catOperational
                        showPengeluaranDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLocked) Color(0xFFBDC3C7) else Color(0xFFC0392B)
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !isLocked
                ) {
                    Text(
                        text = if (isLocked) addExpenseLockedBtnText else addExpenseBtnText,
                        fontSize = 14.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }

    // ==========================================
    // DIALOG-DIALOG
    // ==========================================

    if (showSaldoDialog) {
        AlertDialog(
            onDismissRequest = { showSaldoDialog = false },
            title = { Text(text = saldoDialogTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column {
                    Text(text = saldoDialogHint, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 8.dp))
                    OutlinedTextField(
                        value = inputSaldoAwalStr,
                        onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) inputSaldoAwalStr = it },
                        label = { Text(saldoFieldLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nominal = inputSaldoAwalStr.toIntOrNull() ?: 0
                        dataManager.saveSaldoAwal(nominal)
                        showSaldoDialog = false
                        refreshTrigger++
                        Toast.makeText(context, toastSaldoSaved, Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4F72))
                ) { Text(saveBtnText, color = Color.White) }
            },
            dismissButton = { OutlinedButton(onClick = { showSaldoDialog = false }) { Text(cancelBtnText) } }
        )
    }

    if (showPengeluaranDialog) {
        AlertDialog(
            onDismissRequest = { showPengeluaranDialog = false },
            title = { Text(text = addExpDialogTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = expCatLabel, fontSize = 12.sp, color = Color.Gray)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        kategoriPilihan.forEach { kat ->
                            val isSelected = (inputKategoriPengeluaran == kat)
                            val chipLabel = if (kat == catOperational) expChipOp else expChipOther
                            Button(
                                onClick = { inputKategoriPengeluaran = kat },
                                modifier = Modifier.weight(1f).height(36.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) Color(0xFF1B4F72) else Color(0xFFEBF5FB)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(text = chipLabel, fontSize = 11.sp, color = if (isSelected) Color.White else Color(0xFF1B4F72), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = inputNominalPengeluaran,
                        onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) inputNominalPengeluaran = it },
                        label = { Text(expNominalLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = inputKeteranganPengeluaran,
                        onValueChange = { inputKeteranganPengeluaran = it },
                        label = { Text(expNotesLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nominal = inputNominalPengeluaran.toIntOrNull() ?: 0
                        if (nominal <= 0) {
                            Toast.makeText(context, toastInvalidNominal, Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (inputKeteranganPengeluaran.isBlank()) {
                            Toast.makeText(context, toastNotesRequired, Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val waktuSekarang = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

                        dataManager.addPengeluaran(
                            DataManager.Pengeluaran(
                                tanggal = waktuSekarang,
                                nominal = nominal,
                                kategori = inputKategoriPengeluaran,
                                keterangan = inputKeteranganPengeluaran
                            )
                        )

                        showPengeluaranDialog = false
                        refreshTrigger++
                        Toast.makeText(context, toastExpAdded, Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC0392B))
                ) { Text(saveBtnText, color = Color.White) }
            },
            dismissButton = { OutlinedButton(onClick = { showPengeluaranDialog = false }) { Text(cancelBtnText) } }
        )
    }

    if (showEditPengeluaranDialog && editPengeluaranItem != null) {
        AlertDialog(
            onDismissRequest = { showEditPengeluaranDialog = false },
            title = { Text(text = editExpDialogTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = expCatLabel, fontSize = 12.sp, color = Color.Gray)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        kategoriPilihan.forEach { kat ->
                            val isSelected = (editKategori == kat)
                            val chipLabel = if (kat == catOperational) expChipOp else expChipOther
                            Button(
                                onClick = { editKategori = kat },
                                modifier = Modifier.weight(1f).height(36.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) Color(0xFF1B4F72) else Color(0xFFEBF5FB)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(text = chipLabel, fontSize = 11.sp, color = if (isSelected) Color.White else Color(0xFF1B4F72), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = editNominal,
                        onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) editNominal = it },
                        label = { Text(expNominalLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = editKeterangan,
                        onValueChange = { editKeterangan = it },
                        label = { Text(expNotesLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nominal = editNominal.toIntOrNull() ?: 0
                        if (nominal <= 0) {
                            Toast.makeText(context, toastInvalidNominal, Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (editKeterangan.isBlank()) {
                            Toast.makeText(context, toastNotesRequired, Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val updated = editPengeluaranItem!!.copy(
                            nominal = nominal,
                            kategori = editKategori,
                            keterangan = editKeterangan
                        )
                        dataManager.updatePengeluaran(updated)

                        showEditPengeluaranDialog = false
                        editPengeluaranItem = null
                        refreshTrigger++
                        Toast.makeText(context, toastExpUpdated, Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3498DB))
                ) { Text(saveChangesBtnText, color = Color.White) }
            },
            dismissButton = { OutlinedButton(onClick = { showEditPengeluaranDialog = false }) { Text(cancelBtnText) } }
        )
    }
}

private fun stringResourceSafe(context: Context, resId: Int): String = context.getString(resId)

private fun getMonthName(context: Context, monthNum: Int, isIndonesian: Boolean): String {
    val resId = when (monthNum) {
        1 -> if (isIndonesian) R.string.lap_month_1_id else R.string.lap_month_1_en
        2 -> if (isIndonesian) R.string.lap_month_2_id else R.string.lap_month_2_en
        3 -> if (isIndonesian) R.string.lap_month_3_id else R.string.lap_month_3_en
        4 -> if (isIndonesian) R.string.lap_month_4_id else R.string.lap_month_4_en
        5 -> if (isIndonesian) R.string.lap_month_5_id else R.string.lap_month_5_en
        6 -> if (isIndonesian) R.string.lap_month_6_id else R.string.lap_month_6_en
        7 -> if (isIndonesian) R.string.lap_month_7_id else R.string.lap_month_7_en
        8 -> if (isIndonesian) R.string.lap_month_8_id else R.string.lap_month_8_en
        9 -> if (isIndonesian) R.string.lap_month_9_id else R.string.lap_month_9_en
        10 -> if (isIndonesian) R.string.lap_month_10_id else R.string.lap_month_10_en
        11 -> if (isIndonesian) R.string.lap_month_11_id else R.string.lap_month_11_en
        12 -> if (isIndonesian) R.string.lap_month_12_id else R.string.lap_month_12_en
        else -> if (isIndonesian) R.string.lap_month_fallback_id else R.string.lap_month_fallback_en
    }
    return context.getString(resId)
}
