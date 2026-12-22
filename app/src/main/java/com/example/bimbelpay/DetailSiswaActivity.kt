package com.example.bimbelpay

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailSiswaActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private var siswaId: Int = -1
    private var namaSiswa: String = ""

    private lateinit var tvNamaSiswa: TextView
    private lateinit var tvKelas: TextView
    private lateinit var tvNoHp: TextView
    private lateinit var tvBiayaLes: TextView

    private val editSiswaLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                muatDetailSiswa()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(107, 53, 197)
        window.navigationBarColor = Color.BLACK

        setContentView(R.layout.activity_detail_siswa)

        database = AppDatabase.getDatabase(this)
        siswaId = intent.getIntExtra("siswa_id", -1)

        tvNamaSiswa = findViewById(R.id.tvNamaSiswa)
        tvKelas = findViewById(R.id.tvKelas)
        tvNoHp = findViewById(R.id.tvNoHp)
        tvBiayaLes = findViewById(R.id.tvBiayaLes)

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnEditSiswa).setOnClickListener {
            bukaEditSiswa()
        }

        findViewById<Button>(R.id.btnHapusSiswa).setOnClickListener {
            tampilkanKonfirmasiHapus()
        }

        if (siswaId == -1) {
            Toast.makeText(
                this,
                "ID siswa tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        muatDetailSiswa()
    }

    private fun bukaEditSiswa() {
        val editIntent = Intent(
            this,
            EditSiswaActivity::class.java
        )

        editIntent.putExtra("siswa_id", siswaId)
        editSiswaLauncher.launch(editIntent)
    }

    private fun muatDetailSiswa() {
        lifecycleScope.launch {
            try {
                val siswa = withContext(Dispatchers.IO) {
                    database.siswaDao().getSiswaById(siswaId)
                }

                if (siswa == null) {
                    Toast.makeText(
                        this@DetailSiswaActivity,
                        "Data siswa tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                    return@launch
                }

                namaSiswa = siswa.nama

                tvNamaSiswa.text = siswa.nama
                tvKelas.text = "Kelas ${siswa.kelas}"
                tvNoHp.text = siswa.noHp
                tvBiayaLes.text = siswa.biayaLes.toString()

            } catch (e: Exception) {
                Toast.makeText(
                    this@DetailSiswaActivity,
                    "Gagal memuat data: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun tampilkanKonfirmasiHapus() {
        AlertDialog.Builder(this)
            .setTitle("Hapus Data Siswa")
            .setMessage(
                "Apakah Anda yakin ingin menghapus data siswa $namaSiswa? Seluruh riwayat pembayaran siswa ini juga akan dihapus."
            )
            .setPositiveButton("Hapus") { _, _ ->
                hapusSiswa()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusSiswa() {
        lifecycleScope.launch {
            try {
                val hasil = withContext(Dispatchers.IO) {
                    val siswa = database.siswaDao().getSiswaById(siswaId)

                    if (siswa != null) {
                        // Hapus dulu seluruh pembayaran siswa terkait
                        database.pembayaranDao().hapusPembayaranBySiswa(siswaId)
                        // Hapus data siswa
                        database.siswaDao().hapusSiswa(siswa) > 0
                    } else {
                        false
                    }
                }

                if (hasil) {
                    Toast.makeText(
                        this@DetailSiswaActivity,
                        "Data siswa berhasil dihapus",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(
                        this@DetailSiswaActivity,
                        "Data siswa tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@DetailSiswaActivity,
                    "Gagal menghapus data: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
