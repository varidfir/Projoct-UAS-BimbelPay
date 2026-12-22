package com.example.bimbelpay

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var preferences: BimbelPreferences

    private lateinit var tvNamaBimbelHeader: TextView
    private lateinit var tvSloganBimbelHeader: TextView
    private lateinit var tvTotalSiswa: TextView
    private lateinit var tvPembayaranBulanIni: TextView
    private lateinit var tvBelumBayar: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(107, 53, 197)
        window.navigationBarColor = Color.BLACK

        setContentView(R.layout.activity_main)

        // Inisialisasi database dan preferences
        database = AppDatabase.getDatabase(this)
        preferences = BimbelPreferences(this)

        // Menghubungkan komponen Dashboard
        tvNamaBimbelHeader = findViewById(R.id.tvNamaBimbelHeader)
        tvSloganBimbelHeader = findViewById(R.id.tvSloganBimbelHeader)
        tvTotalSiswa = findViewById(R.id.tvTotalSiswa)
        tvPembayaranBulanIni = findViewById(R.id.tvPembayaranBulanIni)
        tvBelumBayar = findViewById(R.id.tvBelumBayar)

        val btnPengaturan = findViewById<View>(R.id.btnPengaturan)
        val menuDataSiswa = findViewById<View>(R.id.menuDataSiswa)
        val menuPembayaran = findViewById<View>(R.id.menuPembayaran)

        val navDashboard = findViewById<View>(R.id.navDashboard)
        val navSiswa = findViewById<View>(R.id.navSiswa)
        val navPembayaran = findViewById<View>(R.id.navPembayaran)

        // TOMBOL PENGATURAN
        btnPengaturan.setOnClickListener {
            startActivity(Intent(this, PengaturanActivity::class.java))
        }

        // MENU DATA SISWA
        menuDataSiswa.setOnClickListener {
            bukaDataSiswa()
        }

        // MENU PEMBAYARAN
        menuPembayaran.setOnClickListener {
            bukaPembayaran()
        }

        // BOTTOM NAVIGATION
        navDashboard.setOnClickListener {
            // Sudah berada di Dashboard
        }

        navSiswa.setOnClickListener {
            bukaDataSiswa()
        }

        navPembayaran.setOnClickListener {
            bukaPembayaran()
        }
    }

    override fun onResume() {
        super.onResume()

        // Perbarui nama & slogan tempat les di header
        tvNamaBimbelHeader.text = preferences.namaBimbel
        tvSloganBimbelHeader.text = preferences.sloganBimbel

        muatDataDashboard()
    }

    // Mengambil data Dashboard dari Room
    private fun muatDataDashboard() {

        lifecycleScope.launch {

            try {
                val hasil = withContext(Dispatchers.IO) {

                    val bulanSekarang = SimpleDateFormat(
                        "MMMM",
                        Locale("id", "ID")
                    ).format(Date())

                    val tahunSekarang =
                        SimpleDateFormat("yyyy", Locale.getDefault())
                            .format(Date())
                            .toInt()

                    // Mengambil seluruh data siswa
                    val daftarSiswa =
                        database.siswaDao().getSemuaSiswa()

                    val totalSiswa = daftarSiswa.size

                    // Menghitung total pemasukan bulan ini
                    val totalPembayaran =
                        database.pembayaranDao()
                            .getTotalPembayaran(
                                bulanSekarang,
                                tahunSekarang
                            )

                    // Menghitung siswa yang sudah membayar
                    val jumlahSudahBayar =
                        database.pembayaranDao()
                            .getJumlahSiswaSudahBayar(
                                bulanSekarang,
                                tahunSekarang
                            )

                    // Menghitung siswa yang belum membayar
                    val jumlahBelumBayar =
                        (totalSiswa - jumlahSudahBayar)
                            .coerceAtLeast(0)

                    Triple(
                        totalSiswa,
                        totalPembayaran,
                        jumlahBelumBayar
                    )
                }

                // Memperbarui tampilan Dashboard
                tvTotalSiswa.text = hasil.first.toString()

                val formatRupiah = NumberFormat.getCurrencyInstance(
                    Locale("id", "ID")
                ).apply {
                    maximumFractionDigits = 0
                }

                tvPembayaranBulanIni.text = formatRupiah.format(hasil.second)

                tvBelumBayar.text = hasil.third.toString()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun bukaDataSiswa() {
        val intent = Intent(this, SiswaActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
        }
        startActivity(intent)

        overridePendingTransition(
            R.anim.fade_in,
            R.anim.fade_out
        )
    }

    private fun bukaPembayaran() {
        val intent = Intent(this, PembayaranActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
        }
        startActivity(intent)

        overridePendingTransition(
            R.anim.fade_in,
            R.anim.fade_out
        )
    }
}
