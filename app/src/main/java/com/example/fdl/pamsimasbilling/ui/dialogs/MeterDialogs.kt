package com.example.fdl.pamsimasbilling.ui.dialogs

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.fdl.pamsimasbilling.ui.components.PhotoHelper

@Composable
fun MeterKonfirmasiDialog(
    pelanggan: DataManager.Pelanggan,
    meterBaru: String,
    fotoPath: String?,
    modeSimpan: String,
    dataManager: DataManager,
    periodeSaatIni: String,
    isIndonesian: Boolean,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val meterLama = dataManager.getMeteranTerakhir(pelanggan.id)
    val kubik = (meterBaru.toIntOrNull() ?: 0) - meterLama
    val result = dataManager.hitungTagihan(kubik, pelanggan.kategoriId)

    val isLunas = modeSimpan == "lunas"
    val judul = if (isLunas) {
        if (isIndonesian) stringResource(R.string.md_confirm_title_paid_id)
        else stringResource(R.string.md_confirm_title_paid_en)
    } else {
        if (isIndonesian) stringResource(R.string.md_confirm_title_debt_id)
        else stringResource(R.string.md_confirm_title_debt_en)
    }
    val warna = if (isLunas) Color(0xFF27AE60) else Color(0xFFE67E22)

    val statusText = if (isLunas) {
        if (isIndonesian) stringResource(R.string.md_status_paid_id)
        else stringResource(R.string.md_status_paid_en)
    } else {
        if (isIndonesian) stringResource(R.string.md_status_debt_id)
        else stringResource(R.string.md_status_debt_en)
    }

    val photoWillSaveText = if (isIndonesian) {
        stringResource(R.string.md_photo_will_save_id)
    } else {
        stringResource(R.string.md_photo_will_save_en)
    }

    val savedToastText = if (isLunas) {
        if (isIndonesian) stringResource(R.string.md_toast_saved_paid_id)
        else stringResource(R.string.md_toast_saved_paid_en)
    } else {
        if (isIndonesian) stringResource(R.string.md_toast_saved_debt_id)
        else stringResource(R.string.md_toast_saved_debt_en)
    }

    val yesSaveText = if (isIndonesian) {
        stringResource(R.string.md_btn_yes_save_id)
    } else {
        stringResource(R.string.md_btn_yes_save_en)
    }

    val cancelText = if (isIndonesian) {
        stringResource(R.string.md_btn_cancel_id)
    } else {
        stringResource(R.string.md_btn_cancel_en)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(judul) },
        text = {
            Column {
                Text(text = pelanggan.nama, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = if (isIndonesian) {
                        context.getString(R.string.md_kubik_rp_format_id, kubik, result.total)
                    } else {
                        context.getString(R.string.md_kubik_rp_format_en, kubik, result.total)
                    },
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = statusText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = warna
                )
                if (!fotoPath.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = photoWillSaveText,
                        fontSize = 11.sp,
                        color = Color(0xFF3498DB)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val statusTagihan = if (isLunas) "lunas" else "belum_bayar"
                    val tanggalBayar = if (isLunas) dataManager.getTanggalHariIni() else null
                    val jumlahBayarVal = if (isLunas) result.total else 0

                    val tagihan = DataManager.Tagihan(
                        id = dataManager.generateTagihanId(),
                        pelangganId = pelanggan.id,
                        periode = periodeSaatIni,
                        meterLama = meterLama,
                        meterBaru = meterBaru.toIntOrNull() ?: 0,
                        kubik = kubik,
                        tarifDipakai = result.tarifDipakai,
                        subtotal = result.subtotal,
                        abudemen = result.abudemen,
                        denda = result.denda,
                        total = result.total,
                        status = statusTagihan,
                        jumlahDibayar = jumlahBayarVal,
                        tanggalCatat = dataManager.getTanggalHariIni(),
                        tanggalBayar = tanggalBayar,
                        detailPerhitungan = result.detailTier,
                        fotoPath = fotoPath
                    )
                    dataManager.tambahTagihan(tagihan)

                    Toast.makeText(
                        context,
                        savedToastText,
                        Toast.LENGTH_LONG
                    ).show()
                    onSaved()
                },
                colors = ButtonDefaults.textButtonColors(contentColor = warna)
            ) {
                Text(
                    text = yesSaveText,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(cancelText)
            }
        }
    )
}

