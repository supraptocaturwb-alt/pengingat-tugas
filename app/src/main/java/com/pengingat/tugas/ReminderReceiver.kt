package com.pengingat.tugas

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_ID, -1L)
        if (id < 0) return
        val task = TaskStore.load(context).firstOrNull { it.id == id } ?: return
        if (task.done) return
        NotificationHelper.show(context, task)
        TaskStore.update(context, id) { it.copy(notified = true) }
    }

    companion object {
        const val EXTRA_ID = "task_id"
    }
}
