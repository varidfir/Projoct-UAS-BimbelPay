package com.example.bimbelpay

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface PembayaranDao {

    // Menambahkan pembayaran
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun tambahPembayaran(
        pembayaran: PembayaranEntity
    ): Long

    // Menampilkan seluruh pembayaran
    @Query("SELECT * FROM pembayaran ORDER BY id DESC")
    suspend fun getSemuaPembayaran(): List<PembayaranEntity>

    // Mengambil pembayaran berdasarkan ID
    @Query(
        "SELECT * FROM pembayaran WHERE id = :id LIMIT 1"
    )
    suspend fun getPembayaranById(
        id: Int
    ): PembayaranEntity?

    // Menampilkan pembayaran milik siswa tertentu
    @Query(
        """
        SELECT * FROM pembayaran
        WHERE siswaId = :siswaId
        ORDER BY tahun DESC, id DESC
        """
    )
    suspend fun getPembayaranBySiswa(
        siswaId: Int
    ): List<PembayaranEntity>

    // Mengambil pembayaran siswa pada bulan dan tahun tertentu
    @Query(
        """
        SELECT * FROM pembayaran
        WHERE siswaId = :siswaId
        AND bulan = :bulan
        AND tahun = :tahun
        LIMIT 1
        """
    )
    suspend fun getPembayaranBulanan(
        siswaId: Int,
        bulan: String,
        tahun: Int
    ): PembayaranEntity?

    // Mengubah data pembayaran
    @Update
    suspend fun updatePembayaran(
        pembayaran: PembayaranEntity
    ): Int

    // Menghapus data pembayaran
    @Delete
    suspend fun hapusPembayaran(
        pembayaran: PembayaranEntity
    ): Int

    // Menghapus seluruh pembayaran milik siswa tertentu
    @Query("DELETE FROM pembayaran WHERE siswaId = :siswaId")
    suspend fun hapusPembayaranBySiswa(siswaId: Int): Int

    // Menghitung total pembayaran pada bulan dan tahun tertentu
    @Query(
        """
        SELECT COALESCE(SUM(jumlah), 0)
        FROM pembayaran
        WHERE bulan = :bulan
        AND tahun = :tahun
        """
    )
    suspend fun getTotalPembayaran(
        bulan: String,
        tahun: Int
    ): Long

    // Menghitung jumlah seluruh transaksi
    @Query("SELECT COUNT(*) FROM pembayaran")
    suspend fun getJumlahPembayaran(): Int

    // Menghitung jumlah siswa yang sudah membayar bulan tertentu
    @Query(
        """
        SELECT COUNT(DISTINCT siswaId)
        FROM pembayaran
        WHERE bulan = :bulan
        AND tahun = :tahun
        """
    )
    suspend fun getJumlahSiswaSudahBayar(
        bulan: String,
        tahun: Int
    ): Int
}
