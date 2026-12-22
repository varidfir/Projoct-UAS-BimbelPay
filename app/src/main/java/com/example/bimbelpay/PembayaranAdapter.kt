package com.example.bimbelpay

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PembayaranAdapter(
    daftarPembayaran: List<Pembayaran>,
    private val onItemClick: (Pembayaran) -> Unit
) : RecyclerView.Adapter<PembayaranAdapter.PembayaranViewHolder>() {

    private val daftarAsli = daftarPembayaran.toMutableList()
    private var daftarTampil = daftarPembayaran.toMutableList()

    class PembayaranViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvNama: TextView =
            itemView.findViewById(R.id.tvNamaPembayaranItem)

        val tvStatus: TextView =
            itemView.findViewById(R.id.tvStatusPembayaranItem)

        val tvPeriode: TextView =
            itemView.findViewById(R.id.tvPeriodePembayaranItem)

        val tvJumlah: TextView =
            itemView.findViewById(R.id.tvJumlahPembayaranItem)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PembayaranViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pembayaran, parent, false)

        return PembayaranViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: PembayaranViewHolder,
        position: Int
    ) {

        val pembayaran = daftarTampil[position]

        holder.tvNama.text = pembayaran.nama
        holder.tvStatus.text = pembayaran.status
        holder.tvPeriode.text = "${pembayaran.bulan} ${pembayaran.tahun}"
        holder.tvJumlah.text = pembayaran.jumlah

        holder.itemView.setOnClickListener {
            onItemClick(pembayaran)
        }
    }

    override fun getItemCount(): Int {
        return daftarTampil.size
    }

    // FITUR PENCARIAN
    fun filter(query: String) {

        daftarTampil = if (query.isBlank()) {
            daftarAsli.toMutableList()
        } else {
            daftarAsli.filter {
                it.nama.contains(query.trim(), ignoreCase = true)
            }.toMutableList()
        }

        notifyDataSetChanged()
    }

    // FITUR HAPUS PEMBAYARAN
    fun hapusPembayaran(pembayaran: Pembayaran) {

        daftarAsli.remove(pembayaran)
        daftarTampil.remove(pembayaran)

        notifyDataSetChanged()
    }
}
