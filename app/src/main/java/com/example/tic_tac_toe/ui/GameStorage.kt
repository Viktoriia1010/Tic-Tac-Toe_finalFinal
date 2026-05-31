import android.content.Context

object GameStorage {
    private const val PREFS_NAME = "game_records" // Одинаковое имя файла

    // Используем ОДИНАКОВЫЕ ключи для записи и чтения
    private const val KEY_PLAYER = "BestTimeX"
    private const val KEY_BOT = "BestTime0"

    fun saveBestTime(context: Context, isPlayer: Boolean, time: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (isPlayer) KEY_PLAYER else KEY_BOT

        val currentBest = prefs.getInt(key, 999)
        if (time < currentBest) {
            prefs.edit().putInt(key, time).apply()
        }
    }

    fun getBestTime(context: Context, isPlayer: Boolean): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (isPlayer) KEY_PLAYER else KEY_BOT
        return prefs.getInt(key, 0) // Если 0 — значит рекорда еще нет
    }
}