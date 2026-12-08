package com.example.fdl.pamsimasbilling.ui.dialogs

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.core.content.FileProvider
import com.example.fdl.pamsimasbilling.R
import com.example.fdl.pamsimasbilling.data.DataManager
import com.example.fdl.pamsimasbilling.utils.BluetoothPrinter
import java.io.File
import java.net.URLEncoder
import java.util.Locale

@Composable
fun PrintDialog(
    tagihan: DataManager.Tagihan,
    pelanggan: DataManager.Pelanggan,
    namaPamsimas: String,
    onDismiss: () -> Unit,
    onShared: () -> Unit
) {
    val context = LocalContext.current
    val dataManager = remember { DataManager(context) }
    val printer = remember { BluetoothPrinter(context) }
    val isIndonesian = Locale.getDefault().language == "in" || Locale.getDefault().language == "id"

    val isTrialActive = remember { dataManager.isTrialActive() }
    val isActivated = remember { dataManager.isActivated() }
    val isLocked = !isTrialActive && !isActivated

    var pairedDevices by remember { mutableStateOf<List<BluetoothDevice>>(emptyList()) }
    var connectedDevice by remember { mutableStateOf<String?>(printer.getSavedPrinterAddress()) }
    var isPrinting by remember { mutableStateOf(false) }
    var showPrinterList by remember { mutableStateOf(false) }
    var bluetoothEnabled by remember { mutableStateOf(false) }
    var permissionGranted by remember { mutableStateOf(false) }

    val sharedPref = remember { context.getSharedPreferences("pamsimas_prefs", Context.MODE_PRIVATE) }
    val defaultPamsName = stringResource(R.string.pd_default_pams_name)
    val dynamicPamsName = sharedPref.getString("PAMS_NAME", "")?.takeIf { it.isNotBlank() }
        ?: namaPamsimas.ifBlank { defaultPamsName }
    val waLayanan = sharedPref.getString("PAMS_PHONE", "082226154898") ?: "082226154898"

    val strukText = dataManager.generateTextStruk(tagihan, pelanggan, dynamicPamsName, waLayanan)

    val textTitle = if (isIndonesian) stringResource(R.string.pd_title_id) else stringResource(R.string.pd_title_en)
    val textCloseDesc = if (isIndonesian) stringResource(R.string.pd_close_desc_id) else stringResource(R.string.pd_close_desc_en)
    val textWA = if (isIndonesian) stringResource(R.string.pd_btn_wa_id) else stringResource(R.string.pd_btn_wa_en)
    val textWALocked = if (isIndonesian) stringResource(R.string.pd_btn_wa_locked_id) else stringResource(R.string.pd_btn_wa_locked_en)
    val textWASubtitle = if (isIndonesian) stringResource(R.string.pd_wa_subtitle_id) else stringResource(R.string.pd_wa_subtitle_en)
    val textPrint = if (isIndonesian) stringResource(R.string.pd_btn_print_id) else stringResource(R.string.pd_btn_print_en)
    val textPrintLocked = if (isIndonesian) stringResource(R.string.pd_btn_print_locked_id) else stringResource(R.string.pd_btn_print_locked_en)
    val textPrintingSub = if (isIndonesian) stringResource(R.string.pd_printing_sub_id) else stringResource(R.string.pd_printing_sub_en)
    val textPrintNeedBtSub = if (isIndonesian) stringResource(R.string.pd_print_need_bt_sub_id) else stringResource(R.string.pd_print_need_bt_sub_en)
    val textLockedFeatureSub = if (isIndonesian) stringResource(R.string.pd_locked_feature_sub_id) else stringResource(R.string.pd_locked_feature_sub_en)
    val textTapSelectPrinterSub = if (isIndonesian) stringResource(R.string.pd_tap_select_printer_sub_id) else stringResource(R.string.pd_tap_select_printer_sub_en)
    val textBatal = if (isIndonesian) stringResource(R.string.pd_btn_cancel_id) else stringResource(R.string.pd_btn_cancel_en)
    val textConnect = if (isIndonesian) stringResource(R.string.pd_select_printer_id) else stringResource(R.string.pd_select_printer_en)
    val textConnectedPrefix = if (isIndonesian) stringResource(R.string.pd_connected_prefix_id) else stringResource(R.string.pd_connected_prefix_en)
    val textNoPrinter = if (isIndonesian) stringResource(R.string.pd_no_printer_id) else stringResource(R.string.pd_no_printer_en)
    val textOpenBtSettings = if (isIndonesian) stringResource(R.string.pd_open_bt_settings_id) else stringResource(R.string.pd_open_bt_settings_en)
    val textNoPermission = if (isIndonesian) stringResource(R.string.pd_no_permission_id) else stringResource(R.string.pd_no_permission_en)
    val textBluetoothOff = if (isIndonesian) stringResource(R.string.pd_bluetooth_off_id) else stringResource(R.string.pd_bluetooth_off_en)
    val textPhotoAttached = if (isIndonesian) stringResource(R.string.pd_photo_attached_id) else stringResource(R.string.pd_photo_attached_en)
    val textUnknownDevice = if (isIndonesian) stringResource(R.string.pd_unknown_device_id) else stringResource(R.string.pd_unknown_device_en)

    val toastShareLocked = if (isIndonesian) stringResource(R.string.pd_toast_share_locked_id) else stringResource(R.string.pd_toast_share_locked_en)
    val toastPrinterLocked = if (isIndonesian) stringResource(R.string.pd_toast_printer_locked_id) else stringResource(R.string.pd_toast_printer_locked_en)
    val toastPrintLocked = if (isIndonesian) stringResource(R.string.pd_toast_print_locked_id) else stringResource(R.string.pd_toast_print_locked_en)
    val toastConnectFirst = if (isIndonesian) stringResource(R.string.pd_toast_connect_first_id) else stringResource(R.string.pd_toast_connect_first_en)
    val toastPrintSuccess = if (isIndonesian) stringResource(R.string.pd_toast_print_success_id) else stringResource(R.string.pd_toast_print_success_en)
    val toastConnectFailed = if (isIndonesian) stringResource(R.string.pd_toast_connect_failed_id) else stringResource(R.string.pd_toast_connect_failed_en)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        permissionGranted = permissions.all { it.value }
        if (permissionGranted) {
            pairedDevices = printer.getPairedDevices()
            bluetoothEnabled = (BluetoothAdapter.getDefaultAdapter()?.isEnabled == true)
        }
    }

    LaunchedEffect(Unit) {
        permissionGranted = checkBluetoothPermission(context)
        bluetoothEnabled = (BluetoothAdapter.getDefaultAdapter()?.isEnabled == true)

        if (permissionGranted && bluetoothEnabled) {
            pairedDevices = printer.getPairedDevices()
            if (connectedDevice != null) {
                printer.connectToSavedPrinter()
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = textTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72))
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = textCloseDesc, tint = Color.Gray)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FF)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = pelanggan.nama, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72))
                        Text(
                            text = if (isIndonesian) {
                                context.getString(R.string.pd_summary_line_id, tagihan.kubik, dataManager.formatRupiah(tagihan.total))
                            } else {
                                context.getString(R.string.pd_summary_line_en, tagihan.kubik, dataManager.formatRupiah(tagihan.total))
                            },
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = if (isIndonesian) {
                                context.getString(R.string.pd_status_format_id, tagihan.status.uppercase())
                            } else {
                                context.getString(R.string.pd_status_format_en, tagihan.status.uppercase())
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (tagihan.status == "lunas") Color(0xFF27AE60) else Color(0xFFE67E22)
                        )
                        if (!tagihan.fotoPath.isNullOrEmpty()) {
                            Text(text = textPhotoAttached, fontSize = 10.sp, color = Color(0xFF3498DB), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                if (!permissionGranted) {
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            requestBluetoothPermission(permissionLauncher)
                        }.padding(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color(0xFF856404), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = textNoPermission, fontSize = 11.sp, color = Color(0xFF856404), modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (!bluetoothEnabled) {
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                            context.startActivity(enableBtIntent)
                            bluetoothEnabled = true
                        }.padding(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8D7DA)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Color(0xFF721C24), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = textBluetoothOff, fontSize = 11.sp, color = Color(0xFF721C24), modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Opsi 1: WhatsApp
                Button(
                    onClick = {
                        if (isLocked) {
                            Toast.makeText(context, toastShareLocked, Toast.LENGTH_LONG).show()
                            return@Button
                        }
                        sendViaWhatsApp(context, strukText, pelanggan.whatsapp, pelanggan.nama, tagihan.fotoPath, isIndonesian)
                        onShared()
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isLocked) Color(0xFFBDC3C7) else Color(0xFF25D366)),
                    enabled = !isLocked
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = if (isLocked) textWALocked else textWA, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(text = if (isLocked) textLockedFeatureSub else textWASubtitle, fontSize = 10.sp, color = Color.White.copy(alpha = 0.9f))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Status Bluetooth
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = if (printer.isConnected()) Color(0xFFD5F5E3) else Color(0xFFF5F5F5)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            if (isLocked) {
                                Toast.makeText(context, toastPrinterLocked, Toast.LENGTH_LONG).show()
                                return@clickable
                            }
                            if (permissionGranted && bluetoothEnabled) {
                                showPrinterList = true
                            } else {
                                requestBluetoothPermission(permissionLauncher)
                            }
                        }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = if (printer.isConnected()) Color(0xFF27AE60) else Color(0xFF7F8C8D),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (printer.isConnected()) "$textConnectedPrefix${printer.getConnectedDeviceName() ?: "-"}" else textConnect,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B4F72)
                            )
                            Text(text = if (isLocked) textLockedFeatureSub else textTapSelectPrinterSub, fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Opsi 2: Bluetooth Print
                Button(
                    onClick = {
                        if (isLocked) {
                            Toast.makeText(context, toastPrintLocked, Toast.LENGTH_LONG).show()
                            return@Button
                        }
                        if (!printer.isConnected()) {
                            Toast.makeText(context, toastConnectFirst, Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (isPrinting) return@Button
                        isPrinting = true
                        val success = printer.printText(strukText)
                        isPrinting = false
                        if (success) {
                            Toast.makeText(context, toastPrintSuccess, Toast.LENGTH_LONG).show()
                            onShared()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLocked) Color(0xFFBDC3C7) else (if (printer.isConnected()) Color(0xFF3498DB) else Color.Gray)
                    ),
                    enabled = !isLocked && printer.isConnected() && !isPrinting
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = if (isLocked) textPrintLocked else textPrint, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            text = if (isLocked) textLockedFeatureSub else (if (isPrinting) textPrintingSub else textPrintNeedBtSub),
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text(textBatal, fontSize = 14.sp)
                }
            }
        }
    }

    // Dialog Pilih Printer
    if (showPrinterList) {
        Dialog(onDismissRequest = { showPrinterList = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.6f),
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
                        Text(text = textConnect, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72))
                        IconButton(onClick = { showPrinterList = false }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = textCloseDesc, tint = Color.Gray)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    if (pairedDevices.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = textNoPrinter, fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    val settingsIntent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
                                    context.startActivity(settingsIntent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3498DB))
                            ) {
                                Text(textOpenBtSettings)
                            }
                        }
                    } else {
                        Text(
                            text = if (isIndonesian) {
                                context.getString(R.string.pd_found_devices_id, pairedDevices.size)
                            } else {
                                context.getString(R.string.pd_found_devices_en, pairedDevices.size)
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B4F72),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        pairedDevices.forEach { device ->
                            val isConnected = device.address == connectedDevice
                            val deviceDisplayName = device.name ?: textUnknownDevice
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable {
                                    if (isLocked) {
                                        Toast.makeText(context, toastPrinterLocked, Toast.LENGTH_LONG).show()
                                        return@clickable
                                    }
                                    val success = printer.connect(device.address)
                                    if (success) {
                                        connectedDevice = device.address
                                        printer.savePrinterPreference(device.address)
                                        val msgConnected = if (isIndonesian) {
                                            context.getString(R.string.pd_toast_connected_id, deviceDisplayName)
                                        } else {
                                            context.getString(R.string.pd_toast_connected_en, deviceDisplayName)
                                        }
                                        Toast.makeText(context, msgConnected, Toast.LENGTH_SHORT).show()
                                        showPrinterList = false
                                    } else {
                                        Toast.makeText(context, toastConnectFailed, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = CardDefaults.cardColors(containerColor = if (isConnected) Color(0xFFD5F5E3) else Color.White),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isConnected) Icons.Default.CheckCircle else Icons.Default.Info,
                                        contentDescription = null,
                                        tint = if (isConnected) Color(0xFF27AE60) else Color(0xFF3498DB),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = deviceDisplayName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72))
                                        Text(text = device.address, fontSize = 10.sp, color = Color.Gray)
                                    }
                                    if (isConnected) {
                                        Text(text = "✓", fontSize = 16.sp, color = Color(0xFF27AE60), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun checkBluetoothPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED &&
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
    } else {
        context.checkSelfPermission(Manifest.permission.BLUETOOTH) == PackageManager.PERMISSION_GRANTED
    }
}

fun requestBluetoothPermission(launcher: ActivityResultLauncher<Array<String>>) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        launcher.launch(
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN
            )
        )
    } else {
        launcher.launch(arrayOf(Manifest.permission.BLUETOOTH))
    }
}

