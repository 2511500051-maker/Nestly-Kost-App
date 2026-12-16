package com.nestly.kost

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nestly.kost.api.Penghuni

class PenghuniAdapter(
    private var listPenghuni: List<Penghuni>,
    private val onDetailClick: (Penghuni) -> Unit,
    private val onEditClick: (Penghuni) -> Unit,
    private val onDeleteClick: (Penghuni) -> Unit
) : RecyclerView.Adapter<PenghuniAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tvNamaPenghuni)
        val tvKamar: TextView = view.findViewById(R.id.tvInfoKamar)
        val tvNoHp: TextView = view.findViewById(R.id.tvNoHp)
        val btnEdit: Button = view.findViewById(R.id.btnItemEdit)
        val btnHapus: Button = view.findViewById(R.id.btnItemHapus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_penyewa, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listPenghuni[position]

        holder.tvNama.text = "${item.nama} (${item.kode_penghuni})"
        holder.tvKamar.text = "Kamar ${item.kode_kamar ?: "-"} • ${item.tipe_kamar ?: "-"}"
        holder.tvNoHp.text = "No. HP: ${item.no_hp}"

        holder.itemView.setOnClickListener { onDetailClick(item) }
        holder.btnEdit.setOnClickListener { onEditClick(item) }
        holder.btnHapus.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = listPenghuni.size

    fun updateData(newList: List<Penghuni>) {
        listPenghuni = newList
        notifyDataSetChanged()
    }
}