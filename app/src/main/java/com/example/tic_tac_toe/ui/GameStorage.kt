import android.content.Context

object GameStorage {
    private const val PREFS_NAME = "tic_tac_toe_records"

    // Ключи для рекордов
    private const val BEST_TIME_PLAYER = "best_time_player"
    private const val BEST_TIME_BOT = "best_time_bot"

    fun saveBestTime(context: Context, isPlayer: Boolean, time: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (isPlayer) BEST_TIME_PLAYER else BEST_TIME_BOT

        val currentBest = prefs.getInt(key, 999)

        if (time < currentBest) {
            prefs.edit().putInt(key, time).apply()
        }
    }

    fun getBestTime(context: Context, isPlayer: Boolean): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(if (isPlayer) BEST_TIME_PLAYER else BEST_TIME_BOT, 0)
    }
}