fun sendViaWhatsApp(
    context: Context,
    strukText: String,
    whatsappNumber: String,
    customerName: String,
    fotoPath: String? = null,
    isIndonesian: Boolean = true
) {
    try {
        val fileFoto = if (!fotoPath.isNullOrBlank()) File(fotoPath) else null

        if (fileFoto != null && fileFoto.exists()) {
            val uri = FileProvider.getUriForFile(
                context,
                "com.example.fdl.pamsimasbilling.fileprovider",
                fileFoto
            )

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, strukText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooserTitle = if (isIndonesian) {
                context.getString(R.string.pd_wa_chooser_id)
            } else {
                context.getString(R.string.pd_wa_chooser_en)
            }
            context.startActivity(Intent.createChooser(sendIntent, chooserTitle))
        } else {
            val encodedMessage = URLEncoder.encode(strukText, "UTF-8")

            val waIntent = if (whatsappNumber.isNotBlank()) {
                val cleanNumber = whatsappNumber.replace(Regex("[^0-9]"), "")
                Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("https://wa.me/62${cleanNumber.dropWhile { it == '0' }}?text=$encodedMessage")
                }
            } else {
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, strukText)
                    setPackage("com.whatsapp")
                }
            }
            context.startActivity(waIntent)
        }
    } catch (e: Exception) {
        val errMsg = if (isIndonesian) {
            context.getString(R.string.pd_toast_wa_error_id, e.message ?: "")
        } else {
            context.getString(R.string.pd_toast_wa_error_en, e.message ?: "")
        }
        Toast.makeText(context, errMsg, Toast.LENGTH_LONG).show()
        e.printStackTrace()
    }
}