package com.example.fdl.pamsimasbilling.data

import android.content.Context
import android.content.SharedPreferences
import com.example.fdl.pamsimasbilling.R
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DataManager(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("pamsimas_data", Context.MODE_PRIVATE)

    private fun isIndonesian(): Boolean {
        val lang = Locale.getDefault().language.lowercase(Locale.ROOT)
        return lang == "in" || lang == "id"
    }

    // ===== DATA CLASS =====

    data class KategoriItem(
        val id: String, val nama: String, val isDefault: Boolean, val mode: String,
        val tarifFlat: Int, val tier1Batas: Int, val tier1Harga: Int,
        val tier2Batas: Int, val tier2Harga: Int, val tier3Batas: Int, val tier3Harga: Int
    )
    data class Pelanggan(
        val id: String, val nama: String, val noRumah: String, val alamat: String,
        val noMeter: String, val whatsapp: String, val kategoriId: String,
        val meterAwal: Int, val status: String, val tanggalDaftar: String
    )
    data class TarifTier(val batasAtas: Int, val harga: Int)

    data class Tagihan(
        val id: String, val pelangganId: String, val periode: String,
        val meterLama: Int, val meterBaru: Int, val kubik: Int,
        val tarifDipakai: Int, val subtotal: Int, val abudemen: Int, val denda: Int,
        val total: Int, val status: String, val jumlahDibayar: Int = 0,
        val tanggalCatat: String, val tanggalBayar: String?,
        val detailPerhitungan: List<String>,
        val logPerubahan: List<String> = emptyList(),
        val riwayatCicilan: List<String> = emptyList(),
        val fotoPath: String? = null
    )
    data class Pengeluaran(
        val id: String = System.currentTimeMillis().toString(),
        val tanggal: String, val nominal: Int, val kategori: String, val keterangan: String
    )
    data class HitungResult(
        val tarifDipakai: Int, val subtotal: Int, val abudemen: Int,
        val denda: Int, val total: Int, val detailTier: List<String>
    )

    fun getDeviceId(): String {
        return try {
            val androidId = android.provider.Settings.Secure.getString(
                context.contentResolver,
                android.provider.Settings.Secure.ANDROID_ID
            ) ?: "unknown"

            androidId.uppercase()
        } catch (e: Exception) {
            "UNKNOWN"
        }
    }

    // ===== KATEGORI =====
    fun getDefaultKategori(): List<KategoriItem> = listOf(
        KategoriItem("warga", "Warga", true, "flat", 5000, 10, 3000, 9999, 5000, 9999, 7000),
        KategoriItem("pengurus", "Pengurus", false, "2tier", 3000, 10, 3000, 9999, 5000, 9999, 7000),
        KategoriItem("industri", "Industri", false, "3tier", 5000, 10, 3000, 20, 5000, 9999, 7000),
        KategoriItem("toren", "Tempat Toren", false, "flat", 3000, 10, 3000, 9999, 5000, 9999, 7000)
    )

    fun getKategoriList(): List<KategoriItem> {
        val json = prefs.getString("kategori_list", "") ?: ""
        if (json.isEmpty()) {
            setKategoriList(getDefaultKategori())
            return getDefaultKategori()
        }
        return try {
            val arr = JSONArray(json)
            val list = mutableListOf<KategoriItem>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    KategoriItem(
                        o.optString("id", ""), o.optString("nama", ""), o.optBoolean("isDefault", false),
                        o.optString("mode", "flat"), o.optInt("tarifFlat", 3500), o.optInt("tier1Batas", 10),
                        o.optInt("tier1Harga", 3000), o.optInt("tier2Batas", 9999), o.optInt("tier2Harga", 5000),
                        o.optInt("tier3Batas", 9999), o.optInt("tier3Harga", 7000)
                    )
                )
            }
            list
        } catch (e: Exception) {
            getDefaultKategori()
        }
    }

    fun setKategoriList(list: List<KategoriItem>) {
        try {
            val arr = JSONArray()
            list.forEach { item ->
                val o = JSONObject()
                o.put("id", item.id); o.put("nama", item.nama); o.put("isDefault", item.isDefault)
                o.put("mode", item.mode); o.put("tarifFlat", item.tarifFlat)
                o.put("tier1Batas", item.tier1Batas); o.put("tier1Harga", item.tier1Harga)
                o.put("tier2Batas", item.tier2Batas); o.put("tier2Harga", item.tier2Harga)
                o.put("tier3Batas", item.tier3Batas); o.put("tier3Harga", item.tier3Harga)
                arr.put(o)
            }
            prefs.edit().putString("kategori_list", arr.toString()).apply()
        } catch (e: Exception) {
        }
    }

    fun tambahKategori(item: KategoriItem) {
        val l = getKategoriList().toMutableList(); l.add(item); setKategoriList(l)
    }

    fun updateKategori(item: KategoriItem) {
        setKategoriList(getKategoriList().map { if (it.id == item.id) item else it })
    }

    fun hapusKategori(id: String) {
        setKategoriList(getKategoriList().filter { it.id != id })
    }

    fun getKategoriById(id: String): KategoriItem? = getKategoriList().find { it.id == id }
    fun generateKategoriId(): String = "cat_${System.currentTimeMillis()}"

    fun getNamaKategoriTampil(kategori: KategoriItem?): String {
        if (kategori == null) return "-"
        val isWargaDefault = kategori.id.equals("warga", ignoreCase = true) || kategori.isDefault
        return if (isWargaDefault) {
            if (isIndonesian()) {
                context.getString(R.string.dm_cat_warga_id)
            } else {
                context.getString(R.string.dm_cat_warga_en)
            }
        } else {
            kategori.nama
        }
    }

    fun getNamaKategoriById(kategoriId: String): String {
        return getNamaKategoriTampil(getKategoriById(kategoriId))
    }

    // ===== PELANGGAN =====
    fun getPelangganList(): List<Pelanggan> {
        val json = prefs.getString("pelanggan_list", "") ?: ""
        if (json.isEmpty()) return emptyList()
        val defaultName = if (isIndonesian()) {
            context.getString(R.string.dm_default_customer_name_id)
        } else {
            context.getString(R.string.dm_default_customer_name_en)
        }
        return try {
            val arr = JSONArray(json)
            val list = mutableListOf<Pelanggan>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    Pelanggan(
                        o.optString("id", "CUST_000"), o.optString("nama", defaultName),
                        o.optString("noRumah", ""), o.optString("alamat", ""),
                        o.optString("noMeter", "-"), o.optString("whatsapp", ""),
                        o.optString("kategoriId", "warga"), o.optInt("meterAwal", 0),
                        o.optString("status", "aktif"), o.optString("tanggalDaftar", "")
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun setPelangganList(list: List<Pelanggan>) {
        try {
            val arr = JSONArray()
            list.forEach { p ->
                val o = JSONObject()
                o.put("id", p.id); o.put("nama", p.nama); o.put("noRumah", p.noRumah)
                o.put("alamat", p.alamat); o.put("noMeter", p.noMeter)
                o.put("whatsapp", p.whatsapp); o.put("kategoriId", p.kategoriId)
                o.put("meterAwal", p.meterAwal); o.put("status", p.status)
                o.put("tanggalDaftar", p.tanggalDaftar)
                arr.put(o)
            }
            prefs.edit().putString("pelanggan_list", arr.toString()).apply()
        } catch (e: Exception) {
        }
    }

    fun tambahPelanggan(p: Pelanggan) {
        val l = getPelangganList().toMutableList(); l.add(p); setPelangganList(l)
    }

    fun tambahPelangganBatch(list: List<Pelanggan>) {
        val l = getPelangganList().toMutableList(); l.addAll(list); setPelangganList(l)
    }

    fun updatePelanggan(p: Pelanggan) {
        setPelangganList(getPelangganList().map { if (it.id == p.id) p else it })
    }

    fun hapusPelanggan(id: String) {
        setPelangganList(getPelangganList().filter { it.id != id })
    }

    fun getPelangganById(id: String): Pelanggan? = getPelangganList().find { it.id == id }
    fun generatePelangganId(): String = "CUST_${String.format("%03d", getPelangganList().size + 1)}"

    // ===== TARIF =====
    fun getTarifMode(): String = prefs.getString("tarif_mode", "khusus") ?: "khusus"
    fun setTarifMode(mode: String) { prefs.edit().putString("tarif_mode", mode).apply() }
    fun getTarifFlat(): Int = prefs.getInt("tarif_flat", 3500)
    fun setTarifFlat(h: Int) { prefs.edit().putInt("tarif_flat", h).apply() }

    fun getDefaultBertingkat() = listOf(TarifTier(10, 3000), TarifTier(9999, 5000))

    fun getTarifBertingkat(): List<TarifTier> {
        val json = prefs.getString("tarif_bertingkat", "") ?: ""
        if (json.isEmpty()) {
            setTarifBertingkat(getDefaultBertingkat())
            return getDefaultBertingkat()
        }
        return try {
            val arr = JSONArray(json)
            val list = mutableListOf<TarifTier>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(TarifTier(o.optInt("batasAtas", 10), o.optInt("harga", 3000)))
            }
            list
        } catch (e: Exception) {
            getDefaultBertingkat()
        }
    }

    fun setTarifBertingkat(tiers: List<TarifTier>) {
        try {
            val arr = JSONArray()
            tiers.forEach { t ->
                val o = JSONObject()
                o.put("batasAtas", t.batasAtas); o.put("harga", t.harga)
                arr.put(o)
            }
            prefs.edit().putString("tarif_bertingkat", arr.toString()).apply()
        } catch (e: Exception) {
        }
    }

    // ===== ABUDEMEN & DENDA =====
    fun getAbudemen(): Int = prefs.getInt("abudemen", 5000)
    fun setAbudemen(n: Int) { prefs.edit().putInt("abudemen", n).apply() }
    fun isDendaAktif(): Boolean = prefs.getBoolean("denda_aktif", false)
    fun setDendaAktif(a: Boolean) { prefs.edit().putBoolean("denda_aktif", a).apply() }
    fun getDendaNominal(): Int = prefs.getInt("denda_nominal", 2000)
    fun setDendaNominal(n: Int) { prefs.edit().putInt("denda_nominal", n).apply() }
    fun getTanggalTagihan(): Int = prefs.getInt("tanggal_tagihan", 1)
    fun setTanggalTagihan(t: Int) { prefs.edit().putInt("tanggal_tagihan", t).apply() }
    fun getBatasBayar(): Int = prefs.getInt("batas_bayar", 10)
    fun setBatasBayar(t: Int) { prefs.edit().putInt("batas_bayar", t).apply() }

    fun hitungDendaKeterlambatan(): Int {
        if (!isDendaAktif()) return 0

        val batasBayar = getBatasBayar()
        val nominalDenda = getDendaNominal()

        val todayDate = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH)

        return if (todayDate > batasBayar) nominalDenda else 0
    }

    fun getPeriodeSaatIni() = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
    fun getTanggalHariIni() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    fun getPeriodeTersimpan(): String {
        return prefs.getString("periode_tersimpan", getPeriodeSaatIni()) ?: getPeriodeSaatIni()
    }

    fun setPeriodeTersimpan(periode: String) {
        prefs.edit().putString("periode_tersimpan", periode).apply()
    }

    // ===== TAGIHAN =====
    fun getTagihanList(): List<Tagihan> {
        val json = prefs.getString("tagihan_list", "") ?: ""
        if (json.isEmpty()) return emptyList()
        return try {
            val arr = JSONArray(json)
            val list = mutableListOf<Tagihan>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val dl = mutableListOf<String>()
                o.optJSONArray("detailPerhitungan")?.let { for (j in 0 until it.length()) dl.add(it.optString(j, "")) }
                val ll = mutableListOf<String>()
                o.optJSONArray("logPerubahan")?.let { for (j in 0 until it.length()) ll.add(it.optString(j, "")) }
                val cl = mutableListOf<String>()
                o.optJSONArray("riwayatCicilan")?.let { for (j in 0 until it.length()) cl.add(it.optString(j, "")) }
                val total = o.optInt("total", 0)
                val status = o.optString("status", "belum_bayar")
                list.add(
                    Tagihan(
                        o.optString("id", ""), o.optString("pelangganId", ""), o.optString("periode", ""),
                        o.optInt("meterLama", 0), o.optInt("meterBaru", 0), o.optInt("kubik", 0),
                        o.optInt("tarifDipakai", 0), o.optInt("subtotal", 0), o.optInt("abudemen", 0),
                        o.optInt("denda", 0), total, status,
                        o.optInt("jumlahDibayar", if (status == "lunas") total else 0),
                        o.optString("tanggalCatat", ""),
                        if (o.has("tanggalBayar") && !o.isNull("tanggalBayar")) o.getString("tanggalBayar") else null,
                        dl, ll, cl,
                        o.optString("fotoPath", null)
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun setTagihanList(list: List<Tagihan>) {
        try {
            val arr = JSONArray()
            list.forEach { t ->
                val o = JSONObject()
                o.put("id", t.id); o.put("pelangganId", t.pelangganId); o.put("periode", t.periode)
                o.put("meterLama", t.meterLama); o.put("meterBaru", t.meterBaru); o.put("kubik", t.kubik)
                o.put("tarifDipakai", t.tarifDipakai); o.put("subtotal", t.subtotal)
                o.put("abudemen", t.abudemen); o.put("denda", t.denda); o.put("total", t.total)
                o.put("status", t.status); o.put("jumlahDibayar", t.jumlahDibayar)
                o.put("tanggalCatat", t.tanggalCatat)
                o.put("tanggalBayar", t.tanggalBayar ?: JSONObject.NULL)
                val da = JSONArray(); t.detailPerhitungan.forEach { da.put(it) }; o.put("detailPerhitungan", da)
                val la = JSONArray(); t.logPerubahan.forEach { la.put(it) }; o.put("logPerubahan", la)
                val ca = JSONArray(); t.riwayatCicilan.forEach { ca.put(it) }; o.put("riwayatCicilan", ca)
                o.put("fotoPath", t.fotoPath ?: JSONObject.NULL)
                arr.put(o)
            }
            prefs.edit().putString("tagihan_list", arr.toString()).apply()
        } catch (e: Exception) {
        }
    }

    fun tambahTagihan(t: Tagihan) {
        val l = getTagihanList().toMutableList(); l.add(t); setTagihanList(l)
    }

    fun updateTagihan(t: Tagihan) {
        setTagihanList(getTagihanList().map { if (it.id == t.id) t else it })
    }

    fun hapusTagihan(id: String) {
        setTagihanList(getTagihanList().filter { it.id != id })
    }

    fun getTagihanById(id: String): Tagihan? = getTagihanList().find { it.id == id }
    fun getTagihanByPelanggan(pid: String) = getTagihanList().filter { it.pelangganId == pid }.sortedByDescending { it.periode }
    fun getTagihanByPeriode(p: String) = getTagihanList().filter { it.periode == p }
    fun getTagihanByPelangganDanPeriode(pid: String, p: String) = getTagihanList().find { it.pelangganId == pid && it.periode == p }

    fun generateTagihanId(): String = "TAG_${String.format("%04d", getTagihanList().size + 1)}"

    fun getMeteranTerakhir(pid: String): Int {
        val l = getTagihanByPelanggan(pid)
        return if (l.isNotEmpty()) l.first().meterBaru else getPelangganList().find { it.id == pid }?.meterAwal ?: 0
    }

    fun sudahDitagih(pid: String, p: String) = getTagihanList().any { it.pelangganId == pid && it.periode == p }

    fun tambahLogPerubahan(tid: String, pesan: String) {
        val t = getTagihanById(tid) ?: return
        val ts = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val nl = t.logPerubahan.toMutableList()
        nl.add("[$ts] $pesan")
        updateTagihan(t.copy(logPerubahan = nl))
    }

    fun bayarCicilanTagihan(tid: String, nominal: Int) {
        val t = getTagihanById(tid) ?: return
        val sisa = t.total - t.jumlahDibayar
        val efektif = minOf(nominal, sisa)
        val totalBaru = t.jumlahDibayar + efektif
        val status = if (totalBaru >= t.total) "lunas" else "belum_bayar"
        val ts = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val nr = t.riwayatCicilan.toMutableList()
        nr.add("[$ts] Bayar: ${formatRupiah(efektif)}")
        val tgl = if (status == "lunas") SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()) else t.tanggalBayar
        updateTagihan(t.copy(jumlahDibayar = totalBaru, status = status, tanggalBayar = tgl, riwayatCicilan = nr))
        tambahLogPerubahan(tid, "Cicilan: ${formatRupiah(efektif)} (Sisa: ${formatRupiah(t.total - totalBaru)})")
    }

    // ===== PENGELUARAN =====
    fun getSaldoAwal() = prefs.getInt("SALDO_AWAL", 0)
    fun saveSaldoAwal(n: Int) { prefs.edit().putInt("SALDO_AWAL", n).apply() }

    fun getPengeluaranList(): List<Pengeluaran> {
        val json = prefs.getString("KEY_PENGELUARAN_LIST", "") ?: ""
        if (json.isEmpty()) return emptyList()
        return try {
            val arr = JSONArray(json)
            val l = mutableListOf<Pengeluaran>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                l.add(
                    Pengeluaran(
                        o.optString("id", System.currentTimeMillis().toString()),
                        o.optString("tanggal", ""),
                        o.optInt("nominal", 0),
                        o.optString("kategori", ""),
                        o.optString("keterangan", "")
                    )
                )
            }
            l
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addPengeluaran(p: Pengeluaran) {
        val l = getPengeluaranList().toMutableList()
        l.add(0, p)
        try {
            val arr = JSONArray()
            l.forEach { o ->
                val obj = JSONObject()
                obj.put("id", o.id); obj.put("tanggal", o.tanggal); obj.put("nominal", o.nominal)
                obj.put("kategori", o.kategori); obj.put("keterangan", o.keterangan)
                arr.put(obj)
            }
            prefs.edit().putString("KEY_PENGELUARAN_LIST", arr.toString()).apply()
        } catch (e: Exception) {
        }
    }

    fun deletePengeluaran(id: String) {
        val l = getPengeluaranList().filter { it.id != id }
        try {
            val arr = JSONArray()
            l.forEach { o ->
                val obj = JSONObject()
                obj.put("id", o.id); obj.put("tanggal", o.tanggal); obj.put("nominal", o.nominal)
                obj.put("kategori", o.kategori); obj.put("keterangan", o.keterangan)
                arr.put(obj)
            }
            prefs.edit().putString("KEY_PENGELUARAN_LIST", arr.toString()).apply()
        } catch (e: Exception) {
        }
    }

    fun updatePengeluaran(updated: Pengeluaran) {
        val l = getPengeluaranList().map { if (it.id == updated.id) updated else it }
        try {
            val arr = JSONArray()
            l.forEach { o ->
                val obj = JSONObject()
                obj.put("id", o.id); obj.put("tanggal", o.tanggal); obj.put("nominal", o.nominal)
                obj.put("kategori", o.kategori); obj.put("keterangan", o.keterangan)
                arr.put(obj)
            }
            prefs.edit().putString("KEY_PENGELUARAN_LIST", arr.toString()).apply()
        } catch (e: Exception) {
        }
    }

    fun getTotalPemasukan() = getTagihanList().sumOf { it.jumlahDibayar }
    fun getTotalPengeluaran() = getPengeluaranList().sumOf { it.nominal }

    // ===== HITUNG TAGIHAN (SUPPORT 3 TIER + DETAIL ABUDMEN/DENDA) =====
    fun hitungTagihan(kubik: Int, kategoriId: String = "warga"): HitungResult {
        val idLang = isIndonesian()
        val mode = getTarifMode()
        var tarifDipakai = 0
        var subtotal = 0
        val detail = mutableListOf<String>()

        when (mode) {
            "flat" -> {
                tarifDipakai = getTarifFlat()
                subtotal = kubik * tarifDipakai
                detail.add("$kubik m³ × ${formatRupiah(tarifDipakai)} = ${formatRupiah(subtotal)}")
            }
            "bertingkat" -> {
                val tiers = getTarifBertingkat().sortedBy { it.batasAtas }
                var sisa = kubik
                var bawah = 0
                for (t in tiers) {
                    val k = minOf(sisa, t.batasAtas - bawah)
                    if (k > 0) {
                        val s = k * t.harga
                        subtotal += s
                        tarifDipakai = t.harga
                        detail.add("$k m³ × ${formatRupiah(t.harga)} = ${formatRupiah(s)}")
                        sisa -= k
                        bawah = t.batasAtas
                    }
                    if (sisa <= 0) break
                }
            }
            "khusus" -> {
                val kat = getKategoriById(kategoriId)
                if (kat != null) {
                    when (kat.mode) {
                        "flat" -> {
                            tarifDipakai = kat.tarifFlat
                            subtotal = kubik * tarifDipakai
                            detail.add("$kubik m³ × ${formatRupiah(tarifDipakai)} = ${formatRupiah(subtotal)}")
                        }
                        "2tier", "tier" -> {
                            if (kubik <= kat.tier1Batas) {
                                tarifDipakai = kat.tier1Harga
                                subtotal = kubik * kat.tier1Harga
                                detail.add("$kubik m³ × ${formatRupiah(kat.tier1Harga)} = ${formatRupiah(subtotal)}")
                            } else {
                                val s = kubik - kat.tier1Batas
                                val s1 = kat.tier1Batas * kat.tier1Harga
                                val s2 = s * kat.tier2Harga
                                subtotal = s1 + s2
                                tarifDipakai = kat.tier2Harga
                                detail.add("${kat.tier1Batas} m³ × ${formatRupiah(kat.tier1Harga)} = ${formatRupiah(s1)}")
                                detail.add("$s m³ × ${formatRupiah(kat.tier2Harga)} = ${formatRupiah(s2)}")
                            }
                        }
                        "3tier" -> {
                            if (kubik <= kat.tier1Batas) {
                                tarifDipakai = kat.tier1Harga
                                subtotal = kubik * kat.tier1Harga
                                detail.add("$kubik m³ × ${formatRupiah(kat.tier1Harga)} = ${formatRupiah(subtotal)}")
                            } else if (kubik <= kat.tier2Batas) {
                                val s1 = kat.tier1Batas * kat.tier1Harga
                                val s2 = (kubik - kat.tier1Batas) * kat.tier2Harga
                                subtotal = s1 + s2
                                tarifDipakai = kat.tier2Harga
                                detail.add("${kat.tier1Batas} m³ × ${formatRupiah(kat.tier1Harga)} = ${formatRupiah(s1)}")
                                detail.add("${kubik - kat.tier1Batas} m³ × ${formatRupiah(kat.tier2Harga)} = ${formatRupiah(s2)}")
                            } else {
                                val s1 = kat.tier1Batas * kat.tier1Harga
                                val s2 = (kat.tier2Batas - kat.tier1Batas) * kat.tier2Harga
                                val s3 = (kubik - kat.tier2Batas) * kat.tier3Harga
                                subtotal = s1 + s2 + s3
                                tarifDipakai = kat.tier3Harga
                                detail.add("${kat.tier1Batas} m³ × ${formatRupiah(kat.tier1Harga)} = ${formatRupiah(s1)}")
                                detail.add("${kat.tier2Batas - kat.tier1Batas} m³ × ${formatRupiah(kat.tier2Harga)} = ${formatRupiah(s2)}")
                                detail.add("${kubik - kat.tier2Batas} m³ × ${formatRupiah(kat.tier3Harga)} = ${formatRupiah(s3)}")
                            }
                        }
                        else -> {
                            tarifDipakai = 3500
                            subtotal = kubik * tarifDipakai
                            detail.add("$kubik m³ × ${formatRupiah(tarifDipakai)} = ${formatRupiah(subtotal)}")
                        }
                    }
                } else {
                    tarifDipakai = 3500
                    subtotal = kubik * tarifDipakai
                    detail.add("$kubik m³ × ${formatRupiah(tarifDipakai)} = ${formatRupiah(subtotal)}")
                }
            }
        }

        val ab = getAbudemen()
        val dn = 0

        if (ab > 0) {
            val lblAbudemen = if (idLang) {
                context.getString(R.string.dm_lbl_abudemen_id)
            } else {
                context.getString(R.string.dm_lbl_abudemen_en)
            }
            detail.add("$lblAbudemen: ${formatRupiah(ab)}")
        }

        return HitungResult(tarifDipakai, subtotal, ab, dn, subtotal + ab + dn, detail)
    }

    // ===== CETAK STRUK =====
    fun generateTextStruk(tagihan: Tagihan, pelanggan: Pelanggan, namaPamsimas: String, whatsappLayanan: String): String {
        val idLang = isIndonesian()
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val statusText = if (tagihan.status == "lunas") {
            if (idLang) context.getString(R.string.dm_status_paid_id) else context.getString(R.string.dm_status_paid_en)
        } else {
            if (idLang) context.getString(R.string.dm_status_unpaid_id) else context.getString(R.string.dm_status_unpaid_en)
        }
        val katNama = getNamaKategoriById(pelanggan.kategoriId)
        val gt = "========================"
        val gi = "------------------------"

        fun ct(t: String): String {
            val c = t.replace("*", "")
            if (c.length >= 26) return t
            val p = (26 - c.length) / 2
            return " ".repeat(p) + t + " ".repeat(26 - c.length - p)
        }

        val sb = StringBuilder()
        if (!isActivated() && !isTrialActive()) {
            val demoBanner = if (idLang) context.getString(R.string.dm_demo_banner_id) else context.getString(R.string.dm_demo_banner_en)
            sb.appendLine(gt)
            sb.appendLine(ct(demoBanner))
            sb.appendLine(gt)
            sb.appendLine()
        }

        val receiptTitle = if (idLang) context.getString(R.string.dm_receipt_title_id) else context.getString(R.string.dm_receipt_title_en)
        sb.appendLine(gt)
        if (namaPamsimas.isNotBlank()) sb.appendLine(ct("*${namaPamsimas.trim()}*"))
        if (whatsappLayanan.isNotBlank()) sb.appendLine(ct("WA: ${whatsappLayanan.trim()}"))
        sb.appendLine(ct(receiptTitle))
        sb.appendLine(gt)
        sb.appendLine()

        val lblDate = if (idLang) context.getString(R.string.dm_lbl_date_id) else context.getString(R.string.dm_lbl_date_en)
        val lblPeriod = if (idLang) context.getString(R.string.dm_lbl_period_id) else context.getString(R.string.dm_lbl_period_en)
        val lblTx = if (idLang) context.getString(R.string.dm_lbl_tx_id) else context.getString(R.string.dm_lbl_tx_en)

        sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$s", lblDate, sdf.format(Date())))
        sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$s", lblPeriod, formatPeriode(tagihan.periode)))
        sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$s", lblTx, tagihan.id))
        sb.appendLine()

        val lblName = if (idLang) context.getString(R.string.dm_lbl_name_id) else context.getString(R.string.dm_lbl_name_en)
        val lblAddress = if (idLang) context.getString(R.string.dm_lbl_address_id) else context.getString(R.string.dm_lbl_address_en)
        val lblMeterNo = if (idLang) context.getString(R.string.dm_lbl_meter_no_id) else context.getString(R.string.dm_lbl_meter_no_en)
        val lblCategory = if (idLang) context.getString(R.string.dm_lbl_category_id) else context.getString(R.string.dm_lbl_category_en)

        sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$s", lblName, pelanggan.nama))
        sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$s", lblAddress, pelanggan.alamat))
        sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$s", lblMeterNo, pelanggan.noMeter))
        sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$s", lblCategory, katNama))
        sb.appendLine()

        val lblOldMeter = if (idLang) context.getString(R.string.dm_lbl_old_meter_id) else context.getString(R.string.dm_lbl_old_meter_en)
        val lblNewMeter = if (idLang) context.getString(R.string.dm_lbl_new_meter_id) else context.getString(R.string.dm_lbl_new_meter_en)
        val lblUsage = if (idLang) context.getString(R.string.dm_lbl_usage_id) else context.getString(R.string.dm_lbl_usage_en)

        sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$d m³", lblOldMeter, tagihan.meterLama))
        sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$d m³", lblNewMeter, tagihan.meterBaru))
        sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$d m³", lblUsage, tagihan.kubik))
        sb.appendLine()

        val lblCalcDetail = if (idLang) context.getString(R.string.dm_lbl_calc_detail_id) else context.getString(R.string.dm_lbl_calc_detail_en)
        sb.appendLine(lblCalcDetail)
        val lblAbudemen = if (idLang) {
            context.getString(R.string.dm_lbl_abudemen_id)
        } else {
            context.getString(R.string.dm_lbl_abudemen_en)
        }
        tagihan.detailPerhitungan.forEach { detail ->
            val tampilDetail = if (!idLang && detail.startsWith("Abudemen", ignoreCase = true)) {
                detail.replaceFirst(Regex("(?i)^Abudemen"), lblAbudemen)
            } else {
                detail
            }
            sb.appendLine("  $tampilDetail")
        }

        val sudahAdaAbudemen = tagihan.detailPerhitungan.any { it.contains("Abudemen", ignoreCase = true) }
        if (tagihan.abudemen > 0 && !sudahAdaAbudemen) {
            sb.appendLine("  $lblAbudemen : ${formatRupiah(tagihan.abudemen)}")
        }

        val sudahAdaDenda = tagihan.detailPerhitungan.any { it.contains("Denda", ignoreCase = true) }
        if (tagihan.denda > 0 && !sudahAdaDenda) {
            val lblPenalty = if (idLang) context.getString(R.string.dm_lbl_penalty_id) else context.getString(R.string.dm_lbl_penalty_en)
            sb.appendLine("  $lblPenalty : ${formatRupiah(tagihan.denda)}")
        }

        val lblTotal = if (idLang) context.getString(R.string.dm_lbl_total_id) else context.getString(R.string.dm_lbl_total_en)
        sb.appendLine()
        sb.appendLine(gi)
        sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$s", lblTotal, formatRupiah(tagihan.total)))

        if (tagihan.jumlahDibayar > 0) {
            val lblPaidAmt = if (idLang) context.getString(R.string.dm_lbl_paid_amt_id) else context.getString(R.string.dm_lbl_paid_amt_en)
            val lblRemDebt = if (idLang) context.getString(R.string.dm_lbl_rem_debt_id) else context.getString(R.string.dm_lbl_rem_debt_en)
            sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$s", lblPaidAmt, formatRupiah(tagihan.jumlahDibayar)))
            sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$s", lblRemDebt, formatRupiah(tagihan.total - tagihan.jumlahDibayar)))
        }

        sb.appendLine(gi)
        sb.appendLine()

        val lblStatus = if (idLang) context.getString(R.string.dm_lbl_status_id) else context.getString(R.string.dm_lbl_status_en)
        sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$s", lblStatus, statusText))
        if (tagihan.tanggalBayar != null) {
            val lblPaidDate = if (idLang) context.getString(R.string.dm_lbl_paid_date_id) else context.getString(R.string.dm_lbl_paid_date_en)
            sb.appendLine(String.format(Locale.getDefault(), "%1\$s : %2\$s", lblPaidDate, formatTanggal(tagihan.tanggalBayar)))
        }
        sb.appendLine()

        val thanksLine1 = if (idLang) context.getString(R.string.dm_thanks_1_id) else context.getString(R.string.dm_thanks_1_en)
        val thanksLine2 = if (idLang) context.getString(R.string.dm_thanks_2_id) else context.getString(R.string.dm_thanks_2_en)
        sb.appendLine(gt)
        sb.appendLine(ct(thanksLine1))
        sb.appendLine(ct(thanksLine2))
        sb.appendLine(gt)

        return sb.toString()
    }

    // ===== FUNGSI UTILITAS =====
    fun formatRupiah(angka: Int): String {
        val lang = Locale.getDefault().language.lowercase(Locale.ROOT)
        val isId = lang == "in" || lang == "id"
        return if (isId) {
            "Rp ${String.format(Locale("id", "ID"), "%,d", angka).replace(",", ".")}"
        } else {
            "$ ${String.format(Locale.US, "%,d", angka)}"
        }
    }

    fun formatTanggal(tanggal: String): String {
        return try {
            val p = tanggal.split("-")
            if (p.size == 3) "${p[2]}/${p[1]}/${p[0]}" else tanggal
        } catch (e: Exception) {
            tanggal
        }
    }

    fun formatPeriode(periode: String): String {
        val bl = if (isIndonesian()) {
            listOf(
                context.getString(R.string.dm_month_1_id), context.getString(R.string.dm_month_2_id),
                context.getString(R.string.dm_month_3_id), context.getString(R.string.dm_month_4_id),
                context.getString(R.string.dm_month_5_id), context.getString(R.string.dm_month_6_id),
                context.getString(R.string.dm_month_7_id), context.getString(R.string.dm_month_8_id),
                context.getString(R.string.dm_month_9_id), context.getString(R.string.dm_month_10_id),
                context.getString(R.string.dm_month_11_id), context.getString(R.string.dm_month_12_id)
            )
        } else {
            listOf(
                context.getString(R.string.dm_month_1_en), context.getString(R.string.dm_month_2_en),
                context.getString(R.string.dm_month_3_en), context.getString(R.string.dm_month_4_en),
                context.getString(R.string.dm_month_5_en), context.getString(R.string.dm_month_6_en),
                context.getString(R.string.dm_month_7_en), context.getString(R.string.dm_month_8_en),
                context.getString(R.string.dm_month_9_en), context.getString(R.string.dm_month_10_en),
                context.getString(R.string.dm_month_11_en), context.getString(R.string.dm_month_12_en)
            )
        }
        return try {
            val p = periode.split("-")
            if (p.size == 2) {
                val idx = (p[1].toIntOrNull()?.minus(1) ?: 0).coerceIn(0, 11)
                "${bl[idx]} ${p[0]}"
            } else {
                periode
            }
        } catch (e: Exception) {
            periode
        }
    }

    enum class ActivationType(val packageName: String, val prefix: String, val days: Long) {
        MONTHLY("1MONTH", "1B-", 30L),
        SEMESTER("6MONTH", "6M-", 180L),
        YEARLY("1YEAR", "1Y-", 365L),
        LIFETIME("LIFETIME", "LF-", 0L)
    }

    private fun getSecretPrefix(): String = charArrayOf(80.toChar(), 79.toChar(), 83.toChar(), 45.toChar()).concatToString()
    private fun getSecretMiddle(): String = charArrayOf(45.toChar(), 50.toChar(), 48.toChar(), 50.toChar(), 54.toChar(), 45.toChar(), 70.toChar(), 68.toChar(), 76.toChar(), 45.toChar()).concatToString()

    private val OFFICIAL_SIG_HASH = "64ac0eaf8a4536829ce9b518eb2255cd8615c2ca455df91f0d97a62864f8e6fb"

    @Suppress("DEPRECATION")
    fun isAppTampered(): Boolean {
        if (OFFICIAL_SIG_HASH == "ISI_DENGAN_SHA256_KEYSTORE_ANDA_NANTI") return false
        return try {
            val pm = context.packageManager
            val pkgInfo = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                pm.getPackageInfo(context.packageName, android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                pm.getPackageInfo(context.packageName, android.content.pm.PackageManager.GET_SIGNATURES)
            }
            val signatures = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                pkgInfo.signingInfo?.apkContentsSigners
            } else {
                pkgInfo.signatures
            }
            val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return true
            val currentHash = java.security.MessageDigest.getInstance("SHA-256").digest(certBytes)
                .joinToString("") { "%02x".format(it) }
            currentHash != OFFICIAL_SIG_HASH
        } catch (e: Exception) {
            true
        }
    }

    fun generateExpectedPin(packageType: String): String {
        try {
            val deviceId = getDeviceId()
            val reversedId = deviceId.trim().uppercase().reversed()
            val rawString = "${getSecretPrefix()}$reversedId${getSecretMiddle()}$packageType"
            val bytes = java.security.MessageDigest.getInstance("SHA-256").digest(rawString.toByteArray())
            val fullHash = bytes.joinToString("") { "%02x".format(it) }.uppercase()
            val pinCode = StringBuilder().apply {
                append(fullHash[2]); append(fullHash[7]); append(fullHash[12])
                append(fullHash[17]); append(fullHash[22]); append(fullHash[27])
            }.toString()
            val prefix = when (packageType) {
                "1MONTH" -> "1B-"
                "6MONTH" -> "6M-"
                "1YEAR" -> "1Y-"
                "LIFETIME" -> "LF-"
                else -> "??"
            }
            return prefix + pinCode
        } catch (e: Exception) {
            return "ERROR"
        }
    }

    fun verifyPin(packageType: String, inputPin: String): Boolean {
        val expectedPin = generateExpectedPin(packageType)
        return inputPin.trim().uppercase() == expectedPin
    }

    fun activatePro(packageType: String, pin: String) {
        if (isAppTampered()) return
        if (!verifyPin(packageType, pin)) return

        val now = System.currentTimeMillis()
        val expiryDate: Long = when (packageType) {
            "1MONTH" -> {
                val cal = java.util.Calendar.getInstance(); cal.add(java.util.Calendar.MONTH, 1); cal.timeInMillis
            }
            "6MONTH" -> {
                val cal = java.util.Calendar.getInstance(); cal.add(java.util.Calendar.MONTH, 6); cal.timeInMillis
            }
            "1YEAR" -> {
                val cal = java.util.Calendar.getInstance(); cal.add(java.util.Calendar.YEAR, 1); cal.timeInMillis
            }
            "LIFETIME" -> 0L
            else -> 0L
        }

        val deviceId = getDeviceId()
        val seal = java.security.MessageDigest.getInstance("SHA-256")
            .digest("$deviceId|$expiryDate|$packageType".toByteArray())
            .joinToString("") { "%02x".format(it) }

        prefs.edit().apply {
            putBoolean("IS_ACTIVATED", true)
            putString("ACTIVATION_TYPE", packageType)
            putString("ACTIVATION_CODE", pin.trim().uppercase())
            putLong("ACTIVATION_TIME", now)
            putLong("EXPIRY_DATE", expiryDate)
            putString("ACTIVATION_SEAL", seal)
            apply()
        }
    }

    fun isActivated(): Boolean {
        if (isAppTampered()) return false
        if (!prefs.getBoolean("IS_ACTIVATED", false)) return false

        val expiryDate = prefs.getLong("EXPIRY_DATE", 0L)
        val packageType = prefs.getString("ACTIVATION_TYPE", "LIFETIME") ?: "LIFETIME"
        val savedSeal = prefs.getString("ACTIVATION_SEAL", "") ?: ""

        val deviceId = getDeviceId()
        val expectedSeal = java.security.MessageDigest.getInstance("SHA-256")
            .digest("$deviceId|$expiryDate|$packageType".toByteArray())
            .joinToString("") { "%02x".format(it) }

        if (savedSeal.isNotEmpty() && savedSeal != expectedSeal) return false

        if (expiryDate == 0L) return true
        return System.currentTimeMillis() < expiryDate
    }

    fun getActivationType(): String {
        return prefs.getString("ACTIVATION_TYPE", "LIFETIME") ?: "LIFETIME"
    }

    fun getActivationTypeName(): String {
        val idLang = isIndonesian()
        return when (getActivationType()) {
            "1MONTH" -> if (idLang) context.getString(R.string.dm_act_1m_id) else context.getString(R.string.dm_act_1m_en)
            "6MONTH" -> if (idLang) context.getString(R.string.dm_act_6m_id) else context.getString(R.string.dm_act_6m_en)
            "1YEAR" -> if (idLang) context.getString(R.string.dm_act_1y_id) else context.getString(R.string.dm_act_1y_en)
            "LIFETIME" -> if (idLang) context.getString(R.string.dm_act_life_id) else context.getString(R.string.dm_act_life_en)
            else -> if (idLang) context.getString(R.string.dm_act_life_id) else context.getString(R.string.dm_act_life_en)
        }
    }

    fun getExpiryDate(): Long {
        return prefs.getLong("EXPIRY_DATE", 0L)
    }

    fun getDaysUntilExpiry(): Int {
        if (!isActivated()) return 0
        val expiryDate = getExpiryDate()
        if (expiryDate == 0L) return 9999
        val daysLeft = ((expiryDate - System.currentTimeMillis()) / (1000 * 60 * 60 * 24)).toInt()
        return maxOf(0, daysLeft)
    }

    fun isActivationExpired(): Boolean {
        if (!isActivated()) return false
        val expiryDate = getExpiryDate()
        if (expiryDate == 0L) return false
        return System.currentTimeMillis() > expiryDate
    }

    fun isExpiringSoon(): Boolean {
        if (!isActivated()) return false
        val daysLeft = getDaysUntilExpiry()
        return daysLeft in 1..7
    }

    fun isTrialActive(): Boolean {
        if (isActivated()) return false
        val firstInstall = getFirstInstallDate()
        if (firstInstall == 0L) return true
        val daysPassed = (System.currentTimeMillis() - firstInstall) / (1000 * 60 * 60 * 24)
        return daysPassed < 30
    }

    fun getDaysRemaining(): Int {
        if (isActivated()) return 999
        val firstInstall = getFirstInstallDate()
        if (firstInstall == 0L) return 30
        val daysPassed = ((System.currentTimeMillis() - firstInstall) / (1000 * 60 * 60 * 24)).toInt()
        return maxOf(0, 30 - daysPassed)
    }

    fun shouldShowWatermark(): Boolean = !isActivated() && !isTrialActive()

    fun resetTrialToNormal() {
        prefs.edit().apply {
            remove("first_install_date")
            remove("IS_ACTIVATED")
            remove("ACTIVATION_TYPE")
            remove("ACTIVATION_CODE")
            remove("ACTIVATION_TIME")
            remove("EXPIRY_DATE")
            remove("ACTIVATION_SEAL")
            apply()
        }
    }

    fun resetActivation() {
        prefs.edit().apply {
            remove("IS_ACTIVATED")
            remove("ACTIVATION_TYPE")
            remove("ACTIVATION_CODE")
            remove("ACTIVATION_TIME")
            remove("EXPIRY_DATE")
            remove("ACTIVATION_SEAL")
            apply()
        }
    }

    fun getFirstInstallDate(): Long {
        val s = prefs.getLong("first_install_date", 0L)
        if (s == 0L) {
            val n = System.currentTimeMillis()
            prefs.edit().putLong("first_install_date", n).apply()
            return n
        }
        return s
    }

    fun getAdminPassword(): String {
        return prefs.getString("ADMIN_PASSWORD", "1234") ?: "1234"
    }

    fun setAdminPassword(newPassword: String) {
        prefs.edit().putString("ADMIN_PASSWORD", newPassword).apply()
    }
}