@Composable
fun MeterEditDialog(
    tagihan: DataManager.Tagihan,
    pelanggan: DataManager.Pelanggan,
    dataManager: DataManager,
    isIndonesian: Boolean,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    var editMeterBaru by remember { mutableStateOf(tagihan.meterBaru.toString()) }
    val editKubik = (editMeterBaru.toIntOrNull() ?: 0) - tagihan.meterLama
    val editResult = if (editKubik > 0) {
        dataManager.hitungTagihan(editKubik, pelanggan.kategoriId)
    } else null

    val editTitleText = if (isIndonesian) {
        stringResource(R.string.md_edit_title_id)
    } else {
        stringResource(R.string.md_edit_title_en)
    }
    val newMeterLabel = if (isIndonesian) {
        stringResource(R.string.md_edit_new_meter_label_id)
    } else {
        stringResource(R.string.md_edit_new_meter_label_en)
    }
    val requiredMsg = if (isIndonesian) {
        stringResource(R.string.md_toast_required_id)
    } else {
        stringResource(R.string.md_toast_required_en)
    }
    val mustBeGreaterMsg = if (isIndonesian) {
        stringResource(R.string.md_toast_must_be_greater_id)
    } else {
        stringResource(R.string.md_toast_must_be_greater_en)
    }
    val updatedMsg = if (isIndonesian) {
        stringResource(R.string.md_toast_updated_id)
    } else {
        stringResource(R.string.md_toast_updated_en)
    }
    val saveText = if (isIndonesian) {
        stringResource(R.string.md_btn_save_id)
    } else {
        stringResource(R.string.md_btn_save_en)
    }
    val cancelText = if (isIndonesian) {
        stringResource(R.string.md_btn_cancel_id)
    } else {
        stringResource(R.string.md_btn_cancel_en)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(editTitleText) },
        text = {
            Column {
                Text(
                    text = if (isIndonesian) {
                        context.getString(R.string.md_edit_old_meter_format_id, tagihan.meterLama)
                    } else {
                        context.getString(R.string.md_edit_old_meter_format_en, tagihan.meterLama)
                    },
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = newMeterLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = editMeterBaru,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                            editMeterBaru = newValue
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (editResult != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isIndonesian) {
                            context.getString(R.string.md_edit_usage_format_id, editKubik)
                        } else {
                            context.getString(R.string.md_edit_usage_format_en, editKubik)
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isIndonesian) {
                            context.getString(R.string.md_edit_total_format_id, editResult.total)
                        } else {
                            context.getString(R.string.md_edit_total_format_en, editResult.total)
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF27AE60)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (editMeterBaru.isBlank() || editResult == null) {
                        Toast.makeText(
                            context,
                            requiredMsg,
                            Toast.LENGTH_SHORT
                        ).show()
                        return@TextButton
                    }
                    val editMeterBaruInt = editMeterBaru.toIntOrNull() ?: 0
                    if (editMeterBaruInt <= tagihan.meterLama) {
                        Toast.makeText(
                            context,
                            mustBeGreaterMsg,
                            Toast.LENGTH_LONG
                        ).show()
                        return@TextButton
                    }

                    val tagihanUpdated = tagihan.copy(
                        meterBaru = editMeterBaruInt,
                        kubik = editKubik,
                        tarifDipakai = editResult.tarifDipakai,
                        subtotal = editResult.subtotal,
                        abudemen = editResult.abudemen,
                        denda = editResult.denda,
                        total = editResult.total,
                        detailPerhitungan = editResult.detailTier
                    )
                    dataManager.updateTagihan(tagihanUpdated)

                    val logResId = if (isIndonesian) {
                        R.string.md_log_meter_changed_id
                    } else {
                        R.string.md_log_meter_changed_en
                    }
                    dataManager.tambahLogPerubahan(
                        tagihan.id,
                        context.getString(logResId, tagihan.meterBaru, editMeterBaruInt)
                    )
                    Toast.makeText(
                        context,
                        updatedMsg,
                        Toast.LENGTH_SHORT
                    ).show()
                    onSaved()
                },
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF3498DB))
            ) {
                Text(saveText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(cancelText)
            }
        }
    )
}

@Composable
fun MeterHapusDialog(
    tagihan: DataManager.Tagihan,
    pelanggan: DataManager.Pelanggan,
    dataManager: DataManager,
    isIndonesian: Boolean,
    onDismiss: () -> Unit,
    onDeleted: () -> Unit
) {
    val context = LocalContext.current

    val deleteTitleText = if (isIndonesian) {
        stringResource(R.string.md_delete_title_id)
    } else {
        stringResource(R.string.md_delete_title_en)
    }
    val deleteConfirmPrompt = if (isIndonesian) {
        stringResource(R.string.md_delete_prompt_id)
    } else {
        stringResource(R.string.md_delete_prompt_en)
    }
    val deletedToastText = if (isIndonesian) {
        stringResource(R.string.md_toast_deleted_id)
    } else {
        stringResource(R.string.md_toast_deleted_en)
    }
    val yesDeleteText = if (isIndonesian) {
        stringResource(R.string.md_btn_yes_delete_id)
    } else {
        stringResource(R.string.md_btn_yes_delete_en)
    }
    val cancelText = if (isIndonesian) {
        stringResource(R.string.md_btn_cancel_id)
    } else {
        stringResource(R.string.md_btn_cancel_en)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(deleteTitleText) },
        text = {
            Column {
                Text(
                    text = deleteConfirmPrompt,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isIndonesian) {
                        context.getString(R.string.md_delete_item_format_id, pelanggan.nama, tagihan.total)
                    } else {
                        context.getString(R.string.md_delete_item_format_en, pelanggan.nama, tagihan.total)
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE74C3C)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    PhotoHelper.deletePhoto(tagihan.fotoPath)
                    dataManager.hapusTagihan(tagihan.id)
                    Toast.makeText(
                        context,
                        deletedToastText,
                        Toast.LENGTH_SHORT
                    ).show()
                    onDeleted()
                },
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE74C3C))
            ) {
                Text(
                    text = yesDeleteText,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(cancelText)
            }
        }
    )
}