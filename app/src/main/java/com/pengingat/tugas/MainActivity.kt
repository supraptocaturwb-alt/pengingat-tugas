package com.pengingat.tugas

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: TaskAdapter
    private lateinit var tvKosong: TextView
    private lateinit var rv: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        NotificationHelper.ensureChannel(this)
        askNotificationPermission()

        tvKosong = findViewById(R.id.tvKosong)
        rv = findViewById(R.id.rvTugas)
        adapter = TaskAdapter(emptyList(), ::onChecked, ::onDelete)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
        findViewById<Button>(R.id.btnTambah).setOnClickListener { tambahTugas() }
    }

    override fun onResume() {
        super.onResume()
        // Pastikan semua pengingat aktif terjadwal (aman dipanggil berulang).
        TaskStore.load(this).forEach { ReminderScheduler.schedule(this, it) }
        refresh()
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    private fun refresh() {
        val all = TaskStore.load(this)
        val sorted = all.sortedWith(compareBy<Task> { it.done }.thenBy { it.timeMillis })
        adapter.submit(sorted)
        tvKosong.visibility = if (sorted.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun onChecked(task: Task, checked: Boolean) {
        TaskStore.update(this, task.id) { it.copy(done = checked) }
        if (checked) ReminderScheduler.cancel(this, task.id)
        else TaskStore.load(this).firstOrNull { it.id == task.id }?.let { ReminderScheduler.schedule(this, it) }
        rv.post { refresh() }
    }

    private fun onDelete(task: Task) {
        ReminderScheduler.cancel(this, task.id)
        TaskStore.save(this, TaskStore.load(this).filter { it.id != task.id })
        refresh()
    }

    private fun tambahTugas() {
        val input = EditText(this).apply {
            hint = getString(R.string.judul_tugas)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setPadding(48, 32, 48, 32)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.tugas_baru)
            .setView(input)
            .setPositiveButton(R.string.lanjut) { _, _ ->
                val judul = input.text.toString().trim()
                if (judul.isNotEmpty()) pilihTanggal(judul)
            }
            .setNegativeButton(R.string.batal, null)
            .show()
    }

    private fun pilihTanggal(judul: String) {
        val c = Calendar.getInstance()
        DatePickerDialog(this, { _, y, m, d ->
            val t = Calendar.getInstance()
            TimePickerDialog(this, { _, jam, menit ->
                val cal = Calendar.getInstance().apply {
                    set(y, m, d, jam, menit, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                simpan(judul, cal.timeInMillis)
            }, t.get(Calendar.HOUR_OF_DAY), t.get(Calendar.MINUTE), true).show()
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun simpan(judul: String, waktu: Long) {
        if (waktu <= System.currentTimeMillis()) {
            Toast.makeText(this, R.string.waktu_lewat, Toast.LENGTH_LONG).show()
            return
        }
        val task = Task(id = System.currentTimeMillis(), title = judul, timeMillis = waktu)
        val list = TaskStore.load(this)
        list.add(task)
        TaskStore.save(this, list)
        ReminderScheduler.schedule(this, task)
        Toast.makeText(this, R.string.tersimpan, Toast.LENGTH_SHORT).show()
        refresh()
    }
}
