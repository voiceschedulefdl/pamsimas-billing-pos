package com.example.fdl.pamsimasbilling.ui.dialogs

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.fdl.pamsimasbilling.data.DataManager

@Composable
fun ActivationDialog(
    deviceId: String,
    dataManager: DataManager,
    onDismiss: () -> Unit,
    onActivationSuccess: () -> Unit
) {
    val context = LocalContext.current
    var activationCode by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🔒 Aktivasi PRO",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B4F72)
                )
                Spacer(modifier = Modifier.height(20.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "ID Perangkat Anda:", fontSize = 13.sp, color = Color.Gray)
                    Text(
                        text = deviceId,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B4F72),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Text(text = "Kirim ID ini via WhatsApp untuk mendapatkan kode aktivasi.", fontSize = 13.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val message = "Halo, saya ingin minta kode aktivasi PRO untuk PAMSIMAS Utility POS.\n\nID Perangkat saya: $deviceId\nMohon bantuannya. Terima kasih."
                        val encodedMessage = java.net.URLEncoder.encode(message, "UTF-8")
                        val waIntent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("https://wa.me/6282226154898?text=$encodedMessage")
                            setPackage("com.whatsapp")
                        }
                        try {
                            context.startActivity(waIntent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "WhatsApp tidak terinstall", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                ) {
                    Text(text = "💬 Kirim ID via WhatsApp", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = activationCode,
                    onValueChange = { activationCode = it.uppercase() },
                    placeholder = { Text("Masukkan Kode Aktivasi", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
                )
                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal", color = Color(0xFF6A1B9A), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (activationCode.isBlank()) {
                                Toast.makeText(context, "Masukkan kode aktivasi!", Toast.LENGTH_SHORT).show()
                            } else {
                                val code = activationCode.trim().uppercase()
                                
                                // ✅ PERBAIKAN UTAMA: Baca paket LANGSUNG dari PREFIX, bukan loop tebak-tebak
                                val pkg = when {
                                    code.startsWith("1B-") -> "1MONTH"
                                    code.startsWith("6M-") -> "6MONTH"
                                    code.startsWith("1Y-") -> "1YEAR"
                                    code.startsWith("LF-") -> "LIFETIME"
                                    else -> null
                                }

                                when {
                                    pkg == null -> {
                                        Toast.makeText(context, "Format kode tidak dikenali!", Toast.LENGTH_SHORT).show()
                                    }
                                    dataManager.verifyPin(pkg, code) -> {
                                        dataManager.activatePro(pkg, code)
                                        Toast.makeText(
                                            context, 
                                            "Aktivasi berhasil! Paket: ${dataManager.getActivationTypeName()}", 
                                            Toast.LENGTH_LONG
                                        ).show()
                                        
                                        onActivationSuccess() 
                                        onDismiss()
                                    }
                                    else -> {
                                        Toast.makeText(context, "Kode aktivasi TIDAK VALID untuk device ini!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF42A5F5))
                    ) {
                        Text("Aktifkan", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}