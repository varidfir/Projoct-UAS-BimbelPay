package com.example.bimbelpay

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditSiswaActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private var siswaId: Int = -1

    private lateinit var etNama: EditText
    private lateinit var etKelas: EditText
    private lateinit var etNoHp: EditText
    private lateinit var etBiaya: EditText
    private lateinit var btnSimpan: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(107, 53, 197)
        window.navigationBarColor = Color.BLACK

        setContentView(R.layout.activity_edit_siswa)

        database = AppDatabase.getDatabase(this)

        siswaId = intent.getIntExtra("siswa_id", -1)

        etNama = findViewById(R.id.etNamaSiswa)
        etKelas = findViewById(R.id.etKelas)
        etNoHp = findViewById(R.id.etNoHp)
        etBiaya = findViewById(R.id.etBiayaLes)

        btnSimpan = findViewById(R.id.btnSimpanSiswa)
        val btnBatal = findViewById<Button>(R.id.btnBatal)

        if (siswaId == -1) {
            Toast.makeText(
                this,
                "ID siswa tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        muatDataSiswa()

        btnSimpan.setOnClickListener {
            simpanPerubahan()
        }

        btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun muatDataSiswa() {
        lifecycleScope.launch {
            try {
                val siswa = withContext(Dispatchers.IO) {
                    database.siswaDao().getSiswaById(siswaId)
                }

                if (siswa == null) {
                    Toast.makeText(
                        this@EditSiswaActivity,
                        "Data siswa tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                    return@launch
                }

                etNama.setText(siswa.nama)
                etKelas.setText(siswa.kelas)
                etNoHp.setText(siswa.noHp)
                etBiaya.setText(siswa.biayaLes.toString())

            } catch (e: Exception) {
                Toast.makeText(
                    this@EditSiswaActivity,
                    "Gagal memuat data: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun simpanPerubahan() {
        val nama = etNama.text.toString().trim()
        val kelas = etKelas.text.toString().trim()
        val noHp = etNoHp.text.toString().trim()
        val biaya = etBiaya.text.toString().trim()

        if (nama.isEmpty() || kelas.isEmpty() ||
            noHp.isEmpty() || biaya.isEmpty()
        ) {
            Toast.makeText(
                this,
                "Semua data harus diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val biayaLes = biaya.toLongOrNull()

        if (biayaLes == null || biayaLes < 0) {
            Toast.makeText(
                this,
                "Biaya les harus berupa angka yang valid",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        btnSimpan.isEnabled = false

        lifecycleScope.launch {
            try {
                val berhasil = withContext(Dispatchers.IO) {
                    val siswaLama =
                        database.siswaDao().getSiswaById(siswaId)

                    if (siswaLama == null) {
                        false
                    } else {
                        val siswaBaru = siswaLama.copy(
                            nama = nama,
                            kelas = kelas,
                            noHp = noHp,
                            biayaLes = biayaLes
                        )

                        database.siswaDao().updateSiswa(siswaBaru) > 0
                    }
                }

                if (berhasil) {
                    Toast.makeText(
                        this@EditSiswaActivity,
                        "Data siswa berhasil diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()
                } else {
                    btnSimpan.isEnabled = true

                    Toast.makeText(
                        this@EditSiswaActivity,
                        "Data siswa tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                btnSimpan.isEnabled = true

                Toast.makeText(
                    this@EditSiswaActivity,
                    "Gagal memperbarui data: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
