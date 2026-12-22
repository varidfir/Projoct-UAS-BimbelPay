package com.example.bimbelpay

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class PembayaranActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var rvPembayaran: RecyclerView
    private lateinit var etSearchPembayaran: EditText
    private lateinit var tvTotalPembayaranMenu: TextView

    private var pembayaranAdapter: PembayaranAdapter? = null

    private var daftarPembayaran: List<Pembayaran> = emptyList()

    private val tambahPembayaranLauncher =
        registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts
                .StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                muatDataPembayaran()
            }
        }

    private val detailPembayaranLauncher =
        registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts
                .StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                muatDataPembayaran()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(107, 53, 197)
        window.navigationBarColor = Color.BLACK

        setContentView(R.layout.activity_pembayaran)

        database = AppDatabase.getDatabase(this)

        rvPembayaran = findViewById(R.id.rvPembayaran)
        etSearchPembayaran = findViewById(R.id.etSearchPembayaran)
        tvTotalPembayaranMenu =
            findViewById(R.id.tvTotalPembayaranMenu)

        rvPembayaran.layoutManager = LinearLayoutManager(this)

        // PENCARIAN PEMBAYARAN
        etSearchPembayaran.addTextChangedListener(
            object : android.text.TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    pembayaranAdapter?.filter(s.toString())
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) {
                }
            }
        )

        // TOMBOL KEMBALI
        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // BOTTOM NAVIGATION
        findViewById<View>(R.id.navDashboard).setOnClickListener {
            pindahMenu(MainActivity::class.java)
        }

        findViewById<View>(R.id.navSiswa).setOnClickListener {
            pindahMenu(SiswaActivity::class.java)
        }

        findViewById<View>(R.id.navPembayaran).setOnClickListener {
            // Sudah berada di halaman Pembayaran.
        }

        // TOMBOL TAMBAH PEMBAYARAN
        findViewById<Button>(R.id.btnTambahPembayaran)
            .setOnClickListener {
                tambahPembayaranLauncher.launch(
                    Intent(
                        this,
                        TambahPembayaranActivity::class.java
                    )
                )
            }
    }

    override fun onResume() {
        super.onResume()
        muatDataPembayaran()
    }

    // MEMUAT DATA PEMBAYARAN DARI ROOM
    private fun muatDataPembayaran() {
        lifecycleScope.launch {
            try {
                val hasil = withContext(Dispatchers.IO) {

                    val semuaSiswa =
                        database.siswaDao().getSemuaSiswa()

                    val kalender = Calendar.getInstance()

                    val bulanSekarang =
                        kalender.get(Calendar.MONTH)

                    val tahunSekarang =
                        kalender.get(Calendar.YEAR)

                    val daftarBulan = listOf(
                        "Januari",
                        "Februari",
                        "Maret",
                        "April",
                        "Mei",
                        "Juni",
                        "Juli",
                        "Agustus",
                        "September",
                        "Oktober",
                        "November",
                        "Desember"
                    )

                    val namaBulan = daftarBulan[bulanSekarang]

                    val formatRupiah =
                        NumberFormat.getCurrencyInstance(
                            Locale("id", "ID")
                        ).apply {
                            maximumFractionDigits = 0
                        }

                    // MENGAMBIL TOTAL PEMBAYARAN BULAN INI
                    val totalPembayaran =
                        database.pembayaranDao()
                            .getTotalPembayaran(
                                namaBulan,
                                tahunSekarang
                            )

                    val hasilPembayaran =
                        mutableListOf<Pembayaran>()

                    for (siswa in semuaSiswa) {

                        val pembayaran =
                            database.pembayaranDao()
                                .getPembayaranBulanan(
                                    siswaId = siswa.id,
                                    bulan = namaBulan,
                                    tahun = tahunSekarang
                                )

                        if (pembayaran != null) {

                            hasilPembayaran.add(
                                Pembayaran(
                                    nama = siswa.nama,
                                    bulan = pembayaran.bulan,
                                    tahun = pembayaran.tahun.toString(),
                                    jumlah = formatRupiah.format(
                                        pembayaran.jumlah
                                    ),
                                    tanggal = pembayaran.tanggal,
                                    metode = pembayaran.metode,
                                    status = "Lunas",
                                    id = pembayaran.id,
                                    siswaId = pembayaran.siswaId
                                )
                            )

                        } else {

                            hasilPembayaran.add(
                                Pembayaran(
                                    nama = siswa.nama,
                                    bulan = namaBulan,
                                    tahun = tahunSekarang.toString(),
                                    jumlah = formatRupiah.format(
                                        siswa.biayaLes
                                    ),
                                    tanggal = "-",
                                    metode = "-",
                                    status = "Belum Bayar",
                                    id = 0,
                                    siswaId = siswa.id
                                )
                            )
                        }
                    }

                    Pair(hasilPembayaran, totalPembayaran)
                }

                // MENAMPILKAN TOTAL PEMBAYARAN
                tvTotalPembayaranMenu.text =
                    NumberFormat.getCurrencyInstance(
                        Locale("id", "ID")
                    ).format(hasil.second)

                // MENAMPILKAN DAFTAR PEMBAYARAN
                daftarPembayaran = hasil.first

                pembayaranAdapter = PembayaranAdapter(
                    daftarPembayaran
                ) { pembayaran ->
                    bukaDetailPembayaran(pembayaran)
                }

                rvPembayaran.adapter = pembayaranAdapter

                val kataKunci =
                    etSearchPembayaran.text.toString()

                if (kataKunci.isNotBlank()) {
                    pembayaranAdapter?.filter(kataKunci)
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@PembayaranActivity,
                    "Gagal memuat pembayaran: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // NAVIGASI ANTAR MENU
    private fun pindahMenu(tujuan: Class<*>) {
        if (tujuan == PembayaranActivity::class.java) return
        val intent = Intent(this, tujuan).apply {
            if (tujuan == MainActivity::class.java) {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            } else {
                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            }
        }
        startActivity(intent)
        overridePendingTransition(
            R.anim.fade_in,
            R.anim.fade_out
        )
    }

    // MEMBUKA DETAIL PEMBAYARAN
    private fun bukaDetailPembayaran(
        pembayaran: Pembayaran
    ) {

        val intent = Intent(
            this,
            DetailPembayaranActivity::class.java
        )

        intent.putExtra("pembayaran_id", pembayaran.id)
        intent.putExtra("siswa_id", pembayaran.siswaId)

        intent.putExtra("nama", pembayaran.nama)
        intent.putExtra("bulan", pembayaran.bulan)
        intent.putExtra("tahun", pembayaran.tahun)
        intent.putExtra("jumlah", pembayaran.jumlah)
        intent.putExtra("tanggal", pembayaran.tanggal)
        intent.putExtra("metode", pembayaran.metode)
        intent.putExtra("status", pembayaran.status)

        detailPembayaranLauncher.launch(intent)
    }
}
