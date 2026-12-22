package com.example.bimbelpay

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TambahSiswaActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(107, 53, 197)
        window.navigationBarColor = Color.BLACK

        setContentView(R.layout.activity_tambah_siswa)

        database = AppDatabase.getDatabase(this)

        val etNama = findViewById<EditText>(R.id.etNamaSiswa)
        val etKelas = findViewById<EditText>(R.id.etKelas)
        val etNoHp = findViewById<EditText>(R.id.etNoHp)
        val etBiaya = findViewById<EditText>(R.id.etBiayaLes)

        val btnSimpan = findViewById<Button>(R.id.btnSimpanSiswa)
        val btnBatal = findViewById<Button>(R.id.btnBatal)
        val btnBack = findViewById<View>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        btnSimpan.setOnClickListener {

            val nama = etNama.text.toString().trim()
            val kelas = etKelas.text.toString().trim()
            val noHp = etNoHp.text.toString().trim()
            val biayaText = etBiaya.text.toString().trim()

            // Validasi input
            if (
                nama.isEmpty() ||
                kelas.isEmpty() ||
                noHp.isEmpty() ||
                biayaText.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Semua data harus diisi",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Konversi biaya les
            val biaya = biayaText.toLongOrNull()

            if (biaya == null) {
                Toast.makeText(
                    this,
                    "Biaya les tidak valid",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Membuat objek siswa
            val siswa = SiswaEntity(
                nama = nama,
                kelas = kelas,
                noHp = noHp,
                biayaLes = biaya
            )

            btnSimpan.isEnabled = false

            // Menyimpan data menggunakan Coroutine
            lifecycleScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        database.siswaDao().tambahSiswa(siswa)
                    }

                    Toast.makeText(
                        this@TambahSiswaActivity,
                        "Data siswa berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()

                } catch (e: Exception) {
                    btnSimpan.isEnabled = true

                    Toast.makeText(
                        this@TambahSiswaActivity,
                        "Gagal menyimpan data siswa: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        // Tombol batal
        btnBatal.setOnClickListener {
            finish()
        }
    }
}
