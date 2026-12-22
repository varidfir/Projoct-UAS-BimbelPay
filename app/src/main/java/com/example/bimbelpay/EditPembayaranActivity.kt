package com.example.bimbelpay

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

class EditPembayaranActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase

    private lateinit var etNama: EditText
    private lateinit var actvBulan: AutoCompleteTextView
    private lateinit var etTahun: EditText
    private lateinit var etJumlah: EditText
    private lateinit var etTanggal: EditText
    private lateinit var actvMetode: AutoCompleteTextView
    private lateinit var btnSimpan: Button

    private var pembayaranLama: PembayaranEntity? = null
    private var pembayaranId: Int = -1

    private val daftarBulan = arrayOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    private val daftarMetode = arrayOf(
        "Tunai", "Transfer Bank", "QRIS", "Debit / Kredit"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(107, 53, 197)
        window.navigationBarColor = Color.BLACK

        setContentView(R.layout.activity_edit_pembayaran)

        database = AppDatabase.getDatabase(this)

        etNama = findViewById(R.id.etNamaSiswa)
        actvBulan = findViewById(R.id.actvBulan)
        etTahun = findViewById(R.id.etTahun)
        etJumlah = findViewById(R.id.etJumlah)
        etTanggal = findViewById(R.id.etTanggal)
        actvMetode = findViewById(R.id.actvMetode)

        btnSimpan = findViewById(R.id.btnSimpanPerubahan)

        pembayaranId = intent.getIntExtra("pembayaran_id", -1)

        // Nama siswa hanya ditampilkan, tidak diganti.
        etNama.isEnabled = false

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnBatal).setOnClickListener {
            finish()
        }

        btnSimpan.setOnClickListener {
            simpanPerubahan()
        }

        // Dropdown Bulan
        val adapterBulan = ArrayAdapter(
            this,
            R.layout.item_dropdown,
            daftarBulan
        )
        actvBulan.setAdapter(adapterBulan)
        actvBulan.setOnClickListener { actvBulan.showDropDown() }

        // Dropdown Metode
        val adapterMetode = ArrayAdapter(
            this,
            R.layout.item_dropdown,
            daftarMetode
        )
        actvMetode.setAdapter(adapterMetode)
        actvMetode.setOnClickListener { actvMetode.showDropDown() }

        // DatePicker Tanggal
        etTanggal.setOnClickListener {
            tampilkanDatePicker()
        }

        if (pembayaranId > 0) {
            muatDataPembayaran()
        } else {
            Toast.makeText(
                this,
                "ID pembayaran tidak ditemukan",
                Toast.LENGTH_LONG
            ).show()

            finish()
        }
    }

    private fun tampilkanDatePicker() {
        val kalender = Calendar.getInstance()
        var year = kalender.get(Calendar.YEAR)
        var month = kalender.get(Calendar.MONTH)
        var day = kalender.get(Calendar.DAY_OF_MONTH)

        // Parse tanggal lama jika ada (format dd-MM-yyyy)
        val tglStr = etTanggal.text.toString().trim()
        val parts = tglStr.split("-")
        if (parts.size == 3) {
            parts[0].toIntOrNull()?.let { day = it }
            parts[1].toIntOrNull()?.let { month = (it - 1).coerceIn(0, 11) }
            parts[2].toIntOrNull()?.let { year = it }
        }

        DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val formatted = String.format(
                    Locale.getDefault(),
                    "%02d-%02d-%04d",
                    selectedDay,
                    selectedMonth + 1,
                    selectedYear
                )
                etTanggal.setText(formatted)
            },
            year,
            month,
            day
        ).show()
    }

    // MEMUAT DATA PEMBAYARAN LAMA
    private fun muatDataPembayaran() {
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
                        this@EditPembayaranActivity,
                        "Data pembayaran tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                    return@launch
                }

                val pembayaran = hasil.first
                val siswa = hasil.second

                pembayaranLama = pembayaran

                etNama.setText(
                    siswa?.nama ?: "Siswa tidak ditemukan"
                )

                actvBulan.setText(pembayaran.bulan, false)
                etTahun.setText(pembayaran.tahun.toString())
                etJumlah.setText(pembayaran.jumlah.toString())
                etTanggal.setText(pembayaran.tanggal)
                actvMetode.setText(pembayaran.metode, false)

            } catch (e: Exception) {
                Toast.makeText(
                    this@EditPembayaranActivity,
                    "Gagal memuat data: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // MENYIMPAN PERUBAHAN KE ROOM
    private fun simpanPerubahan() {

        val pembayaran = pembayaranLama

        if (pembayaran == null) {
            Toast.makeText(
                this,
                "Data pembayaran belum tersedia",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val bulan = actvBulan.text.toString().trim()
        val tahun = etTahun.text.toString().trim()
        val jumlah = etJumlah.text.toString().trim()
        val tanggal = etTanggal.text.toString().trim()
        val metode = actvMetode.text.toString().trim()

        if (
            bulan.isEmpty() ||
            tahun.isEmpty() ||
            jumlah.isEmpty() ||
            tanggal.isEmpty() ||
            metode.isEmpty()
        ) {
            Toast.makeText(
                this,
                "Semua data harus diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val tahunInt = tahun.toIntOrNull()

        if (tahun.length != 4 || tahunInt == null) {
            etTahun.error = "Tahun harus terdiri dari 4 angka"
            etTahun.requestFocus()
            return
        }

        val nominal = jumlah.toLongOrNull()

        if (nominal == null || nominal <= 0) {
            etJumlah.error = "Masukkan jumlah pembayaran yang valid"
            etJumlah.requestFocus()
            return
        }

        btnSimpan.isEnabled = false

        lifecycleScope.launch {
            try {
                val hasil = withContext(Dispatchers.IO) {

                    // Periksa apakah sudah ada pembayaran lain
                    // untuk siswa, bulan, dan tahun yang sama.
                    val pembayaranLain =
                        database.pembayaranDao()
                            .getPembayaranBulanan(
                                siswaId = pembayaran.siswaId,
                                bulan = bulan,
                                tahun = tahunInt
                            )

                    if (
                        pembayaranLain != null &&
                        pembayaranLain.id != pembayaran.id
                    ) {
                        false
                    } else {
                        val pembayaranDiperbarui =
                            pembayaran.copy(
                                bulan = bulan,
                                tahun = tahunInt,
                                jumlah = nominal,
                                tanggal = tanggal,
                                metode = metode
                            )

                        database.pembayaranDao()
                            .updatePembayaran(pembayaranDiperbarui) > 0
                    }
                }

                if (hasil) {
                    Toast.makeText(
                        this@EditPembayaranActivity,
                        "Perubahan pembayaran berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()

                } else {
                    btnSimpan.isEnabled = true

                    Toast.makeText(
                        this@EditPembayaranActivity,
                        "Siswa sudah memiliki pembayaran pada bulan dan tahun tersebut",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                btnSimpan.isEnabled = true

                Toast.makeText(
                    this@EditPembayaranActivity,
                    "Gagal menyimpan perubahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
