package com.example.fdl.pamsimasbilling.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatRupiah(angka: Int): String = "Rp ${String.format("%,d", angka).replace(",", ".")}"

fun formatTanggal(tanggal: String): String {
    return try {
        val p = tanggal.split("-")
        if (p.size == 3) "${p[2]}/${p[1]}/${p[0]}" else tanggal
    } catch (e: Exception) { tanggal }
}

fun formatPeriode(periode: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM", Locale.ENGLISH)
        val outputFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault()) // Otomatis ikut bahasa HP
        val date = inputFormat.parse(periode)
        outputFormat.format(date ?: return periode)
    } catch (e: Exception) { 
        periode 
    }
}

fun getTanggalHariIni(): String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
fun getPeriodeSaatIni(): String = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())