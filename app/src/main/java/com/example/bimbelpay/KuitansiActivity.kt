package com.example.bimbelpay

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

class KuitansiActivity : AppCompatActivity() {

    private lateinit var preferences: BimbelPreferences

    private lateinit var tvNamaBimbelKuitansi: TextView
    private lateinit var tvSloganBimbelKuitansi: TextView
    private lateinit var tvFooterBimbelKuitansi: TextView

    private lateinit var tvNomorKuitansi: TextView
    private lateinit var tvNamaSiswaKuitansi: TextView
    private lateinit var tvKelasKuitansi: TextView
    private lateinit var tvBulanKuitansi: TextView
    private lateinit var tvTanggalKuitansi: TextView
    private lateinit var tvMetodeKuitansi: TextView
    private lateinit var tvJumlahKuitansi: TextView
    private lateinit var tvStatusKuitansi: TextView

    private lateinit var btnBagikanKuitansi: Button
    private lateinit var btnUnduhKuitansi: Button
    private lateinit var btnPrintKuitansi: Button

    private var pembayaranId = -1
    private var dataKuitansi: DataKuitansi? = null

    private val formatRupiah = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    ).apply {
        maximumFractionDigits = 0
    }

    private val unduhLauncher =
        registerForActivityResult(
            ActivityResultContracts.CreateDocument("application/pdf")
        ) { uri ->
            if (uri != null) {
                simpanPdf(uri)
            }
        }

    private data class DataKuitansi(
        val id: Int,
        val nama: String,
        val kelas: String,
        val bulan: String,
        val tahun: Int,
        val tanggal: String,
        val metode: String,
        val jumlah: Long
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kuitansi)

        preferences = BimbelPreferences(this)

        inisialisasiView()

        pembayaranId = intent.getIntExtra("pembayaran_id", -1)

        if (pembayaranId <= 0) {
            Toast.makeText(
                this,
                "Data pembayaran tidak ditemukan.",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        aturTombol(false)
        muatDataKuitansi()
    }

    private fun inisialisasiView() {
        tvNamaBimbelKuitansi = findViewById(R.id.tvNamaBimbelKuitansi)
        tvSloganBimbelKuitansi = findViewById(R.id.tvSloganBimbelKuitansi)
        tvFooterBimbelKuitansi = findViewById(R.id.tvFooterBimbelKuitansi)

        tvNomorKuitansi = findViewById(R.id.tvNomorKuitansi)
        tvNamaSiswaKuitansi = findViewById(R.id.tvNamaSiswaKuitansi)
        tvKelasKuitansi = findViewById(R.id.tvKelasKuitansi)
        tvBulanKuitansi = findViewById(R.id.tvBulanKuitansi)
        tvTanggalKuitansi = findViewById(R.id.tvTanggalKuitansi)
        tvMetodeKuitansi = findViewById(R.id.tvMetodeKuitansi)
        tvJumlahKuitansi = findViewById(R.id.tvJumlahKuitansi)
        tvStatusKuitansi = findViewById(R.id.tvStatusKuitansi)

        btnBagikanKuitansi = findViewById(R.id.btnBagikanKuitansi)
        btnUnduhKuitansi = findViewById(R.id.btnUnduhKuitansi)
        btnPrintKuitansi = findViewById(R.id.btnPrintKuitansi)

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        btnBagikanKuitansi.setOnClickListener {
            bagikanKuitansi()
        }

        btnUnduhKuitansi.setOnClickListener {
            unduhKuitansi()
        }

        btnPrintKuitansi.setOnClickListener {
            printKuitansi()
        }
    }

    private fun aturTombol(aktif: Boolean) {
        btnBagikanKuitansi.isEnabled = aktif
        btnUnduhKuitansi.isEnabled = aktif
        btnPrintKuitansi.isEnabled = aktif
    }

    private fun muatDataKuitansi() {
        lifecycleScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    val db = AppDatabase.getDatabase(
                        this@KuitansiActivity
                    )

                    val pembayaran = db.pembayaranDao()
                        .getPembayaranById(pembayaranId)

                    if (pembayaran == null) {
                        null
                    } else {
                        val siswa = db.siswaDao()
                            .getSiswaById(pembayaran.siswaId)

                        if (siswa == null) {
                            null
                        } else {
                            DataKuitansi(
                                id = pembayaran.id,
                                nama = siswa.nama,
                                kelas = siswa.kelas,
                                bulan = pembayaran.bulan,
                                tahun = pembayaran.tahun,
                                tanggal = pembayaran.tanggal,
                                metode = pembayaran.metode,
                                jumlah = pembayaran.jumlah
                            )
                        }
                    }
                }

                if (data == null) {
                    Toast.makeText(
                        this@KuitansiActivity,
                        "Data kuitansi tidak ditemukan.",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                    return@launch
                }

                dataKuitansi = data
                tampilkanData(data)
                aturTombol(true)

            } catch (e: Exception) {
                Toast.makeText(
                    this@KuitansiActivity,
                    "Gagal memuat kuitansi: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        }
    }

    private fun tampilkanData(data: DataKuitansi) {
        tvNamaBimbelKuitansi.text = preferences.namaBimbel.uppercase()
        tvSloganBimbelKuitansi.text = "BUKTI PEMBAYARAN ${preferences.sloganBimbel.uppercase()}"
        tvFooterBimbelKuitansi.text = "Bukti pembayaran resmi ${preferences.namaBimbel}"

        tvNomorKuitansi.text = "BP-${data.id}"
        tvNamaSiswaKuitansi.text = data.nama
        tvKelasKuitansi.text = data.kelas
        tvBulanKuitansi.text = "${data.bulan} ${data.tahun}"
        tvTanggalKuitansi.text = data.tanggal
        tvMetodeKuitansi.text = data.metode
        tvJumlahKuitansi.text = formatRupiah.format(data.jumlah)
        tvStatusKuitansi.text = "LUNAS"
    }

    // Membuat isi PDF kuitansi.
    private fun buatPdf(): ByteArray {
        val data = dataKuitansi
            ?: throw IllegalStateException("Data kuitansi belum tersedia.")

        val document = PdfDocument()

        val pageInfo = PdfDocument.PageInfo.Builder(
            595, 842, 1
        ).create()

        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.BLACK
            textSize = 12f
        }

        val paintJudul = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(107, 53, 197)
            textSize = 24f
            typeface = Typeface.create(
                Typeface.DEFAULT,
                Typeface.BOLD
            )
        }

        val paintSubjudul = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.DKGRAY
            textSize = 11f
            typeface = Typeface.create(
                Typeface.DEFAULT,
                Typeface.BOLD
            )
        }

        val paintGaris = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.LTGRAY
            strokeWidth = 1f
        }

        // Header PDF Bimbel
        val namaBimbelStr = preferences.namaBimbel.uppercase()
        val sloganBimbelStr = "BUKTI PEMBAYARAN ${preferences.sloganBimbel.uppercase()}"
        val alamatBimbelStr = listOfNotNull(
            preferences.alamatBimbel.takeIf { it.isNotEmpty() },
            preferences.noTlpBimbel.takeIf { it.isNotEmpty() }
        ).joinToString(" • ")

        canvas.drawText(
            namaBimbelStr,
            (595f - paintJudul.measureText(namaBimbelStr)) / 2f,
            75f,
            paintJudul
        )

        canvas.drawText(
            sloganBimbelStr,
            (595f - paintSubjudul.measureText(sloganBimbelStr)) / 2f,
            100f,
            paintSubjudul
        )

        var lineY = 115f
        if (alamatBimbelStr.isNotEmpty()) {
            val paintAlamat = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.GRAY
                textSize = 10f
            }
            canvas.drawText(
                alamatBimbelStr,
                (595f - paintAlamat.measureText(alamatBimbelStr)) / 2f,
                lineY,
                paintAlamat
            )
            lineY += 20f
        } else {
            lineY += 10f
        }

        canvas.drawLine(50f, lineY, 545f, lineY, paintGaris)

        var y = lineY + 45f

        fun baris(label: String, nilai: String) {
            canvas.drawText(label, 60f, y, paint)
            canvas.drawText(nilai, 250f, y, paint)
            y += 42f
        }

        baris("Nomor Kuitansi", "BP-${data.id}")
        baris("Nama Siswa", data.nama)
        baris("Kelas", data.kelas)
        baris("Periode", "${data.bulan} ${data.tahun}")
        baris("Tanggal Pembayaran", data.tanggal)
        baris("Metode Pembayaran", data.metode)

        canvas.drawLine(50f, y, 545f, y, paintGaris)
        y += 45f

        paintSubjudul.textSize = 15f
        canvas.drawText("TOTAL PEMBAYARAN", 60f, y, paintSubjudul)

        val paintJumlah = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(107, 53, 197)
            textSize = 23f
            typeface = Typeface.create(
                Typeface.DEFAULT,
                Typeface.BOLD
            )
        }

        canvas.drawText(
            formatRupiah.format(data.jumlah),
            60f,
            y + 45f,
            paintJumlah
        )

        y += 105f
        canvas.drawText("STATUS: LUNAS", 60f, y, paintSubjudul)

        canvas.drawText(
            "Terima kasih telah melakukan pembayaran.",
            140f,
            740f,
            paint
        )

        document.finishPage(page)

        val output = ByteArrayOutputStream()
        document.writeTo(output)
        document.close()

        return output.toByteArray()
    }

    private fun buatFilePdf(): File {
        val file = File(cacheDir, "Kuitansi_BP-$pembayaranId.pdf")
        file.writeBytes(buatPdf())
        return file
    }

    // Bagikan PDF melalui aplikasi lain.
    private fun bagikanKuitansi() {
        try {
            val file = buatFilePdf()

            val uri: Uri = FileProvider.getUriForFile(
                this,
                "com.example.bimbelpay.provider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "Kuitansi Pembayaran ${preferences.namaBimbel}"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(
                Intent.createChooser(intent, "Bagikan Kuitansi")
            )

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Gagal membagikan kuitansi: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Unduh PDF ke lokasi yang dipilih pengguna.
    private fun unduhKuitansi() {
        unduhLauncher.launch("Kuitansi_BP-$pembayaranId.pdf")
    }

    private fun simpanPdf(uri: Uri) {
        lifecycleScope.launch {
            try {
                val berhasil = withContext(Dispatchers.IO) {
                    contentResolver.openOutputStream(uri)?.use { output ->
                        output.write(buatPdf())
                        true
                    } ?: false
                }

                Toast.makeText(
                    this@KuitansiActivity,
                    if (berhasil) {
                        "Kuitansi berhasil disimpan."
                    } else {
                        "Gagal menyimpan kuitansi."
                    },
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this@KuitansiActivity,
                    "Gagal menyimpan PDF: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Cetak PDF menggunakan layanan cetak Android.
    private fun printKuitansi() {
        try {
            val pdfBytes = buatPdf()

            val printManager = getSystemService(
                PRINT_SERVICE
            ) as PrintManager

            val adapter = object : PrintDocumentAdapter() {

                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onLayoutCancelled()
                        return
                    }

                    val info = PrintDocumentInfo.Builder(
                        "Kuitansi_BP-$pembayaranId.pdf"
                    )
                        .setContentType(
                            PrintDocumentInfo.CONTENT_TYPE_DOCUMENT
                        )
                        .setPageCount(1)
                        .build()

                    callback?.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onWriteCancelled()
                        return
                    }

                    try {
                        if (destination == null) {
                            callback?.onWriteFailed(
                                "Lokasi cetak tidak tersedia."
                            )
                            return
                        }

                        FileOutputStream(
                            destination.fileDescriptor
                        ).use { output ->
                            output.write(pdfBytes)
                        }

                        callback?.onWriteFinished(
                            arrayOf(PageRange.ALL_PAGES)
                        )

                    } catch (e: Exception) {
                        callback?.onWriteFailed(e.message)
                    }
                }
            }

            printManager.print(
                "Kuitansi ${preferences.namaBimbel}",
                adapter,
                PrintAttributes.Builder()
                    .setMediaSize(
                        PrintAttributes.MediaSize.ISO_A4
                    )
                    .setColorMode(
                        PrintAttributes.COLOR_MODE_COLOR
                    )
                    .build()
            )

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Gagal membuka layanan cetak: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
