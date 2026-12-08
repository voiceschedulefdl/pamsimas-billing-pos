package com.example.fdl.pamsimasbilling.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

@Composable
fun PeriodPickerDialog(
    initialYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    initialMonth: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var selectedYear by remember { mutableStateOf(initialYear) }
    var selectedMonth by remember { mutableStateOf(initialMonth) }
    val months = listOf("Jan","Feb","Mar","Apr","Mei","Jun","Jul","Agu","Sep","Okt","Nov","Des")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Periode Tagihan", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1B4F72)) },
        text = {
            Column {
                Text("Periode aktif: ${months[selectedMonth - 1]} $selectedYear", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Tahun:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(onClick = { if (selectedYear > 2020) selectedYear-- }) { Text("◀") }
                    Text("$selectedYear", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
                    OutlinedButton(onClick = { if (selectedYear < 2030) selectedYear++ }) { Text("▶") }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Bulan:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                val rows = listOf(months.subList(0, 3), months.subList(3, 6), months.subList(6, 9), months.subList(9, 12))
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEachIndexed { idx, m ->
                            val monthNum = (rows.indexOf(row) * 3) + idx + 1
                            FilterChip(
                                selected = selectedMonth == monthNum,
                                onClick = { selectedMonth = monthNum },
                                label = { Text(m, fontSize = 12.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val periode = String.format("%d-%02d", selectedYear, selectedMonth)
                onConfirm(periode)
            }) { Text("Gunakan Periode Ini") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}