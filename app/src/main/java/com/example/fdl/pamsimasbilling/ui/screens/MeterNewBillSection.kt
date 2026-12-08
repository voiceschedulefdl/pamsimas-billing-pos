package com.example.fdl.pamsimasbilling.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.fdl.pamsimasbilling.R
import com.example.fdl.pamsimasbilling.data.DataManager
import com.example.fdl.pamsimasbilling.ui.components.PhotoHelper

@Composable
fun MeterNewBillSection(
    pelanggan: DataManager.Pelanggan,
    periode: String,
    meterBaru: String,
    onMeterBaruChange: (String) -> Unit,
    dataManager: DataManager,
    isIndonesian: Boolean,
    onSimpanHutang: () -> Unit,
    onSimpanLunas: () -> Unit,
    fotoPath: String? = null,
    onFotoPathChange: (String?) -> Unit = {}
) {
    val context = LocalContext.current
    val meterLama = dataManager.getMeteranTerakhir(pelanggan.id)

    val meterBaruInt = meterBaru.toIntOrNull() ?: 0
    val kubik = if (meterBaru.isNotBlank()) {
        meterBaruInt - meterLama
    } else 0

    val permDeniedMsg = if (isIndonesian) {
        stringResource(R.string.nb_toast_camera_denied_id)
    } else {
        stringResource(R.string.nb_toast_camera_denied_en)
    }
    val oldMeterLabel = if (isIndonesian) {
        stringResource(R.string.nb_old_meter_label_id)
    } else {
        stringResource(R.string.nb_old_meter_label_en)
    }
    val newMeterLabel = if (isIndonesian) {
        stringResource(R.string.nb_new_meter_label_id)
    } else {
        stringResource(R.string.nb_new_meter_label_en)
    }
    val placeholderZero = if (isIndonesian) {
        stringResource(R.string.nb_placeholder_zero_id)
    } else {
        stringResource(R.string.nb_placeholder_zero_en)
    }
    val cameraIconText = if (isIndonesian) {
        stringResource(R.string.nb_camera_icon_id)
    } else {
        stringResource(R.string.nb_camera_icon_en)
    }
    val previewDescText = if (isIndonesian) {
        stringResource(R.string.nb_photo_preview_desc_id)
    } else {
        stringResource(R.string.nb_photo_preview_desc_en)
    }
    val photoSavedText = if (isIndonesian) {
        stringResource(R.string.nb_photo_saved_id)
    } else {
        stringResource(R.string.nb_photo_saved_en)
    }
    val replacePhotoHint = if (isIndonesian) {
        stringResource(R.string.nb_replace_photo_hint_id)
    } else {
        stringResource(R.string.nb_replace_photo_hint_en)
    }
    val deletePhotoDesc = if (isIndonesian) {
        stringResource(R.string.nb_delete_photo_desc_id)
    } else {
        stringResource(R.string.nb_delete_photo_desc_en)
    }
    val usageLabelText = if (isIndonesian) {
        stringResource(R.string.nb_usage_label_id)
    } else {
        stringResource(R.string.nb_usage_label_en)
    }
    val calcDetailLabel = if (isIndonesian) {
        stringResource(R.string.nb_calc_detail_label_id)
    } else {
        stringResource(R.string.nb_calc_detail_label_en)
    }
    val totalBillLabel = if (isIndonesian) {
        stringResource(R.string.nb_total_bill_label_id)
    } else {
        stringResource(R.string.nb_total_bill_label_en)
    }
    val requiredMsg = if (isIndonesian) {
        stringResource(R.string.nb_toast_meter_required_id)
    } else {
        stringResource(R.string.nb_toast_meter_required_en)
    }
    val lessThanOldMsg = if (isIndonesian) {
        stringResource(R.string.nb_toast_less_than_old_id)
    } else {
        stringResource(R.string.nb_toast_less_than_old_en)
    }
    val saveDebtBtnText = if (isIndonesian) {
        stringResource(R.string.nb_btn_save_debt_id)
    } else {
        stringResource(R.string.nb_btn_save_debt_en)
    }
    val savePaidBtnText = if (isIndonesian) {
        stringResource(R.string.nb_btn_save_paid_id)
    } else {
        stringResource(R.string.nb_btn_save_paid_en)
    }
    val errorLessThanOldCard = if (isIndonesian) {
        stringResource(R.string.nb_error_less_than_old_id)
    } else {
        stringResource(R.string.nb_error_less_than_old_en)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val savedPath = PhotoHelper.savePhoto(context, bitmap, pelanggan.id, periode)
            onFotoPathChange(savedPath)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(
                context,
                permDeniedMsg,
                Toast.LENGTH_LONG
            ).show()
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
            context.startActivity(intent)
        }
    }

    // 1. Card Meteran Lama
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = oldMeterLabel,
                fontSize = 11.sp,
                color = Color.Gray
            )
            Text(
                text = if (isIndonesian) {
                    context.getString(R.string.nb_meter_unit_format_id, meterLama)
                } else {
                    context.getString(R.string.nb_meter_unit_format_en, meterLama)
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7F8C8D)
            )
        }
    }

    // 2. Card Input Meteran Baru + Tombol Kamera
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = newMeterLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2C3E50),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = meterBaru,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                            onMeterBaruChange(newValue)
                        }
                    },
                    placeholder = { Text(placeholderZero, fontSize = 16.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasPerm) {
                            cameraLauncher.launch(null)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Text(
                        text = cameraIconText,
                        fontSize = 28.sp
                    )
                }
            }
        }
    }

    // 3. Card Preview Foto (Muncul jika sudah difoto)
    if (fotoPath != null) {
        val bitmap = remember(fotoPath) { PhotoHelper.loadPhotoBitmap(fotoPath) }
        if (bitmap != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FF)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = previewDescText,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = photoSavedText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF27AE60)
                        )
                        Text(
                            text = replacePhotoHint,
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                    IconButton(
                        onClick = {
                            PhotoHelper.deletePhoto(fotoPath)
                            onFotoPathChange(null)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = deletePhotoDesc,
                            tint = Color(0xFFE74C3C)
                        )
                    }
                }
            }
        }
    }

    // 4. Card Hasil Perhitungan
    if (kubik >= 0) {
        val result = dataManager.hitungTagihan(kubik, pelanggan.kategoriId)

        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FF)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = usageLabelText,
                        fontSize = 12.sp,
                        color = Color(0xFF1B4F72)
                    )
                    Text(
                        text = if (isIndonesian) {
                            context.getString(R.string.nb_meter_unit_format_id, kubik)
                        } else {
                            context.getString(R.string.nb_meter_unit_format_en, kubik)
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3498DB)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Text(
                    text = calcDetailLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF7F8C8D),
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                result.detailTier.forEach { detail ->
                    Text(
                        text = if (isIndonesian) {
                            context.getString(R.string.nb_detail_bullet_format_id, detail)
                        } else {
                            context.getString(R.string.nb_detail_bullet_format_en, detail)
                        },
                        fontSize = 11.sp,
                        color = Color(0xFF34495E)
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = totalBillLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B4F72)
                    )
                    Text(
                        text = dataManager.formatRupiah(result.total),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF27AE60)
                    )
                }
            }
        }

        // 5. Tombol Aksi
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    if (meterBaru.isBlank()) {
                        Toast.makeText(context, requiredMsg, Toast.LENGTH_SHORT).show()
                        return@OutlinedButton
                    }
                    if (meterBaruInt < meterLama) {
                        Toast.makeText(context, lessThanOldMsg, Toast.LENGTH_LONG).show()
                        return@OutlinedButton
                    }
                    onSimpanHutang()
                },
                modifier = Modifier.weight(1f).height(58.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE67E22))
            ) {
                Text(
                    text = saveDebtBtnText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 13.sp
                )
            }

            Button(
                onClick = {
                    if (meterBaru.isBlank()) {
                        Toast.makeText(context, requiredMsg, Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (meterBaruInt < meterLama) {
                        Toast.makeText(context, lessThanOldMsg, Toast.LENGTH_LONG).show()
                        return@Button
                    }
                    onSimpanLunas()
                },
                modifier = Modifier.weight(1f).height(58.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27AE60))
            ) {
                Text(
                    text = savePaidBtnText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    lineHeight = 13.sp
                )
            }
        }
    } else if (meterBaru.isNotBlank() && kubik < 0) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFADBD8)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = errorLessThanOldCard,
                fontSize = 12.sp,
                color = Color(0xFFE74C3C),
                modifier = Modifier.padding(16.dp),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
        }
    }
}