package am.wisdom.wallpapers

import android.app.WallpaperManager
import android.content.Context
import android.content.SharedPreferences
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

object Wisdom {
    const val WORK_NAME = "wisdom_daily"

    fun prefs(ctx: Context): SharedPreferences =
        ctx.getSharedPreferences("wisdom", Context.MODE_PRIVATE)

    fun dayNumber(): Int =
        minOf(Calendar.getInstance().get(Calendar.DAY_OF_MONTH), 31)

    fun fileName(day: Int): String = String.format("day-%02d.jpg", day)

    private fun todayKey(): String {
        val c = Calendar.getInstance()
        return "${c.get(Calendar.YEAR)}-${c.get(Calendar.MONTH)}-${c.get(Calendar.DAY_OF_MONTH)}"
    }

    /** target: 0 = home screen, 1 = lock screen, 2 = both */
    fun apply(ctx: Context, day: Int, target: Int): Boolean {
        return try {
            val wm = WallpaperManager.getInstance(ctx)
            val flags = when (target) {
                0 -> WallpaperManager.FLAG_SYSTEM
                1 -> WallpaperManager.FLAG_LOCK
                else -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
            }
            ctx.assets.open(fileName(day)).use { stream ->
                wm.setStream(stream, null, true, flags)
            }
            prefs(ctx).edit().putString("last", todayKey()).apply()
            true
        } catch (e: Exception) {
            false
        }
    }

    /** If auto mode is on and today's wallpaper was not set yet, set it now. */
    fun catchUp(ctx: Context) {
        val p = prefs(ctx)
        if (p.getBoolean("auto", false) && p.getString("last", "") != todayKey()) {
            apply(ctx, dayNumber(), p.getInt("target", 2))
        }
    }

    /** Schedule the next change for just after midnight. */
    fun schedule(ctx: Context, replace: Boolean) {
        val now = Calendar.getInstance()
        val next = (now.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 5)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val delay = next.timeInMillis - now.timeInMillis
        val req = OneTimeWorkRequest.Builder(DailyWorker::class.java)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(ctx).enqueueUniqueWork(
            WORK_NAME,
            if (replace) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
            req
        )
    }

    fun cancel(ctx: Context) {
        WorkManager.getInstance(ctx).cancelUniqueWork(WORK_NAME)
    }
}
