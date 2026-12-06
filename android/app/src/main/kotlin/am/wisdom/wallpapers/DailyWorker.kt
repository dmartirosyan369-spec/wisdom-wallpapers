package am.wisdom.wallpapers

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class DailyWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val p = Wisdom.prefs(applicationContext)
        if (p.getBoolean("auto", false)) {
            Wisdom.apply(applicationContext, Wisdom.dayNumber(), p.getInt("target", 2))
            Wisdom.schedule(applicationContext, true)
        }
        return Result.success()
    }
}
