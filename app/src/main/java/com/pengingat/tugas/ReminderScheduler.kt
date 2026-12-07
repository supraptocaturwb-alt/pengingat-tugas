package com.pengingat.tugas

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/**
 * Memakai setAlarmClock: paling andal (tetap bunyi di mode hemat daya/Doze)
 * dan tidak butuh izin alarm tepat waktu tambahan.
 */
object ReminderScheduler {

    private fun pending(ctx: Context, id: Long): PendingIntent {
        val i = Intent(ctx, ReminderReceiver::class.java).putExtra(ReminderReceiver.EXTRA_ID, id)
        return PendingIntent.getBroadcast(
            ctx, (id % Int.MAX_VALUE).toInt(), i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(ctx: Context, task: Task) {
        if (task.done || task.notified || task.timeMillis <= System.currentTimeMillis()) return
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val show = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.setAlarmClock(AlarmManager.AlarmClockInfo(task.timeMillis, show), pending(ctx, task.id))
    }

    fun cancel(ctx: Context, id: Long) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pending(ctx, id))
    }

    /** Dipanggil setelah HP restart / waktu berubah: jadwalkan ulang semua tugas aktif. */
    fun rescheduleAll(ctx: Context) {
        val now = System.currentTimeMillis()
        TaskStore.load(ctx).forEach { t ->
            if (t.done || t.notified) return@forEach
            if (t.timeMillis > now) {
                schedule(ctx, t)
            } else {
                // Waktu sudah lewat saat HP mati: beri tahu sekali sebagai "terlewat".
                NotificationHelper.show(ctx, t, late = true)
                TaskStore.update(ctx, t.id) { it.copy(notified = true) }
            }
        }
    }
}
