package com.example.fdl.pamsimasbilling.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fdl.pamsimasbilling.R
import com.example.fdl.pamsimasbilling.data.DataManager
import com.example.fdl.pamsimasbilling.ui.screens.getBulanTahun

@Composable
fun MeterPeriodCard(
    periodeSaatIni: String,
    isIndonesian: Boolean,
    onClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val periodeFormatted = remember(periodeSaatIni, isIndonesian) {
        getBulanTahun(context, periodeSaatIni)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FF)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = Color(0xFF3498DB),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isIndonesian) {
                        stringResource(R.string.mc_period_label_id)
                    } else {
                        stringResource(R.string.mc_period_label_en)
                    },
                    fontSize = 10.sp,
                    color = Color.Gray
                )
                Text(
                    text = periodeFormatted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B4F72)
                )
            }
        }
    }
}

@Composable
fun MeterPelangganCard(
    pelanggan: DataManager.Pelanggan?,
    isIndonesian: Boolean,
    onClick: () -> Unit,
    onClear: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val dataManager = remember { DataManager(context) }

    val labelSelectCustomer = if (isIndonesian) {
        stringResource(R.string.mc_select_customer_id)
    } else {
        stringResource(R.string.mc_select_customer_en)
    }

    val placeholderSelectCustomer = if (isIndonesian) {
        stringResource(R.string.mc_tap_select_customer_id)
    } else {
        stringResource(R.string.mc_tap_select_customer_en)
    }

    val clearSelectionDesc = if (isIndonesian) {
        stringResource(R.string.mc_clear_selection_id)
    } else {
        stringResource(R.string.mc_clear_selection_en)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = if (pelanggan != null) Color(0xFF3498DB) else Color.Gray,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = labelSelectCustomer,
                    fontSize = 10.sp,
                    color = Color.Gray
                )
                Text(
                    text = pelanggan?.nama ?: placeholderSelectCustomer,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (pelanggan != null) Color(0xFF1B4F72) else Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (pelanggan != null) {
                    val kategori = dataManager.getKategoriById(pelanggan.kategoriId)
                    val kategoriNama = kategori?.nama ?: "-"
                    Text(
                        text = "${pelanggan.noMeter} • ${pelanggan.alamat} • $kategoriNama",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (pelanggan != null && onClear != null) {
                IconButton(onClick = { onClear() }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = clearSelectionDesc,
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MeterEmptyState(
    dataManager: DataManager,
    periodeSaatIni: String,
    isIndonesian: Boolean,
    onPilihPelanggan: (DataManager.Pelanggan) -> Unit
) {
    val context = LocalContext.current
    val pelangganList = remember { dataManager.getPelangganList().filter { it.status == "aktif" } }
    val pelangganTercatatList = remember(pelangganList, periodeSaatIni) {
        pelangganList.filter { dataManager.sudahDitagih(it.id, periodeSaatIni) }
    }

    val pelangganLunasList = remember(pelangganTercatatList) {
        pelangganTercatatList.filter {
            val t = dataManager.getTagihanByPelangganDanPeriode(it.id, periodeSaatIni)
            t?.status == "lunas"
        }
    }

    val billingSummaryTitle = if (isIndonesian) {
        stringResource(R.string.mc_billing_summary_title_id)
    } else {
        stringResource(R.string.mc_billing_summary_title_en)
    }

    val paidSuffix = if (isIndonesian) {
        stringResource(R.string.mc_paid_label_id)
    } else {
        stringResource(R.string.mc_paid_label_en)
    }

    val emptyRecordsText = if (isIndonesian) {
        stringResource(R.string.mc_no_meter_records_id)
    } else {
        stringResource(R.string.mc_no_meter_records_en)
    }

    val paidEditText = if (isIndonesian) {
        stringResource(R.string.mc_status_paid_edit_id)
    } else {
        stringResource(R.string.mc_status_paid_edit_en)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = billingSummaryTitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B4F72)
            )
            Text(
                text = "${pelangganLunasList.size} / ${pelangganList.size} $paidSuffix",
                fontSize = 11.sp,
                color = Color(0xFF27AE60),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (pelangganTercatatList.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color(0xFFBDC3C7),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = emptyRecordsText,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            pelangganTercatatList.forEach { pelanggan ->
                val tagihan = dataManager.getTagihanByPelangganDanPeriode(pelanggan.id, periodeSaatIni)
                val isLunas = tagihan?.status == "lunas"

                val cardContainerColor = if (isLunas) Color(0xFFFFF9C4) else Color(0xFFFFEBEE)
                val statusTextColor = if (isLunas) Color(0xFF27AE60) else Color(0xFFC0392B)
                val statusText = if (isLunas) {
                    paidEditText
                } else {
                    val sisa = (tagihan?.total ?: 0) - (tagihan?.jumlahDibayar ?: 0)
                    val formattedSisa = dataManager.formatRupiah(sisa)
                    if (isIndonesian) {
                        context.getString(R.string.mc_status_debt_format_id, formattedSisa)
                    } else {
                        context.getString(R.string.mc_status_debt_format_en, formattedSisa)
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onPilihPelanggan(pelanggan) },
                    colors = CardDefaults.cardColors(containerColor = cardContainerColor),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = statusTextColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pelanggan.nama,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B4F72)
                            )
                            Text(
                                text = "${pelanggan.noMeter} • ${pelanggan.alamat}",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = statusText,
                            fontSize = 9.sp,
                            color = statusTextColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}