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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TambahPembayaranActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase

    private lateinit var actvSiswa: AutoCompleteTextView
    private lateinit var actvBulan: AutoCompleteTextView
    private lateinit var etTahun: EditText
    private lateinit var etJumlah: EditText
    private lateinit var etTanggal: EditText
    private lateinit var actvMetode: AutoCompleteTextView
    private lateinit var btnSimpan: Button

    private var daftarSiswa: List<SiswaEntity> = emptyList()
    private var siswaTerpilih: SiswaEntity? = null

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

        setContentView(R.layout.activity_tambah_pembayaran)

        database = AppDatabase.getDatabase(this)

        actvSiswa = findViewById(R.id.actvSiswa)
        actvBulan = findViewById(R.id.actvBulan)
        etTahun = findViewById(R.id.etTahun)
        etJumlah = findViewById(R.id.etJumlah)
        etTanggal = findViewById(R.id.etTanggal)
        actvMetode = findViewById(R.id.actvMetode)

        btnSimpan = findViewById(R.id.btnSimpanPembayaran)

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnBatal).setOnClickListener {
            finish()
        }

        btnSimpan.setOnClickListener {
            simpanPembayaran()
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

        // DatePicker untuk Tanggal
        etTanggal.setOnClickListener {
            tampilkanDatePicker()
        }

        // Set Nilai Default (Bulan sekarang, Tahun sekarang, Tanggal hari ini, Metode Tunai)
        inisialisasiNilaiDefault()

        // Pilihan Siswa
        actvSiswa.setOnItemClickListener { _, _, position, _ ->
            siswaTerpilih = daftarSiswa.getOrNull(position)
            siswaTerpilih?.let { siswa ->
                etJumlah.setText(siswa.biayaLes.toString())
            }
        }

        actvSiswa.setOnClickListener {
            if (daftarSiswa.isNotEmpty()) {
                actvSiswa.showDropDown()
            }
        }

        actvSiswa.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && daftarSiswa.isNotEmpty()) {
                actvSiswa.showDropDown()
            }
        }

        actvSiswa.addTextChangedListener(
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
                    siswaTerpilih = null
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) {}
            }
        )

        muatDaftarSiswa()
    }

    private fun inisialisasiNilaiDefault() {
        val kalender = Calendar.getInstance()
        val indexBulan = kalender.get(Calendar.MONTH)
        val tahun = kalender.get(Calendar.YEAR)

        if (indexBulan in daftarBulan.indices) {
            actvBulan.setText(daftarBulan[indexBulan], false)
        }
        etTahun.setText(tahun.toString())

        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        etTanggal.setText(sdf.format(Date()))

        actvMetode.setText("Tunai", false)
    }

    private fun tampilkanDatePicker() {
        val kalender = Calendar.getInstance()
        val year = kalender.get(Calendar.YEAR)
        val month = kalender.get(Calendar.MONTH)
        val day = kalender.get(Calendar.DAY_OF_MONTH)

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

    private fun muatDaftarSiswa() {
        lifecycleScope.launch {
            try {
                daftarSiswa = withContext(Dispatchers.IO) {
                    database.siswaDao().getSemuaSiswa()
                }

                if (daftarSiswa.isEmpty()) {
                    actvSiswa.isEnabled = false
                    btnSimpan.isEnabled = false
                    actvSiswa.hint = "Belum ada siswa terdaftar"

                    Toast.makeText(
                        this@TambahPembayaranActivity,
                        "Tambahkan data siswa terlebih dahulu",
                        Toast.LENGTH_LONG
                    ).show()

                    return@launch
                }

                val daftarNama = daftarSiswa.map { it.nama }

                val adapter = ArrayAdapter(
                    this@TambahPembayaranActivity,
                    R.layout.item_dropdown,
                    daftarNama
                )

                actvSiswa.setAdapter(adapter)
                actvSiswa.threshold = 1

                // Memilih siswa otomatis jika halaman sebelumnya mengirim siswa_id.
                val siswaId = intent.getIntExtra("siswa_id", -1)

                if (siswaId > 0) {
                    val siswa = daftarSiswa.find { it.id == siswaId }

                    if (siswa != null) {
                        actvSiswa.setText(siswa.nama, false)
                        siswaTerpilih = siswa
                        etJumlah.setText(siswa.biayaLes.toString())
                    }
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@TambahPembayaranActivity,
                    "Gagal memuat daftar siswa: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun simpanPembayaran() {
        if (daftarSiswa.isEmpty()) {
            Toast.makeText(
                this,
                "Belum ada siswa yang dapat dipilih",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val siswa = siswaTerpilih

        if (
            siswa == null ||
            actvSiswa.text.toString().trim() != siswa.nama
        ) {
            actvSiswa.error = "Pilih siswa dari daftar"
            actvSiswa.requestFocus()
            return
        }

        val bulan = actvBulan.text.toString().trim()
        val tahun = etTahun.text.toString().trim()
        val jumlah = etJumlah.text.toString().trim()
        val tanggal = etTanggal.text.toString().trim()
        val metode = actvMetode.text.toString().trim()

        if (
            bulan.isEmpty() || tahun.isEmpty() ||
            jumlah.isEmpty() || tanggal.isEmpty() ||
            metode.isEmpty()
        ) {
            Toast.makeText(
                this,
                "Semua data harus diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (tahun.length != 4 || tahun.toIntOrNull() == null) {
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
                val berhasil = withContext(Dispatchers.IO) {
                    val pembayaranSudahAda =
                        database.pembayaranDao().getPembayaranBulanan(
                            siswaId = siswa.id,
                            bulan = bulan,
                            tahun = tahun.toInt()
                        )

                    if (pembayaranSudahAda != null) {
                        false
                    } else {
                        val pembayaran = PembayaranEntity(
                            siswaId = siswa.id,
                            bulan = bulan,
                            tahun = tahun.toInt(),
                            jumlah = nominal,
                            tanggal = tanggal,
                            metode = metode
                        )

                        database.pembayaranDao()
                            .tambahPembayaran(pembayaran)

                        true
                    }
                }

                if (berhasil) {
                    Toast.makeText(
                        this@TambahPembayaranActivity,
                        "Pembayaran berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()
                } else {
                    btnSimpan.isEnabled = true

                    Toast.makeText(
                        this@TambahPembayaranActivity,
                        "Siswa sudah memiliki pembayaran pada bulan dan tahun tersebut",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                btnSimpan.isEnabled = true

                Toast.makeText(
                    this@TambahPembayaranActivity,
                    "Gagal menyimpan pembayaran: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
