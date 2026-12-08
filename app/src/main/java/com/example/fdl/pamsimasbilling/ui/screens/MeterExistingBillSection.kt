package com.example.fdl.pamsimasbilling.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fdl.pamsimasbilling.data.DataManager
import com.example.fdl.pamsimasbilling.ui.components.PhotoHelper
import com.example.fdl.pamsimasbilling.ui.dialogs.PrintDialog

@Composable
fun MeterExistingBillSection(
    tagihan: DataManager.Tagihan,
    pelanggan: DataManager.Pelanggan,
    dataManager: DataManager,
    isIndonesian: Boolean,
    isLocked: Boolean,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    val context = LocalContext.current
    var showKonfirmasiHutang by remember { mutableStateOf(false) }
    var showPrintDialog by remember { mutableStateOf(false) }
    var showFotoDialog by remember { mutableStateOf(false) }

    // 1. String dasar (ID / EN)
    fun s(idText: String, enText: String): String {
        return if (isIndonesian) idText else enText
    }

    // 2. String berparameter / format (ID / EN)
    fun sf(idFormat: String, enFormat: String, vararg args: Any): String {
        val pattern = if (isIndonesian) idFormat else enFormat
        return String.format(pattern, *args)
    }

    val defaultCategory = s("Umum", "General")
    val kategoriNama = remember(pelanggan.kategoriId, isIndonesian) {
        val resolved = dataManager.getNamaKategoriById(pelanggan.kategoriId)
        if (resolved == "-" || resolved.isBlank()) defaultCategory else resolved
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s("Tagihan Existing", "Existing Bill"),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE67E22)
                )
                Surface(
                    color = if (tagihan.status == "lunas") Color(0xFFD5F5E3) else Color(0xFFFDEDEC),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (tagihan.status == "lunas") s("LUNAS", "PAID") else s("HUTANG", "DEBT"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (tagihan.status == "lunas") Color(0xFF27AE60) else Color(0xFFC0392B),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = s("Kategori", "Category"), fontSize = 11.sp, color = Color.Gray)
                Text(text = kategoriNama, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72))
            }
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = sf("Meter Lama  : %1\$s m³", "Previous Meter : %1\$s m³", tagihan.meterLama),
                fontSize = 12.sp
            )
            Text(
                text = sf("Meter Baru  : %1\$s m³", "Current Meter  : %1\$s m³", tagihan.meterBaru),
                fontSize = 12.sp
            )
            Text(
                text = sf("Pemakaian   : %1\$s m³", "Usage          : %1\$s m³", tagihan.kubik),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            // TAMPILAN THUMBNAIL FOTO METER
            if (!tagihan.fotoPath.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                val fotoBitmap = remember(tagihan.fotoPath) {
                    PhotoHelper.loadPhotoBitmap(tagihan.fotoPath)
                }
                if (fotoBitmap != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s("📷 Bukti Foto Meter", "📷 Meter Photo Proof"),
                            fontSize = 11.sp,
                            color = Color(0xFF7F8C8D),
                            fontWeight = FontWeight.Bold
                        )
                        Image(
                            bitmap = fotoBitmap.asImageBitmap(),
                            contentDescription = s("Foto Meter", "Meter Photo"),
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showFotoDialog = true }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Color(0xFFE67E22).copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(8.dp))

            if (tagihan.detailPerhitungan.isNotEmpty()) {
                Text(
                    text = s("Rincian Perhitungan:", "Calculation Breakdown:"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF7F8C8D),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                tagihan.detailPerhitungan.forEach { detail ->
                    Text(text = "• $detail", fontSize = 11.sp, color = Color(0xFF34495E))
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s("TOTAL TAGIHAN", "TOTAL BILL"),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B4F72)
                )
                Text(
                    text = dataManager.formatRupiah(tagihan.total),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF27AE60)
                )
            }

            if (tagihan.jumlahDibayar > 0 && tagihan.status != "lunas") {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFE67E22).copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = s("Sudah Dicicil", "Paid in Installments"), fontSize = 12.sp, color = Color(0xFF27AE60))
                    Text(text = dataManager.formatRupiah(tagihan.jumlahDibayar), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF27AE60))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = s("Sisa Kekurangan", "Remaining Balance"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC0392B))
                    Text(text = dataManager.formatRupiah(tagihan.total - tagihan.jumlahDibayar), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC0392B))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        if (isLocked) {
                            Toast.makeText(
                                context,
                                s(
                                    "Masa trial berakhir. Aktifkan PRO untuk mengedit tagihan.",
                                    "Trial period ended. Activate PRO to edit bills."
                                ),
                                Toast.LENGTH_SHORT
                            ).show()
                            return@OutlinedButton
                        }
                        onEdit()
                    },
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isLocked) Color(0xFFBDC3C7) else Color(0xFF3498DB)
                    ),
                    enabled = !isLocked
                ) {
                    Text(
                        text = if (isLocked) s("🔒 EDIT", "🔒 EDIT") else s("EDIT", "EDIT"),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (isLocked) {
                            Toast.makeText(
                                context,
                                s(
                                    "Masa trial berakhir. Aktifkan PRO untuk menghapus tagihan.",
                                    "Trial period ended. Activate PRO to delete bills."
                                ),
                                Toast.LENGTH_SHORT
                            ).show()
                            return@OutlinedButton
                        }
                        onHapus()
                    },
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isLocked) Color(0xFFBDC3C7) else Color(0xFFE74C3C)
                    ),
                    enabled = !isLocked
                ) {
                    Text(
                        text = if (isLocked) s("🔒 HAPUS", "🔒 DELETE") else s("HAPUS", "DELETE"),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val statusButtonColor = if (isLocked) {
                    Color(0xFFBDC3C7)
                } else if (tagihan.status == "lunas") {
                    Color(0xFFE67E22)
                } else {
                    Color(0xFF27AE60)
                }

                val statusButtonLabel = if (isLocked) {
                    s("🔒 STATUS", "🔒 STATUS")
                } else if (tagihan.status == "lunas") {
                    s("Ke HUTANG", "To DEBT")
                } else {
                    s("Ke LUNAS", "To PAID")
                }

                OutlinedButton(
                    onClick = {
                        if (isLocked) {
                            Toast.makeText(
                                context,
                                s(
                                    "Masa trial berakhir. Aktifkan PRO untuk mengubah status.",
                                    "Trial period ended. Activate PRO to change status."
                                ),
                                Toast.LENGTH_SHORT
                            ).show()
                            return@OutlinedButton
                        }
                        if (tagihan.status == "lunas") {
                            showKonfirmasiHutang = true
                        } else {
                            val tagihanUpdated = tagihan.copy(
                                status = "lunas",
                                tanggalBayar = dataManager.getTanggalHariIni()
                            )
                            dataManager.updateTagihan(tagihanUpdated)
                            dataManager.tambahLogPerubahan(tagihan.id, "Status diubah manual ke LUNAS")
                            Toast.makeText(
                                context,
                                s("Status diubah ke LUNAS!", "Status changed to PAID!"),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = statusButtonColor),
                    enabled = !isLocked
                ) {
                    Text(text = statusButtonLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        if (isLocked) {
                            Toast.makeText(
                                context,
                                s(
                                    "Masa trial berakhir. Aktifkan PRO untuk mencetak struk.",
                                    "Trial period ended. Activate PRO to print receipts."
                                ),
                                Toast.LENGTH_SHORT
                            ).show()
                            return@OutlinedButton
                        }
                        showPrintDialog = true
                    },
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isLocked) Color(0xFFBDC3C7) else Color(0xFF9B59B6)
                    ),
                    enabled = !isLocked
                ) {
                    Text(
                        text = if (isLocked) s("🔒 CETAK", "🔒 PRINT") else s("CETAK", "PRINT"),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showKonfirmasiHutang) {
        AlertDialog(
            onDismissRequest = { showKonfirmasiHutang = false },
            title = {
                Text(
                    text = s("⚠️ Konfirmasi", "⚠️ Confirm"),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE67E22)
                )
            },
            text = {
                Text(
                    text = s(
                        "Ubah status tagihan ini dari LUNAS menjadi BELUM BAYAR (Hutang)? Tindakan ini akan menghapus tanggal bayar.",
                        "Change this bill status from PAID to UNPAID (Debt)? This action will remove the payment date."
                    ),
                    fontSize = 12.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val tagihanUpdated = tagihan.copy(status = "belum_bayar", tanggalBayar = null, jumlahDibayar = 0)
                        dataManager.updateTagihan(tagihanUpdated)
                        dataManager.tambahLogPerubahan(tagihan.id, "Status diubah manual dari LUNAS ke BELUM BAYAR")
                        Toast.makeText(
                            context,
                            s("Status berhasil diubah ke HUTANG!", "Status changed to DEBT!"),
                            Toast.LENGTH_SHORT
                        ).show()
                        showKonfirmasiHutang = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE67E22))
                ) {
                    Text(s("Ya, Ubah", "Yes, Change"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showKonfirmasiHutang = false }) {
                    Text(s("Batal", "Cancel"))
                }
            }
        )
    }

    if (showPrintDialog) {
        val sharedPref = context.getSharedPreferences("pamsimas_prefs", Context.MODE_PRIVATE)
        val namaPamsimas = sharedPref.getString("PAMS_NAME", "PAMSIMAS") ?: "PAMSIMAS"

        PrintDialog(
            tagihan = tagihan,
            pelanggan = pelanggan,
            namaPamsimas = namaPamsimas,
            onDismiss = { showPrintDialog = false },
            onShared = { showPrintDialog = false }
        )
    }

    // DIALOG LIHAT FOTO (HANYA TOMBOL TUTUP)
    if (showFotoDialog) {
        val fotoBitmap = remember(tagihan.fotoPath) {
            PhotoHelper.loadPhotoBitmap(tagihan.fotoPath)
        }
        AlertDialog(
            onDismissRequest = { showFotoDialog = false },
            title = {
                Text(
                    text = sf("📷 Foto Meter %s", "📷 Meter Photo %s", pelanggan.nama),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                if (fotoBitmap != null) {
                    Image(
                        bitmap = fotoBitmap.asImageBitmap(),
                        contentDescription = s("Foto Meter Full", "Full Meter Photo"),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = s("Foto tidak dapat dimuat.", "Photo could not be loaded."),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showFotoDialog = false }) {
                    Text(s("Tutup", "Close"), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
