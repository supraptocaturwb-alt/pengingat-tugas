package com.pengingat.tugas

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Penyimpanan tugas sederhana (SharedPreferences, format JSON). */
object TaskStore {
    private const val PREFS = "tugas_prefs"
    private const val KEY = "daftar"

    @Synchronized
    fun load(ctx: Context): MutableList<Task> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            ?: return mutableListOf()
        val out = mutableListOf<Task>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(
                    Task(
                        id = o.getLong("id"),
                        title = o.getString("title"),
                        timeMillis = o.getLong("time"),
                        done = o.optBoolean("done", false),
                        notified = o.optBoolean("notified", false)
                    )
                )
            }
        } catch (_: Exception) {
        }
        return out
    }

    @Synchronized
    fun save(ctx: Context, list: List<Task>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("title", it.title)
                    .put("time", it.timeMillis)
                    .put("done", it.done)
                    .put("notified", it.notified)
            )
        }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply()
    }

    @Synchronized
    fun update(ctx: Context, id: Long, change: (Task) -> Task) {
        val list = load(ctx)
        val i = list.indexOfFirst { it.id == id }
        if (i >= 0) {
            list[i] = change(list[i])
            save(ctx, list)
        }
    }
}
