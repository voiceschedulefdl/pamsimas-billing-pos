package com.example.fdl.pamsimasbilling.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import java.util.Locale

@Composable
fun HutangScreen() {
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

    // ✅ 1. AMBIL SEMUA HUTANG
    val semuaHutang = remember(refreshTrigger) {
        dataManager.getTagihanList().filter { it.status != "lunas" }
    }

    // ✅ 2. GROUP BERDASARKAN PELANGGAN
    val hutangGroupedByPelanggan = remember(semuaHutang) {
        semuaHutang.groupBy { it.pelangganId }
    }

    // ✅ 3. URUTKAN BERDASARKAN NAMA PELANGGAN (A-Z)
    val sortedPelangganIds = remember(hutangGroupedByPelanggan) {
        hutangGroupedByPelanggan.keys.sortedBy { id ->
            dataManager.getPelangganById(id)?.nama?.uppercase(Locale.getDefault()) ?: ""
        }
    }

    var selectedTagihanForPay by remember { mutableStateOf<DataManager.Tagihan?>(null) }
    var nominalBayarInput by remember { mutableStateOf("") }
    var showBayarDialog by remember { mutableStateOf(false) }

    var selectedTagihanForHistory by remember { mutableStateOf<DataManager.Tagihan?>(null) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    // String terlokalisasi
    val screenTitle = if (isIndonesian) stringResource(R.string.ht_title_id) else stringResource(R.string.ht_title_en)
    val noDebtText = if (isIndonesian) stringResource(R.string.ht_no_debt_id) else stringResource(R.string.ht_no_debt_en)
    val unknownCustomerText = if (isIndonesian) stringResource(R.string.ht_unknown_customer_id) else stringResource(R.string.ht_unknown_customer_en)
    val noWaText = if (isIndonesian) stringResource(R.string.ht_no_wa_id) else stringResource(R.string.ht_no_wa_en)
    val totalDebtHeader = if (isIndonesian) stringResource(R.string.ht_total_debt_header_id) else stringResource(R.string.ht_total_debt_header_en)
    val remLabel = if (isIndonesian) stringResource(R.string.ht_rem_label_id) else stringResource(R.string.ht_rem_label_en)

    val btnHistoryText = if (isIndonesian) stringResource(R.string.ht_btn_history_id) else stringResource(R.string.ht_btn_history_en)
    val btnInstallmentText = if (isIndonesian) stringResource(R.string.ht_btn_installment_id) else stringResource(R.string.ht_btn_installment_en)
    val btnShareWaText = if (isIndonesian) stringResource(R.string.ht_btn_share_wa_id) else stringResource(R.string.ht_btn_share_wa_en)

    val toastInstallmentLocked = if (isIndonesian) stringResource(R.string.ht_toast_installment_locked_id) else stringResource(R.string.ht_toast_installment_locked_en)
    val toastWaLocked = if (isIndonesian) stringResource(R.string.ht_toast_wa_locked_id) else stringResource(R.string.ht_toast_wa_locked_en)
    val toastInvalidAmount = if (isIndonesian) stringResource(R.string.ht_toast_invalid_amount_id) else stringResource(R.string.ht_toast_invalid_amount_en)
    val toastPaymentRecorded = if (isIndonesian) stringResource(R.string.ht_toast_payment_recorded_id) else stringResource(R.string.ht_toast_payment_recorded_en)

    val payDialogTitle = if (isIndonesian) stringResource(R.string.ht_pay_dialog_title_id) else stringResource(R.string.ht_pay_dialog_title_en)
    val payAmountLabel = if (isIndonesian) stringResource(R.string.ht_pay_amount_label_id) else stringResource(R.string.ht_pay_amount_label_en)
    val payAmountPlaceholder = if (isIndonesian) stringResource(R.string.ht_pay_amount_placeholder_id) else stringResource(R.string.ht_pay_amount_placeholder_en)
    val btnSaveText = if (isIndonesian) stringResource(R.string.ht_btn_save_id) else stringResource(R.string.ht_btn_save_en)
    val btnCancelText = if (isIndonesian) stringResource(R.string.ht_btn_cancel_id) else stringResource(R.string.ht_btn_cancel_en)
    val btnCloseText = if (isIndonesian) stringResource(R.string.ht_btn_close_id) else stringResource(R.string.ht_btn_close_en)

    fun kirimWaPelanggan(tagihan: DataManager.Tagihan) {
        val pelanggan = dataManager.getPelangganById(tagihan.pelangganId)
        val sisaHutang = tagihan.total - tagihan.jumlahDibayar
        val defaultPams = if (isIndonesian) {
            context.getString(R.string.ht_default_pams_name_id)
        } else {
            context.getString(R.string.ht_default_pams_name_en)
        }
        val namaPamsimas = context.getSharedPreferences("pamsimas_prefs", Context.MODE_PRIVATE)
            .getString("PAMS_NAME", defaultPams) ?: defaultPams
        val fallbackCustomer = if (isIndonesian) {
            context.getString(R.string.ht_wa_customer_fallback_id)
        } else {
            context.getString(R.string.ht_wa_customer_fallback_en)
        }

        val pesan = buildString {
            appendLine(
                if (isIndonesian) context.getString(R.string.ht_wa_header_id)
                else context.getString(R.string.ht_wa_header_en)
            )
            appendLine("*$namaPamsimas*")
            appendLine("=========================")
            appendLine(
                if (isIndonesian) context.getString(R.string.ht_wa_name_id, pelanggan?.nama ?: fallbackCustomer)
                else context.getString(R.string.ht_wa_name_en, pelanggan?.nama ?: fallbackCustomer)
            )
            appendLine(
                if (isIndonesian) context.getString(R.string.ht_wa_address_id, pelanggan?.alamat ?: "-")
                else context.getString(R.string.ht_wa_address_en, pelanggan?.alamat ?: "-")
            )
            appendLine(
                if (isIndonesian) context.getString(R.string.ht_wa_meter_id, pelanggan?.noMeter ?: "-")
                else context.getString(R.string.ht_wa_meter_en, pelanggan?.noMeter ?: "-")
            )
            appendLine(
                if (isIndonesian) context.getString(R.string.ht_wa_period_id, dataManager.formatPeriode(tagihan.periode))
                else context.getString(R.string.ht_wa_period_en, dataManager.formatPeriode(tagihan.periode))
            )
            appendLine("=========================")
            appendLine(
                if (isIndonesian) context.getString(R.string.ht_wa_total_bill_id, dataManager.formatRupiah(tagihan.total))
                else context.getString(R.string.ht_wa_total_bill_en, dataManager.formatRupiah(tagihan.total))
            )
            if (tagihan.jumlahDibayar > 0) {
                appendLine(
                    if (isIndonesian) context.getString(R.string.ht_wa_paid_installment_id, dataManager.formatRupiah(tagihan.jumlahDibayar))
                    else context.getString(R.string.ht_wa_paid_installment_en, dataManager.formatRupiah(tagihan.jumlahDibayar))
                )
            }
            appendLine(
                if (isIndonesian) context.getString(R.string.ht_wa_rem_debt_id, dataManager.formatRupiah(sisaHutang))
                else context.getString(R.string.ht_wa_rem_debt_en, dataManager.formatRupiah(sisaHutang))
            )
            appendLine("=========================")
            appendLine(
                if (isIndonesian) context.getString(R.string.ht_wa_footer_1_id)
                else context.getString(R.string.ht_wa_footer_1_en)
            )
            appendLine(
                if (isIndonesian) context.getString(R.string.ht_wa_footer_2_id)
                else context.getString(R.string.ht_wa_footer_2_en)
            )
        }

        try {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, pesan)
                type = "text/plain"
                setPackage("com.whatsapp")
            }
            val chooserTitle = if (isIndonesian) {
                context.getString(R.string.ht_wa_chooser_id)
            } else {
                context.getString(R.string.ht_wa_chooser_en)
            }
            context.startActivity(Intent.createChooser(sendIntent, chooserTitle))
        } catch (e: Exception) {
            val errMsg = if (isIndonesian) {
                context.getString(R.string.ht_toast_share_error_id, e.message ?: "")
            } else {
                context.getString(R.string.ht_toast_share_error_en, e.message ?: "")
            }
            Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FBFE))
            .padding(16.dp)
    ) {
        Text(
            text = screenTitle,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1B4F72),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (sortedPelangganIds.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🎉", fontSize = 48.sp, modifier = Modifier.padding(bottom = 8.dp))
                    Text(
                        text = noDebtText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF27AE60)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ✅ 4. RENDER PER PELANGGAN (BUKAN PER TAGIHAN)
                items(sortedPelangganIds, key = { it }) { pelangganId ->
                    val pelanggan = dataManager.getPelangganById(pelangganId)
                    val listTagihan = hutangGroupedByPelanggan[pelangganId] ?: emptyList()

                    val totalHutangPelanggan = listTagihan.sumOf { it.total - it.jumlahDibayar }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // --- HEADER: INFO PELANGGAN & TOTAL ---
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pelanggan?.nama ?: unknownCustomerText,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2C3E50)
                                    )
                                    val waText = if (pelanggan?.whatsapp.isNullOrBlank()) noWaText else pelanggan.whatsapp
                                    Text(
                                        text = if (isIndonesian) {
                                            context.getString(R.string.ht_contact_line_id, waText, pelanggan?.noRumah ?: "-")
                                        } else {
                                            context.getString(R.string.ht_contact_line_en, waText, pelanggan?.noRumah ?: "-")
                                        },
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(text = totalDebtHeader, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = dataManager.formatRupiah(totalHutangPelanggan),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFC0392B)
                                    )
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFE5E7EB))

                            // --- BODY: LIST PERIODE YANG BELUM LUNAS ---
                            listTagihan.forEach { tagihan ->
                                val sisa = tagihan.total - tagihan.jumlahDibayar

                                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "📅 ${dataManager.formatPeriode(tagihan.periode)}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1B4F72)
                                            )
                                            Text(
                                                text = if (isIndonesian) {
                                                    context.getString(R.string.ht_bill_amount_id, dataManager.formatRupiah(tagihan.total))
                                                } else {
                                                    context.getString(R.string.ht_bill_amount_en, dataManager.formatRupiah(tagihan.total))
                                                },
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                            if (tagihan.jumlahDibayar > 0) {
                                                Text(
                                                    text = if (isIndonesian) {
                                                        context.getString(R.string.ht_already_paid_id, dataManager.formatRupiah(tagihan.jumlahDibayar))
                                                    } else {
                                                        context.getString(R.string.ht_already_paid_en, dataManager.formatRupiah(tagihan.jumlahDibayar))
                                                    },
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF27AE60)
                                                )
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(text = remLabel, fontSize = 10.sp, color = Color.Gray)
                                            Text(
                                                text = dataManager.formatRupiah(sisa),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFC0392B)
                                            )
                                        }
                                    }

                                    // --- TOMBOL AKSI PER PERIODE ---
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (tagihan.riwayatCicilan.isNotEmpty()) {
                                            TextButton(
                                                onClick = {
                                                    selectedTagihanForHistory = tagihan
                                                    showHistoryDialog = true
                                                },
                                                modifier = Modifier.height(36.dp)
                                            ) {
                                                Text(text = btnHistoryText, fontSize = 11.sp, color = Color(0xFF7F8C8D), fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                if (isLocked) {
                                                    Toast.makeText(context, toastInstallmentLocked, Toast.LENGTH_SHORT).show()
                                                    return@Button
                                                }
                                                selectedTagihanForPay = tagihan
                                                nominalBayarInput = ""
                                                showBayarDialog = true
                                            },
                                            modifier = Modifier.height(36.dp).padding(horizontal = 4.dp),
                                            shape = RoundedCornerShape(6.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isLocked) Color(0xFFBDC3C7) else Color(0xFF2980B9)
                                            ),
                                            enabled = !isLocked,
                                            contentPadding = PaddingValues(horizontal = 12.dp)
                                        ) {
                                            Text(text = btnInstallmentText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }

                                        Button(
                                            onClick = {
                                                if (isLocked) {
                                                    Toast.makeText(context, toastWaLocked, Toast.LENGTH_SHORT).show()
                                                    return@Button
                                                }
                                                kirimWaPelanggan(tagihan)
                                            },
                                            modifier = Modifier.height(36.dp).padding(start = 4.dp),
                                            shape = RoundedCornerShape(6.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isLocked) Color(0xFFBDC3C7) else Color(0xFF27AE60)
                                            ),
                                            enabled = !isLocked,
                                            contentPadding = PaddingValues(horizontal = 12.dp)
                                        ) {
                                            Text(text = btnShareWaText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }

                                    if (tagihan != listTagihan.last()) {
                                        HorizontalDivider(modifier = Modifier.padding(top = 12.dp), color = Color(0xFFF0F0F0))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ==========================================
    // DIALOG-DIALOG
    // ==========================================

    if (showBayarDialog && selectedTagihanForPay != null) {
        val tagihan = selectedTagihanForPay!!
        val sisa = tagihan.total - tagihan.jumlahDibayar

        AlertDialog(
            onDismissRequest = { showBayarDialog = false },
            title = { Text(text = payDialogTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column {
                    Text(
                        text = if (isIndonesian) {
                            context.getString(R.string.ht_dialog_period_id, dataManager.formatPeriode(tagihan.periode))
                        } else {
                            context.getString(R.string.ht_dialog_period_en, dataManager.formatPeriode(tagihan.periode))
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B4F72),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = if (isIndonesian) {
                            context.getString(R.string.ht_dialog_rem_debt_id, dataManager.formatRupiah(sisa))
                        } else {
                            context.getString(R.string.ht_dialog_rem_debt_en, dataManager.formatRupiah(sisa))
                        },
                        fontSize = 14.sp,
                        color = Color(0xFFC0392B),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = nominalBayarInput,
                        onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) nominalBayarInput = it },
                        label = { Text(payAmountLabel) },
                        placeholder = { Text(payAmountPlaceholder) },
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
                        val nominal = nominalBayarInput.toIntOrNull() ?: 0
                        if (nominal <= 0) {
                            Toast.makeText(context, toastInvalidAmount, Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        dataManager.bayarCicilanTagihan(tagihan.id, nominal)
                        Toast.makeText(context, toastPaymentRecorded, Toast.LENGTH_SHORT).show()
                        showBayarDialog = false
                        refreshTrigger++
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27AE60))
                ) {
                    Text(btnSaveText, color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showBayarDialog = false }) {
                    Text(btnCancelText)
                }
            }
        )
    }

    if (showHistoryDialog && selectedTagihanForHistory != null) {
        val tagihan = selectedTagihanForHistory!!
        val pelanggan = dataManager.getPelangganById(tagihan.pelangganId)
        val customerDisplay = pelanggan?.nama ?: unknownCustomerText

        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = {
                Text(
                    text = if (isIndonesian) {
                        context.getString(R.string.ht_history_title_id, customerDisplay)
                    } else {
                        context.getString(R.string.ht_history_title_en, customerDisplay)
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isIndonesian) {
                            context.getString(R.string.ht_history_subtitle_id, dataManager.formatPeriode(tagihan.periode), dataManager.formatRupiah(tagihan.total))
                        } else {
                            context.getString(R.string.ht_history_subtitle_en, dataManager.formatPeriode(tagihan.periode), dataManager.formatRupiah(tagihan.total))
                        },
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp))

                    tagihan.riwayatCicilan.forEach { log ->
                        Text(
                            text = "• $log",
                            fontSize = 12.sp,
                            color = Color(0xFF34495E),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showHistoryDialog = false }) {
                    Text(btnCloseText, color = Color.White)
                }
            }
        )
    }
}
