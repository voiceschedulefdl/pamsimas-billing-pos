package com.example.fdl.pamsimasbilling.ui.screens

import android.content.Context
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fdl.pamsimasbilling.R
import com.example.fdl.pamsimasbilling.data.DataManager
import com.example.fdl.pamsimasbilling.ui.components.KategoriFormDialog
import com.example.fdl.pamsimasbilling.ui.components.KategoriRow
import com.example.fdl.pamsimasbilling.ui.dialogs.ActivationDialog
import com.example.fdl.pamsimasbilling.ui.dialogs.AdminUserDialog
import com.example.fdl.pamsimasbilling.utils.NumberInput
import com.example.fdl.pamsimasbilling.utils.SettingsSection
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatKategoriNama(
    item: DataManager.KategoriItem,
    isIndonesian: Boolean,
    namaWargaId: String,
    namaWargaEn: String
): String {
    val isWargaDefault = item.id.equals("warga", ignoreCase = true) || item.isDefault
    return if (isWargaDefault) {
        if (isIndonesian) namaWargaId else namaWargaEn
    } else {
        item.nama
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onAdminUnlocked: () -> Unit = {}) {
    val context = LocalContext.current
    val dataManager = remember { DataManager(context) }
    var showActivasiDialog by remember { mutableStateOf(false) }
    val isIndonesian = remember {
        val lang = Locale.getDefault().language.lowercase(Locale.ROOT)
        lang == "in" || lang == "id"
    }

    val sharedPref = remember { context.getSharedPreferences("pamsimas_prefs", Context.MODE_PRIVATE) }
    var isSettingsLocked by remember {
        mutableStateOf(sharedPref.getBoolean("SETTINGS_LOCKED", true))
    }
    var refreshTrigger by remember { mutableStateOf(0) }

    var isActivated by remember(refreshTrigger) { mutableStateOf(dataManager.isActivated()) }
    var isTrial by remember(refreshTrigger) { mutableStateOf(dataManager.isTrialActive()) }
    var daysRemaining by remember(refreshTrigger) { mutableStateOf(dataManager.getDaysRemaining()) }

    var showAdminPasswordDialog by remember { mutableStateOf(false) }
    var showAdminUserMenu by remember { mutableStateOf(false) }

    var tarifMode by remember { mutableStateOf(dataManager.getTarifMode()) }
    var tarifFlat by remember { mutableStateOf(dataManager.getTarifFlat().toString()) }
    var tier1Harga by remember { mutableStateOf("3000") }
    var tier2Harga by remember { mutableStateOf("5000") }
    var kategoriList by remember { mutableStateOf(dataManager.getKategoriList()) }
    var abudemen by remember { mutableStateOf(dataManager.getAbudemen().toString()) }
    var dendaAktif by remember { mutableStateOf(dataManager.isDendaAktif()) }
    var dendaNominal by remember { mutableStateOf(dataManager.getDendaNominal().toString()) }
    var tanggalTagihan by remember { mutableStateOf(dataManager.getTanggalTagihan().toString()) }
    var batasBayar by remember { mutableStateOf(dataManager.getBatasBayar().toString()) }

    var showAddKategori by remember { mutableStateOf(false) }
    var editKategoriItem by remember { mutableStateOf<DataManager.KategoriItem?>(null) }

    // String terlokalisasi
    val namaWargaId = stringResource(R.string.dm_cat_warga_id)
    val namaWargaEn = stringResource(R.string.dm_cat_warga_en)

    val textTitle = if (isIndonesian) stringResource(R.string.st_title_id) else stringResource(R.string.st_title_en)
    val textTarifTitle = if (isIndonesian) stringResource(R.string.st_tariff_title_id) else stringResource(R.string.st_tariff_title_en)
    val textTarifModeLabel = if (isIndonesian) stringResource(R.string.st_tariff_mode_label_id) else stringResource(R.string.st_tariff_mode_label_en)
    val textModeFlat = if (isIndonesian) stringResource(R.string.st_mode_flat_id) else stringResource(R.string.st_mode_flat_en)
    val textModeBertingkat = if (isIndonesian) stringResource(R.string.st_mode_tiered_id) else stringResource(R.string.st_mode_tiered_en)
    val textModeKhusus = if (isIndonesian) stringResource(R.string.st_mode_special_id) else stringResource(R.string.st_mode_special_en)
    val textTarifFlatLabel = if (isIndonesian) stringResource(R.string.st_price_per_m3_id) else stringResource(R.string.st_price_per_m3_en)
    val textTier1 = if (isIndonesian) stringResource(R.string.st_tier_1_id) else stringResource(R.string.st_tier_1_en)
    val textTier2 = if (isIndonesian) stringResource(R.string.st_tier_2_id) else stringResource(R.string.st_tier_2_en)
    val textKategoriTitle = if (isIndonesian) stringResource(R.string.st_cat_title_id) else stringResource(R.string.st_cat_title_en)
    val textKategoriDesc = if (isIndonesian) stringResource(R.string.st_cat_desc_id) else stringResource(R.string.st_cat_desc_en)
    val textAbudemen = if (isIndonesian) stringResource(R.string.st_fixed_fee_title_id) else stringResource(R.string.st_fixed_fee_title_en)
    val textAbudemenDesc = if (isIndonesian) stringResource(R.string.st_fixed_fee_desc_id) else stringResource(R.string.st_fixed_fee_desc_en)
    val textMonthlyAmount = if (isIndonesian) stringResource(R.string.st_monthly_amount_id) else stringResource(R.string.st_monthly_amount_en)
    val textDenda = if (isIndonesian) stringResource(R.string.st_late_fee_title_id) else stringResource(R.string.st_late_fee_title_en)
    val textDendaDesc = if (isIndonesian) stringResource(R.string.st_late_fee_desc_id) else stringResource(R.string.st_late_fee_desc_en)
    val textDendaNominal = if (isIndonesian) stringResource(R.string.st_fee_amount_id) else stringResource(R.string.st_fee_amount_en)
    val textTanggal = if (isIndonesian) stringResource(R.string.st_billing_date_title_id) else stringResource(R.string.st_billing_date_title_en)
    val textTanggalTagihan = if (isIndonesian) stringResource(R.string.st_bill_on_date_id) else stringResource(R.string.st_bill_on_date_en)
    val textBatasBayar = if (isIndonesian) stringResource(R.string.st_payment_deadline_id) else stringResource(R.string.st_payment_deadline_en)
    val textBtnSave = if (isIndonesian) stringResource(R.string.st_btn_save_settings_id) else stringResource(R.string.st_btn_save_settings_en)
    val textBtnLockedSettings = if (isIndonesian) stringResource(R.string.st_btn_locked_settings_id) else stringResource(R.string.st_btn_locked_settings_en)
    val textAddKategori = if (isIndonesian) stringResource(R.string.st_add_category_id) else stringResource(R.string.st_add_category_en)
    val textAddIconDesc = if (isIndonesian) stringResource(R.string.st_desc_add_id) else stringResource(R.string.st_desc_add_en)
    val textSimpan = if (isIndonesian) stringResource(R.string.st_btn_save_id) else stringResource(R.string.st_btn_save_en)
    val textBatal = if (isIndonesian) stringResource(R.string.st_btn_cancel_id) else stringResource(R.string.st_btn_cancel_en)
    val textHapus = if (isIndonesian) stringResource(R.string.st_btn_delete_id) else stringResource(R.string.st_btn_delete_en)
    val textMasuk = if (isIndonesian) stringResource(R.string.st_btn_login_id) else stringResource(R.string.st_btn_login_en)

    val toastSettingsLocked = if (isIndonesian) stringResource(R.string.st_toast_settings_locked_id) else stringResource(R.string.st_toast_settings_locked_en)
    val toastWargaCantDelete = if (isIndonesian) stringResource(R.string.st_toast_warga_cant_delete_id) else stringResource(R.string.st_toast_warga_cant_delete_en)
    val toastFillAllFields = if (isIndonesian) stringResource(R.string.st_toast_fill_all_fields_id) else stringResource(R.string.st_toast_fill_all_fields_en)
    val toastSettingsSaved = if (isIndonesian) stringResource(R.string.st_toast_settings_saved_id) else stringResource(R.string.st_toast_settings_saved_en)
    val toastWrongPassword = if (isIndonesian) stringResource(R.string.st_toast_wrong_password_id) else stringResource(R.string.st_toast_wrong_password_en)

    val primaryBlue = Color(0xFF3498DB)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FBFE))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = textTitle,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1B4F72),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).height(6.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isSettingsLocked) Color(0xFF27AE60) else Color(0xFFE74C3C)
            ),
            shape = RoundedCornerShape(3.dp)
        ) { }

        // ==========================================
        // CARD STATUS AKTIVASI
        // ==========================================
        val activationType = remember(refreshTrigger, isActivated) {
            if (isActivated) dataManager.getActivationType() else ""
        }
        val expiryDate = remember(refreshTrigger, isActivated) {
            if (isActivated) dataManager.getExpiryDate() else 0L
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    isActivated -> Color(0xFFD5F5E3)
                    isTrial -> Color(0xFFFDEBD0)
                    else -> Color(0xFFFADBD8)
                }
            ),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            isActivated -> "✓"
                            isTrial -> "⚠️"
                            else -> "✕"
                        },
                        fontSize = 28.sp,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        val statusText = when {
                            isActivated -> {
                                val namaPaket = when (activationType) {
                                    "1MONTH" -> if (isIndonesian) stringResource(R.string.st_pkg_1m_id) else stringResource(R.string.st_pkg_1m_en)
                                    "6MONTH" -> if (isIndonesian) stringResource(R.string.st_pkg_6m_id) else stringResource(R.string.st_pkg_6m_en)
                                    "1YEAR" -> if (isIndonesian) stringResource(R.string.st_pkg_1y_id) else stringResource(R.string.st_pkg_1y_en)
                                    "LIFETIME" -> if (isIndonesian) stringResource(R.string.st_pkg_life_id) else stringResource(R.string.st_pkg_life_en)
                                    else -> if (isIndonesian) stringResource(R.string.st_pkg_active_id) else stringResource(R.string.st_pkg_active_en)
                                }
                                if (isIndonesian) {
                                    context.getString(R.string.st_pro_status_id, namaPaket)
                                } else {
                                    context.getString(R.string.st_pro_status_en, namaPaket)
                                }
                            }
                            isTrial -> if (isIndonesian) stringResource(R.string.st_trial_mode_id) else stringResource(R.string.st_trial_mode_en)
                            else -> if (isIndonesian) stringResource(R.string.st_expired_status_id) else stringResource(R.string.st_expired_status_en)
                        }
                        Text(
                            text = statusText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B4F72)
                        )

                        val subText = when {
                            isActivated -> {
                                if (activationType == "LIFETIME") {
                                    if (isIndonesian) stringResource(R.string.st_active_forever_id) else stringResource(R.string.st_active_forever_en)
                                } else if (expiryDate > 0L) {
                                    val localeDate = if (isIndonesian) Locale("id", "ID") else Locale.ENGLISH
                                    val sdf = SimpleDateFormat("dd MMMM yyyy", localeDate)
                                    val formattedExpiry = sdf.format(Date(expiryDate))
                                    if (isIndonesian) {
                                        context.getString(R.string.st_valid_until_id, formattedExpiry)
                                    } else {
                                        context.getString(R.string.st_valid_until_en, formattedExpiry)
                                    }
                                } else {
                                    ""
                                }
                            }
                            isTrial -> if (isIndonesian) {
                                context.getString(R.string.st_days_remaining_id, daysRemaining)
                            } else {
                                context.getString(R.string.st_days_remaining_en, daysRemaining)
                            }
                            else -> if (isIndonesian) stringResource(R.string.st_activate_prompt_id) else stringResource(R.string.st_activate_prompt_en)
                        }

                        if (subText.isNotEmpty()) {
                            Text(
                                text = subText,
                                fontSize = 12.sp,
                                color = Color(0xFF5D6D7E)
                            )
                        }
                    }
                }

                if (!isActivated || activationType != "LIFETIME") {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showActivasiDialog = true },
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isActivated) Color(0xFF27AE60) else Color(0xFF2980B9)
                        )
                    ) {
                        val actBtnLabel = when {
                            isActivated -> if (isIndonesian) stringResource(R.string.st_btn_renew_id) else stringResource(R.string.st_btn_renew_en)
                            else -> if (isIndonesian) stringResource(R.string.st_btn_activate_id) else stringResource(R.string.st_btn_activate_en)
                        }
                        Text(
                            text = actBtnLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        SettingsSection(title = textTarifTitle) {
            Text(text = textTarifModeLabel, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
            listOf("flat" to textModeFlat, "bertingkat" to textModeBertingkat, "khusus" to textModeKhusus).forEach { (mode, label) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable {
                        if (!isSettingsLocked) tarifMode = mode
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = tarifMode == mode,
                        onClick = { if (!isSettingsLocked) tarifMode = mode },
                        colors = RadioButtonDefaults.colors(selectedColor = primaryBlue),
                        enabled = !isSettingsLocked
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = label, fontSize = 13.sp, color = if (isSettingsLocked) Color.Gray else Color.Black)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            when (tarifMode) {
                "flat" -> NumberInput(
                    label = textTarifFlatLabel,
                    value = tarifFlat,
                    onValueChange = { if (!isSettingsLocked) tarifFlat = it },
                    suffix = "Rp",
                    enabled = !isSettingsLocked
                )
                "bertingkat" -> {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FF)), shape = RoundedCornerShape(8.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(text = textTier1, fontSize = 12.sp, modifier = Modifier.width(90.dp), color = if (isSettingsLocked) Color.Gray else Color.Black)
                                OutlinedTextField(value = tier1Harga, onValueChange = { if (!isSettingsLocked && (it.isEmpty() || it.all { c -> c.isDigit() })) tier1Harga = it }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), singleLine = true, textStyle = LocalTextStyle.current.copy(fontSize = 12.sp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), enabled = !isSettingsLocked)
                                Text("Rp", fontSize = 12.sp, color = if (isSettingsLocked) Color.Gray else Color.Black)
                            }
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(text = textTier2, fontSize = 12.sp, modifier = Modifier.width(90.dp), color = if (isSettingsLocked) Color.Gray else Color.Black)
                                OutlinedTextField(value = tier2Harga, onValueChange = { if (!isSettingsLocked && (it.isEmpty() || it.all { c -> c.isDigit() })) tier2Harga = it }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), singleLine = true, textStyle = LocalTextStyle.current.copy(fontSize = 12.sp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), enabled = !isSettingsLocked)
                                Text("Rp", fontSize = 12.sp, color = if (isSettingsLocked) Color.Gray else Color.Black)
                            }
                        }
                    }
                }
                "khusus" -> {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FF)), shape = RoundedCornerShape(8.dp)) {
                        Text(text = textKategoriDesc, fontSize = 11.sp, color = Color(0xFF1B4F72), modifier = Modifier.padding(12.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = textKategoriTitle, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF2C3E50), modifier = Modifier.padding(bottom = 4.dp))
                    kategoriList.forEach { item ->
                        val displayItem = item.copy(
                            nama = formatKategoriNama(item, isIndonesian, namaWargaId, namaWargaEn)
                        )
                        KategoriRow(
                            item = displayItem,
                            onEdit = { if (!isSettingsLocked) editKategoriItem = item },
                            onDelete = {
                                if (isSettingsLocked) {
                                    Toast.makeText(context, toastSettingsLocked, Toast.LENGTH_SHORT).show()
                                    return@KategoriRow
                                }
                                if (item.isDefault && item.id == "warga") {
                                    Toast.makeText(context, toastWargaCantDelete, Toast.LENGTH_SHORT).show()
                                } else {
                                    try {
                                        dataManager.hapusKategori(item.id)
                                        kategoriList = dataManager.getKategoriList()
                                    } catch (_: Exception) {
                                    }
                                }
                            },
                            isIndonesian = isIndonesian,
                            textHapus = textHapus,
                            isLocked = isSettingsLocked
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { if (!isSettingsLocked) showAddKategori = true }.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = textAddIconDesc, tint = if (isSettingsLocked) Color.Gray else primaryBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = textAddKategori, color = if (isSettingsLocked) Color.Gray else primaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SettingsSection(title = textAbudemen) {
            Text(text = textAbudemenDesc, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 8.dp))
            NumberInput(
                label = textMonthlyAmount,
                value = abudemen,
                onValueChange = { if (!isSettingsLocked) abudemen = it },
                suffix = "Rp",
                enabled = !isSettingsLocked
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        SettingsSection(title = textDenda) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = textDendaDesc, fontSize = 12.sp, modifier = Modifier.weight(1f), color = if (isSettingsLocked) Color.Gray else Color.Black)
                Switch(checked = dendaAktif, onCheckedChange = { if (!isSettingsLocked) dendaAktif = it }, colors = SwitchDefaults.colors(checkedThumbColor = primaryBlue), enabled = !isSettingsLocked)
            }
            if (dendaAktif) {
                Spacer(modifier = Modifier.height(8.dp))
                NumberInput(label = textDendaNominal, value = dendaNominal, onValueChange = { if (!isSettingsLocked) dendaNominal = it }, suffix = "Rp", enabled = !isSettingsLocked)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SettingsSection(title = textTanggal) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) { NumberInput(label = textTanggalTagihan, value = tanggalTagihan, onValueChange = { if (!isSettingsLocked) tanggalTagihan = it }, suffix = "", enabled = !isSettingsLocked) }
                Column(modifier = Modifier.weight(1f)) { NumberInput(label = textBatasBayar, value = batasBayar, onValueChange = { if (!isSettingsLocked) batasBayar = it }, suffix = "", enabled = !isSettingsLocked) }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                if (isSettingsLocked) {
                    Toast.makeText(context, toastSettingsLocked, Toast.LENGTH_SHORT).show()
                    return@Button
                }
                try {
                    if (tarifFlat.isBlank() || abudemen.isBlank()) {
                        Toast.makeText(context, toastFillAllFields, Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    dataManager.setTarifMode(tarifMode)
                    dataManager.setTarifFlat(tarifFlat.toIntOrNull() ?: 3500)
                    dataManager.setTarifBertingkat(
                        listOf(
                            DataManager.TarifTier(10, tier1Harga.toIntOrNull() ?: 3000),
                            DataManager.TarifTier(9999, tier2Harga.toIntOrNull() ?: 5000)
                        )
                    )
                    dataManager.setKategoriList(kategoriList)
                    dataManager.setAbudemen(abudemen.toIntOrNull() ?: 5000)
                    dataManager.setDendaAktif(dendaAktif)
                    dataManager.setDendaNominal(dendaNominal.toIntOrNull() ?: 2000)
                    dataManager.setTanggalTagihan(tanggalTagihan.toIntOrNull() ?: 1)
                    dataManager.setBatasBayar(batasBayar.toIntOrNull() ?: 10)
                    Toast.makeText(context, toastSettingsSaved, Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    val errText = if (isIndonesian) {
                        context.getString(R.string.st_toast_error_id, e.message ?: "")
                    } else {
                        context.getString(R.string.st_toast_error_en, e.message ?: "")
                    }
                    Toast.makeText(context, errText, Toast.LENGTH_LONG).show()
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (isSettingsLocked) Color(0xFFBDC3C7) else primaryBlue),
            enabled = !isSettingsLocked
        ) {
            Text(
                text = if (isSettingsLocked) textBtnLockedSettings else textBtnSave,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        val uriHandler = LocalUriHandler.current
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(colors = listOf(Color(0xFF2980B9), Color(0xFF5DADE2))))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(Brush.horizontalGradient(colors = listOf(Color(0xFF3498DB), Color(0xFF2ECC71))))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isIndonesian) stringResource(R.string.st_footer_copyright_id) else stringResource(R.string.st_footer_copyright_en),
                        fontSize = 10.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 12.sp
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = if (isIndonesian) stringResource(R.string.st_footer_privacy_id) else stringResource(R.string.st_footer_privacy_en),
                        fontSize = 8.sp,
                        color = Color.White,
                        textDecoration = TextDecoration.Underline,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { uriHandler.openUri("https://devpaijo-privacy.carrd.co/") }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isIndonesian) stringResource(R.string.st_footer_tagline_id) else stringResource(R.string.st_footer_tagline_en),
                        fontSize = 9.sp,
                        color = Color(0xFFEBF5FB),
                        textAlign = TextAlign.Center,
                        lineHeight = 11.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isIndonesian) stringResource(R.string.st_footer_dev_by_id) else stringResource(R.string.st_footer_dev_by_en),
                        fontSize = 8.sp,
                        color = Color(0xFFD6EAF8),
                        lineHeight = 10.sp
                    )
                    Text(
                        text = if (isIndonesian) stringResource(R.string.st_footer_studio_id) else stringResource(R.string.st_footer_studio_en),
                        fontSize = 11.sp,
                        color = Color.White,
                        textDecoration = TextDecoration.Underline,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { uriHandler.openUri("https://devpaijo-voice.carrd.co/#") }
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isIndonesian) stringResource(R.string.st_footer_email_id) else stringResource(R.string.st_footer_email_en),
                        fontSize = 8.sp,
                        color = Color.White,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable { uriHandler.openUri("mailto:voiceschedule.fdl@gmail.com") }
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isIndonesian) stringResource(R.string.st_footer_made_with_id) else stringResource(R.string.st_footer_made_with_en),
                        fontSize = 9.sp,
                        color = Color(0xFFEBF5FB),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 11.sp
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = if (isIndonesian) stringResource(R.string.st_footer_country_id) else stringResource(R.string.st_footer_country_en),
                        fontSize = 9.sp,
                        color = Color(0xFFD6EAF8),
                        lineHeight = 11.sp
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isIndonesian) stringResource(R.string.st_version_label_id) else stringResource(R.string.st_version_label_en),
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(end = 8.dp)
            )
            IconButton(onClick = { showAdminPasswordDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = if (isIndonesian) stringResource(R.string.st_desc_admin_user_id) else stringResource(R.string.st_desc_admin_user_en),
                    tint = Color(0xFF1B4F72),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    // ==========================================
    // BLOK DIALOG
    // ==========================================
    if (showAdminPasswordDialog) {
        var inputPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdminPasswordDialog = false; inputPass = "" },
            title = {
                Text(
                    text = if (isIndonesian) stringResource(R.string.st_admin_pass_title_id) else stringResource(R.string.st_admin_pass_title_en),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = if (isIndonesian) stringResource(R.string.st_admin_pass_hint_id) else stringResource(R.string.st_admin_pass_hint_en),
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = inputPass,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) inputPass = it },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (inputPass == dataManager.getAdminPassword()) {
                        showAdminPasswordDialog = false
                        showAdminUserMenu = true
                    } else {
                        Toast.makeText(context, toastWrongPassword, Toast.LENGTH_SHORT).show()
                    }
                }) { Text(textMasuk) }
            },
            dismissButton = { TextButton(onClick = { showAdminPasswordDialog = false; inputPass = "" }) { Text(textBatal) } }
        )
    }

    AdminUserDialog(
        context = context,
        dataManager = dataManager,
        showMenu = showAdminUserMenu,
        onDismiss = { showAdminUserMenu = false },
        onLockStateChanged = { locked ->
            isSettingsLocked = locked
            sharedPref.edit().putBoolean("SETTINGS_LOCKED", locked).apply()
        }
    )

    if (showAddKategori) {
        KategoriFormDialog(
            title = if (isIndonesian) stringResource(R.string.st_add_cat_dialog_title_id) else stringResource(R.string.st_add_cat_dialog_title_en),
            item = null,
            isIndonesian = isIndonesian,
            textSimpan = textSimpan,
            textBatal = textBatal,
            onDismiss = { showAddKategori = false },
            onSave = { newItem ->
                try {
                    dataManager.tambahKategori(newItem)
                    kategoriList = dataManager.getKategoriList()
                    showAddKategori = false
                } catch (e: Exception) {
                    val errText = if (isIndonesian) {
                        context.getString(R.string.st_toast_error_id, e.message ?: "")
                    } else {
                        context.getString(R.string.st_toast_error_en, e.message ?: "")
                    }
                    Toast.makeText(context, errText, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    editKategoriItem?.let { item ->
        val displayEditItem = item.copy(
            nama = formatKategoriNama(item, isIndonesian, namaWargaId, namaWargaEn)
        )
        KategoriFormDialog(
            title = if (isIndonesian) stringResource(R.string.st_edit_cat_dialog_title_id) else stringResource(R.string.st_edit_cat_dialog_title_en),
            item = displayEditItem,
            isIndonesian = isIndonesian,
            textSimpan = textSimpan,
            textBatal = textBatal,
            namaReadOnly = item.isDefault,
            onDismiss = { editKategoriItem = null },
            onSave = { updatedItem ->
                try {
                    val finalItem = if (item.isDefault || item.id.equals("warga", ignoreCase = true)) {
                        updatedItem.copy(id = item.id, isDefault = true)
                    } else {
                        updatedItem
                    }
                    dataManager.updateKategori(finalItem)
                    kategoriList = dataManager.getKategoriList()
                    editKategoriItem = null
                } catch (e: Exception) {
                    val errText = if (isIndonesian) {
                        context.getString(R.string.st_toast_error_id, e.message ?: "")
                    } else {
                        context.getString(R.string.st_toast_error_en, e.message ?: "")
                    }
                    Toast.makeText(context, errText, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    // ==========================================
    // DIALOG AKTIVASI PRO
    // ==========================================
    if (showActivasiDialog) {
        val secureDeviceId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        )?.uppercase(Locale.ROOT) ?: "UNKNOWN"

        ActivationDialog(
            deviceId = secureDeviceId,
            dataManager = dataManager,
            onDismiss = { showActivasiDialog = false },
            onActivationSuccess = {
                isActivated = true
                isTrial = false
                refreshTrigger++
            }
        )
    }
}