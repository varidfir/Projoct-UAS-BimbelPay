package com.example.bimbelpay

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface SiswaDao {

    // Menambahkan data siswa
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun tambahSiswa(siswa: SiswaEntity): Long

    // Menampilkan seluruh data siswa
    @Query("SELECT * FROM siswa ORDER BY nama ASC")
    suspend fun getSemuaSiswa(): List<SiswaEntity>

    // Mengambil data siswa berdasarkan ID
    @Query("SELECT * FROM siswa WHERE id = :id LIMIT 1")
    suspend fun getSiswaById(id: Int): SiswaEntity?

    // Mencari siswa berdasarkan nama atau kelas
    @Query(
        """
        SELECT * FROM siswa
        WHERE nama LIKE '%' || :keyword || '%'
        OR kelas LIKE '%' || :keyword || '%'
        ORDER BY nama ASC
        """
    )
    suspend fun cariSiswa(keyword: String): List<SiswaEntity>

    // Mengubah data siswa
    @Update
    suspend fun updateSiswa(siswa: SiswaEntity): Int

    // Menghapus data siswa
    @Delete
    suspend fun hapusSiswa(siswa: SiswaEntity): Int
}
