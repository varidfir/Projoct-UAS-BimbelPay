package com.example.bimbelpay

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

class DetailPembayaranActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase

    private var pembayaranId: Int = -1
    private var pembayaranLama: PembayaranEntity? = null

    private var siswaId: Int = -1
    private var bulanPembayaran: String = ""
    private var tahunPembayaran: Int = 0

    private lateinit var btnEdit: Button
    private lateinit var btnHapus: Button
    private lateinit var btnTambah: Button
    private lateinit var btnUnduhKuitansi: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(107, 53, 197)
        window.navigationBarColor = Color.BLACK

        setContentView(R.layout.activity_detail_pembayaran)

        database = AppDatabase.getDatabase(this)

        pembayaranId = intent.getIntExtra("pembayaran_id", -1)
        siswaId = intent.getIntExtra("siswa_id", -1)

        bulanPembayaran = intent.getStringExtra("bulan") ?: ""
        tahunPembayaran = intent.getStringExtra("tahun")
            ?.toIntOrNull() ?: 0

        btnEdit = findViewById(R.id.btnEditPembayaran)
        btnHapus = findViewById(R.id.btnHapusPembayaran)
        btnTambah = findViewById(R.id.btnTambahPembayaran)
        btnUnduhKuitansi = findViewById(R.id.btnUnduhKuitansi)

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        btnEdit.setOnClickListener {
            bukaEditPembayaran()
        }

        btnHapus.setOnClickListener {
            tampilkanKonfirmasiHapus()
        }

        btnTambah.setOnClickListener {
            bukaTambahPembayaran()
        }

        btnUnduhKuitansi.setOnClickListener {
            bukaPratinjauKuitansi()
        }

        if (pembayaranId > 0) {
            tampilkanTombolLunas()
            muatDetailPembayaran()
        } else {
            tampilkanTombolBelumBayar()
            tampilkanDataDariIntent()
        }
    }

    // TOMBOL UNTUK PEMBAYARAN LUNAS
    private fun tampilkanTombolLunas() {
        btnEdit.visibility = View.VISIBLE
        btnHapus.visibility = View.VISIBLE
        btnTambah.visibility = View.GONE
        btnUnduhKuitansi.visibility = View.VISIBLE

        btnEdit.isEnabled = true
        btnHapus.isEnabled = true
        btnUnduhKuitansi.isEnabled = true
    }

    // TOMBOL UNTUK PEMBAYARAN BELUM BAYAR
    private fun tampilkanTombolBelumBayar() {
        btnEdit.visibility = View.GONE
        btnHapus.visibility = View.GONE
        btnTambah.visibility = View.VISIBLE
        btnUnduhKuitansi.visibility = View.GONE
    }

    // MENAMPILKAN DATA DARI INTENT
    private fun tampilkanDataDariIntent() {
        findViewById<TextView>(R.id.tvNamaSiswa).text =
            intent.getStringExtra("nama") ?: "Belum tersedia"

        findViewById<TextView>(R.id.tvBulan).text =
            bulanPembayaran.ifEmpty { "Belum tersedia" }

        findViewById<TextView>(R.id.tvTahun).text =
            if (tahunPembayaran > 0) {
                tahunPembayaran.toString()
            } else {
                "Belum tersedia"
            }

        findViewById<TextView>(R.id.tvJumlah).text =
            intent.getStringExtra("jumlah") ?: "Belum tersedia"

        findViewById<TextView>(R.id.tvTanggal).text =
            intent.getStringExtra("tanggal") ?: "Belum tersedia"

        findViewById<TextView>(R.id.tvMetodePembayaran).text =
            intent.getStringExtra("metode") ?: "Belum tersedia"

        findViewById<TextView>(R.id.tvStatusPembayaran).text =
            "Belum Bayar"
    }

    // MEMUAT DETAIL PEMBAYARAN DARI ROOM
    private fun muatDetailPembayaran() {
        lifecycleScope.launch {
            try {
                val hasil = withContext(Dispatchers.IO) {
                    val pembayaran = database.pembayaranDao()
                        .getPembayaranById(pembayaranId)

                    if (pembayaran == null) {
                        null
                    } else {
                        val siswa = database.siswaDao()
                            .getSiswaById(pembayaran.siswaId)

                        Pair(pembayaran, siswa)
                    }
                }

                if (hasil == null) {
                    Toast.makeText(
                        this@DetailPembayaranActivity,
                        "Data pembayaran tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                    return@launch
                }

                val pembayaran = hasil.first
                val siswa = hasil.second

                pembayaranLama = pembayaran
                siswaId = pembayaran.siswaId
                bulanPembayaran = pembayaran.bulan
                tahunPembayaran = pembayaran.tahun

                val formatRupiah =
                    NumberFormat.getCurrencyInstance(
                        Locale("id", "ID")
                    ).apply {
                        maximumFractionDigits = 0
                    }

                findViewById<TextView>(R.id.tvNamaSiswa).text =
                    siswa?.nama ?: "Siswa tidak ditemukan"

                findViewById<TextView>(R.id.tvBulan).text =
                    pembayaran.bulan

                findViewById<TextView>(R.id.tvTahun).text =
                    pembayaran.tahun.toString()

                findViewById<TextView>(R.id.tvJumlah).text =
                    formatRupiah.format(pembayaran.jumlah)

                findViewById<TextView>(R.id.tvTanggal).text =
                    pembayaran.tanggal

                findViewById<TextView>(R.id.tvMetodePembayaran).text =
                    pembayaran.metode

                findViewById<TextView>(R.id.tvStatusPembayaran).text =
                    "Lunas"

                tampilkanTombolLunas()

            } catch (e: Exception) {
                Toast.makeText(
                    this@DetailPembayaranActivity,
                    "Gagal memuat detail: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // MEMBUKA FORM TAMBAH PEMBAYARAN
    private fun bukaTambahPembayaran() {
        if (siswaId <= 0) {
            Toast.makeText(
                this,
                "ID siswa tidak ditemukan. Silakan periksa data dari halaman sebelumnya.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val tambahIntent = Intent(
            this,
            TambahPembayaranActivity::class.java
        )

        tambahIntent.putExtra("siswa_id", siswaId)

        startActivityForResult(tambahIntent, 200)
    }

    // MEMBUKA FORM EDIT PEMBAYARAN
    private fun bukaEditPembayaran() {
        if (pembayaranLama == null) {
            Toast.makeText(
                this,
                "Data pembayaran belum tersedia",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val pembayaran = pembayaranLama!!

        val editIntent = Intent(
            this,
            EditPembayaranActivity::class.java
        )

        editIntent.putExtra("pembayaran_id", pembayaran.id)

        editIntent.putExtra(
            "nama",
            findViewById<TextView>(R.id.tvNamaSiswa).text.toString()
        )

        editIntent.putExtra("bulan", pembayaran.bulan)
        editIntent.putExtra("tahun", pembayaran.tahun.toString())
        editIntent.putExtra("jumlah", pembayaran.jumlah.toString())
        editIntent.putExtra("tanggal", pembayaran.tanggal)
        editIntent.putExtra("metode", pembayaran.metode)

        startActivityForResult(editIntent, 100)
    }

    // KONFIRMASI HAPUS PEMBAYARAN
    private fun tampilkanKonfirmasiHapus() {
        val pembayaran = pembayaranLama ?: return

        AlertDialog.Builder(this)
            .setTitle("Hapus Pembayaran")
            .setMessage(
                "Apakah Anda yakin ingin menghapus catatan pembayaran ini?"
            )
            .setPositiveButton("Hapus") { _, _ ->
                hapusPembayaran(pembayaran)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // MENGHAPUS PEMBAYARAN
    private fun hapusPembayaran(pembayaran: PembayaranEntity) {
        btnHapus.isEnabled = false

        lifecycleScope.launch {
            try {
                val berhasil = withContext(Dispatchers.IO) {
                    database.pembayaranDao()
                        .hapusPembayaran(pembayaran)
                }

                if (berhasil > 0) {
                    Toast.makeText(
                        this@DetailPembayaranActivity,
                        "Pembayaran berhasil dihapus",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()
                } else {
                    btnHapus.isEnabled = true

                    Toast.makeText(
                        this@DetailPembayaranActivity,
                        "Pembayaran gagal dihapus",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                btnHapus.isEnabled = true

                Toast.makeText(
                    this@DetailPembayaranActivity,
                    "Terjadi kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // MEMUAT ULANG PEMBAYARAN SETELAH TAMBAH
    private fun muatPembayaranSetelahTambah() {
        if (
            siswaId <= 0 ||
            bulanPembayaran.isEmpty() ||
            tahunPembayaran <= 0
        ) {
            Toast.makeText(
                this,
                "Pembayaran berhasil disimpan",
                Toast.LENGTH_SHORT
            ).show()

            setResult(RESULT_OK)
            finish()
            return
        }

        lifecycleScope.launch {
            try {
                val pembayaran = withContext(Dispatchers.IO) {
                    database.pembayaranDao().getPembayaranBulanan(
                        siswaId = siswaId,
                        bulan = bulanPembayaran,
                        tahun = tahunPembayaran
                    )
                }

                if (pembayaran != null) {
                    pembayaranId = pembayaran.id

                    tampilkanTombolLunas()
                    muatDetailPembayaran()
                } else {
                    Toast.makeText(
                        this@DetailPembayaranActivity,
                        "Data pembayaran belum ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@DetailPembayaranActivity,
                    "Gagal memuat pembayaran: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // MEMBUKA HALAMAN PRATINJAU KUITANSI
    private fun bukaPratinjauKuitansi() {
        val pembayaran = pembayaranLama

        if (pembayaran == null) {
            Toast.makeText(
                this,
                "Data pembayaran belum tersedia",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val kuitansiIntent = Intent(
            this,
            KuitansiActivity::class.java
        )

        kuitansiIntent.putExtra(
            "pembayaran_id",
            pembayaran.id
        )

        startActivity(kuitansiIntent)
    }

    // HASIL DARI HALAMAN EDIT DAN TAMBAH PEMBAYARAN
    @Deprecated("Gunakan Activity Result API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK) {
            when (requestCode) {
                100 -> muatDetailPembayaran()
                200 -> muatPembayaranSetelahTambah()
            }
        }
    }
}
