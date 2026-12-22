package com.example.bimbelpay

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "siswa")
data class SiswaEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val nama: String,

    val kelas: String,

    val noHp: String,

    val biayaLes: Long
)
