package com.example.bimbelpay

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pembayaran",
    foreignKeys = [
        ForeignKey(
            entity = SiswaEntity::class,
            parentColumns = ["id"],
            childColumns = ["siswaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["siswaId"])]
)
data class PembayaranEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val siswaId: Int,

    val bulan: String,

    val tahun: Int,

    val jumlah: Long,

    val tanggal: String,

    val metode: String
)
