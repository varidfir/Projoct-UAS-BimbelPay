package com.example.bimbelpay

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SiswaActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var rvSiswa: RecyclerView
    private lateinit var tvKosongSiswa: TextView
    private lateinit var etSearch: EditText

    private var siswaAdapter: SiswaAdapter? = null
    private var daftarSiswa = listOf<SiswaEntity>()

    private val detailSiswaLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            muatDataSiswa()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(107, 53, 197)
        window.navigationBarColor = Color.BLACK

        setContentView(R.layout.activity_siswa)

        database = AppDatabase.getDatabase(this)

        rvSiswa = findViewById(R.id.rvSiswa)
        tvKosongSiswa = findViewById(R.id.tvKosongSiswa)
        etSearch = findViewById(R.id.etSearch)

        rvSiswa.layoutManager = LinearLayoutManager(this)

        val btnTambahSiswa = findViewById<View>(R.id.btnTambahSiswa)
        val btnBack = findViewById<View>(R.id.btnBack)

        val navDashboard = findViewById<View>(R.id.navDashboard)
        val navPembayaran = findViewById<View>(R.id.navPembayaran)

        // Tombol tambah siswa
        btnTambahSiswa.setOnClickListener {
            startActivity(
                Intent(this, TambahSiswaActivity::class.java)
            )
        }

        // Tombol kembali
        btnBack.setOnClickListener {
            finish()
        }

        // Bottom navigation
        navDashboard.setOnClickListener {
            pindahMenu(MainActivity::class.java)
        }

        navPembayaran.setOnClickListener {
            pindahMenu(PembayaranActivity::class.java)
        }

        // Pencarian siswa
        etSearch.addTextChangedListener(
            object : android.text.TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    filterSiswa(s.toString())
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) {}
            }
        )
    }

    override fun onResume() {
        super.onResume()
        muatDataSiswa()
    }

    // Mengambil data siswa dari Room Database
    private fun muatDataSiswa() {
        lifecycleScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    database.siswaDao().getSemuaSiswa()
                }

                daftarSiswa = data
                siswaAdapter = SiswaAdapter(daftarSiswa) { siswa ->
                    bukaDetailSiswa(siswa)
                }
                rvSiswa.adapter = siswaAdapter

                filterSiswa(etSearch.text.toString())

            } catch (e: Exception) {
                Toast.makeText(
                    this@SiswaActivity,
                    "Gagal memuat data siswa: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Menampilkan dan mencari data siswa
    private fun filterSiswa(kataKunci: String) {
        val query = kataKunci.trim()
        val hasilPencarian = if (query.isBlank()) {
            daftarSiswa
        } else {
            daftarSiswa.filter {
                it.nama.contains(query, ignoreCase = true) ||
                        it.kelas.contains(query, ignoreCase = true)
            }
        }

        if (hasilPencarian.isEmpty()) {
            rvSiswa.visibility = View.GONE
            tvKosongSiswa.visibility = View.VISIBLE
            tvKosongSiswa.text = if (query.isBlank()) {
                "Belum ada data siswa"
            } else {
                "Siswa tidak ditemukan"
            }
        } else {
            rvSiswa.visibility = View.VISIBLE
            tvKosongSiswa.visibility = View.GONE
            siswaAdapter?.updateData(hasilPencarian)
        }
    }

    // Membuka detail siswa
    private fun bukaDetailSiswa(siswa: SiswaEntity) {
        val intent = Intent(this, DetailSiswaActivity::class.java).apply {
            putExtra("siswa_id", siswa.id)
            putExtra("nama", siswa.nama)
            putExtra("kelas", siswa.kelas)
            putExtra("no_hp", siswa.noHp)
            putExtra("biaya", siswa.biayaLes.toString())
        }
        detailSiswaLauncher.launch(intent)
    }

    // Navigasi antar menu
    private fun pindahMenu(tujuan: Class<*>) {
        if (tujuan == SiswaActivity::class.java) return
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
}
