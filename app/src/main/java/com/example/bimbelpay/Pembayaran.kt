
package com.example.bimbelpay

data class Pembayaran(
    val nama: String,
    val bulan: String,
    val tahun: String,
    val jumlah: String,
    val tanggal: String,
    val metode: String,
    val status: String,
    val id: Int = 0,
    val siswaId: Int = 0
)
