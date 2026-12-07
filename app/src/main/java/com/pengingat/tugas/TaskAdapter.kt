package com.pengingat.tugas

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TaskAdapter(
    private var items: List<Task>,
    private val onChecked: (Task, Boolean) -> Unit,
    private val onDelete: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.VH>() {

    private val fmt = SimpleDateFormat("EEE, d MMM yyyy HH:mm", Locale("id", "ID"))

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val cb: CheckBox = v.findViewById(R.id.cbSelesai)
        val judul: TextView = v.findViewById(R.id.tvJudul)
        val waktu: TextView = v.findViewById(R.id.tvWaktu)
        val hapus: Button = v.findViewById(R.id.btnHapus)
    }

    fun submit(list: List<Task>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, position: Int) {
        val t = items[position]
        h.judul.text = t.title
        h.waktu.text = fmt.format(Date(t.timeMillis))
        h.cb.setOnCheckedChangeListener(null)
        h.cb.isChecked = t.done
        val flag = if (t.done) h.judul.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        else h.judul.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        h.judul.paintFlags = flag
        h.itemView.alpha = if (t.done) 0.5f else 1f
        h.cb.setOnCheckedChangeListener { _, checked -> onChecked(t, checked) }
        h.hapus.setOnClickListener { onDelete(t) }
    }
}
