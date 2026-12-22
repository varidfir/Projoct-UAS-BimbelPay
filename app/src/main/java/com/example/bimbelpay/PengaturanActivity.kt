package com.example.bimbelpay

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PengaturanActivity : AppCompatActivity() {

    private lateinit var preferences: BimbelPreferences

    private lateinit var etNamaBimbel: EditText
    private lateinit var etSloganBimbel: EditText
    private lateinit var etAlamatBimbel: EditText
    private lateinit var etNoTlpBimbel: EditText
    private lateinit var btnSimpan: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(107, 53, 197)
        window.navigationBarColor = Color.BLACK

        setContentView(R.layout.activity_pengaturan)

        preferences = BimbelPreferences(this)

        etNamaBimbel = findViewById(R.id.etNamaBimbel)
        etSloganBimbel = findViewById(R.id.etSloganBimbel)
        etAlamatBimbel = findViewById(R.id.etAlamatBimbel)
        etNoTlpBimbel = findViewById(R.id.etNoTlpBimbel)

        btnSimpan = findViewById(R.id.btnSimpanPengaturan)
        val btnBatal = findViewById<Button>(R.id.btnBatal)
        val btnBack = findViewById<View>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        btnBatal.setOnClickListener {
            finish()
        }

        btnSimpan.setOnClickListener {
            simpanPengaturan()
        }

        muatDataPengaturan()
    }

    private fun muatDataPengaturan() {
        etNamaBimbel.setText(preferences.namaBimbel)
        etSloganBimbel.setText(preferences.sloganBimbel)
        etAlamatBimbel.setText(preferences.alamatBimbel)
        etNoTlpBimbel.setText(preferences.noTlpBimbel)
    }

    private fun simpanPengaturan() {
        val nama = etNamaBimbel.text.toString().trim()
        val slogan = etSloganBimbel.text.toString().trim()
        val alamat = etAlamatBimbel.text.toString().trim()
        val noTlp = etNoTlpBimbel.text.toString().trim()

        if (nama.isEmpty()) {
            etNamaBimbel.error = "Nama tempat les tidak boleh kosong"
            etNamaBimbel.requestFocus()
            return
        }

        preferences.namaBimbel = nama
        preferences.sloganBimbel = if (slogan.isEmpty()) "Sistem Pembayaran Bimbingan Belajar" else slogan
        preferences.alamatBimbel = alamat
        preferences.noTlpBimbel = noTlp

        Toast.makeText(
            this,
            "Pengaturan profil bimbel berhasil disimpan",
            Toast.LENGTH_SHORT
        ).show()

        setResult(RESULT_OK)
        finish()
    }
}
