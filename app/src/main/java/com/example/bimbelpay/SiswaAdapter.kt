package com.example.bimbelpay

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SiswaAdapter(
    daftarSiswa: List<SiswaEntity>,
    private val onItemClick: (SiswaEntity) -> Unit
) : RecyclerView.Adapter<SiswaAdapter.SiswaViewHolder>() {

    private val daftarAsli = daftarSiswa.toMutableList()
    private var daftarTampil = daftarSiswa.toMutableList()

    class SiswaViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvNama: TextView =
            itemView.findViewById(R.id.tvNamaSiswaItem)

        val tvKelas: TextView =
            itemView.findViewById(R.id.tvKelasSiswaItem)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SiswaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_siswa, parent, false)
        return SiswaViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: SiswaViewHolder,
        position: Int
    ) {
        val siswa = daftarTampil[position]
        holder.tvNama.text = siswa.nama
        holder.tvKelas.text = "Kelas ${siswa.kelas}"

        holder.itemView.setOnClickListener {
            onItemClick(siswa)
        }
    }

    override fun getItemCount(): Int {
        return daftarTampil.size
    }

    fun updateData(newList: List<SiswaEntity>) {
        daftarAsli.clear()
        daftarAsli.addAll(newList)
        daftarTampil.clear()
        daftarTampil.addAll(newList)
        notifyDataSetChanged()
    }
}
