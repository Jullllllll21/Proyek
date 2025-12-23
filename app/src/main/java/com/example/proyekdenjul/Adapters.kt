package com.example.proyekdenjul

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/** 1. ADAPTER UNTUK DAFTAR BANK SAMPAH (ListView) */
class BankAdapter(
    private val context: Context,
    private val data: ArrayList<BankSampah>
) : BaseAdapter() {

    override fun getCount() = data.size
    override fun getItem(i: Int) = data[i]
    override fun getItemId(i: Int) = i.toLong()

    override fun getView(i: Int, v: View?, p: ViewGroup?): View {
        val view = v ?: LayoutInflater.from(context).inflate(R.layout.item_bank, p, false)
        val item = data[i]

        view.findViewById<TextView>(R.id.txtNama).text = item.nama
        view.findViewById<TextView>(R.id.txtAlamat).text = item.alamat

        val imageView = view.findViewById<ImageView>(R.id.imgBankIcon)

        val imgRes = when (item.nama) {
            "Bank Sampah Organik" -> R.drawable.organik
            "Bank Sampah Anorganik" -> R.drawable.anorganik
            "Bank Sampah B3" -> R.drawable.b3
            "Bank Sampah Kertas" -> R.drawable.kertas
            "Bank Sampah Logam" -> R.drawable.logam
            else -> android.R.drawable.ic_menu_delete
        }

        imageView.setImageResource(imgRes)
        return view
    }
}

/** 2. ADAPTER UNTUK RIWAYAT TRANSAKSI (RecyclerView) */
class HistoryAdapter(private val list: List<Transaction>) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tvBank = v.findViewById<TextView>(R.id.tvHistoryBank)
        val tvAntrian = v.findViewById<TextView>(R.id.tvHistoryAntrian)
        val tvTotal = v.findViewById<TextView>(R.id.tvHistoryTotal)
        val tvJam = v.findViewById<TextView>(R.id.tvHistoryJam)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.tvBank.text = item.bankNama
        holder.tvAntrian.text = "Antrian: ${item.noAntrian}"
        holder.tvTotal.text = "Reward: ${item.totalReward}"
        holder.tvJam.text = item.jamKedatangan
    }

    override fun getItemCount() = list.size
}
