package com.example.tictactoe

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import android.app.Activity
import android.view.View
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.tic_tac_toe.ui.RecordsScreen



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settingsManager = SettingsManager(this)

        setContent {
            var timeLeft by remember { mutableIntStateOf(5) }
            val context = LocalContext.current
            val gamePrefs = remember {
                context.getSharedPreferences("game_prefs", android.content.Context.MODE_PRIVATE)
            }
            var isBlitzMode by remember {
                mutableStateOf(gamePrefs.getBoolean("blitz_mode_key", false))
            }
            var isHardMode by remember { mutableStateOf(settingsManager.getHardMode()) }
            val sharedPreferences = getSharedPreferences("Settings", Context.MODE_PRIVATE)
            var vsBotEnabled by remember {
                mutableStateOf(sharedPreferences.getBoolean("VS_BOT", false))
            }
            val updateVsBot = { enabled: Boolean ->
                vsBotEnabled = enabled
                sharedPreferences.edit().putBoolean("VS_BOT", enabled).apply()
            }

            var showSplash by remember { mutableStateOf(true) }
            var isEnglish by remember { mutableStateOf(settingsManager.getLanguage()) }
            var accentColor by remember { mutableStateOf(Color(settingsManager.getColor())) }
            var currentScreen by remember { mutableStateOf("menu") }

            var isDarkMode by remember { mutableStateOf(settingsManager.isDarkMode()) }
            val view = LocalView.current
            SideEffect {
                val window = (view.context as Activity).window

                window.statusBarColor = if (isDarkMode) Color.Black.toArgb() else Color.White.toArgb()

                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDarkMode
            }
            val backgroundColor = if (isDarkMode) Color(0xFF121212) else Color.White
            val textColor = if (isDarkMode) Color.White else Color.Black
            var symbolSet by remember {
                mutableIntStateOf(sharedPreferences.getInt("SYMBOL_SET", 0))
            }
            val updateSymbolSet = { newSet: Int ->
                symbolSet = newSet
                sharedPreferences.edit().putInt("SYMBOL_SET", newSet).apply()
            }

            val symbols = when(symbolSet) {
                1 -> Pair("🐱", "🐶")
                2 -> Pair("🔥", "❄️")
                else -> Pair("X", "O")
            }

            if (showSplash) {
                SplashScreen(
                    currentButtonColor = accentColor,
                    isDarkMode = isDarkMode,
                    onFinished = { showSplash = false }
                )
            } else {


                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = backgroundColor
                ) {}


                MaterialTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = backgroundColor
                    ) {
                        when (currentScreen) {
                            "menu" -> MenuScreen(
                                isEnglish = isEnglish,
                                buttonColor = accentColor,
                                textColor = textColor,
                                onStartGame = { currentScreen = "game" },
                                onShowSettings = { currentScreen = "settings" },
                                onOpenRecords = { currentScreen = "records" },
                                onNavigateToRecords = { currentScreen = "records" },

                                onExit = {
                                    (context as? Activity)?.finishAndRemoveTask()
                                }
                            )

                            "game" -> SimpleTicTacToe(
                                isEnglish = isEnglish,
                                buttonColor = accentColor,
                                textColor = textColor,
                                isVsBot = vsBotEnabled,
                                isHardMode=isHardMode,
                                onVsBotChanged = { updateVsBot(it) },
                                symbols = symbols,
                                isBlitzMode = isBlitzMode,
                                timeLeft = timeLeft,
                                onTimeLeftChanged = { timeLeft = it},
                                    onBack = { currentScreen = "menu" }

                            )
                            "records" -> RecordsScreen(
                                isEnglish = isEnglish,
                                textColor = textColor,
                                buttonColor = accentColor,
                                symbols = symbols,
                                onBack = { currentScreen = "menu" }
                                // playerBest и botBest здесь больше не нужны, удали их!
                            )

                            "settings" -> SettingsScreen(
                                isEnglish = isEnglish,
                                currentButtonColor = accentColor,
                                textColor = textColor,
                                isDarkMode = isDarkMode,
                                vsBotEnabled = vsBotEnabled,
                                onVsBotChanged = { updateVsBot(it) },

                                isHardMode = isHardMode,
                                onHardModeChanget = { enabled ->
                                    isHardMode = enabled
                                    settingsManager.saveHardMode(enabled)
                                },

                                onThemeChanged = { isDark ->
                                    isDarkMode = isDark
                                    settingsManager.saveDarkMode(isDark)
                                },
                                onLanguageChanged = { isEnglish = it; settingsManager.saveLanguage(it) },
                                onColorSelected = { accentColor = it; settingsManager.saveColor(it.toArgb()) },
                                currentSymbolSet = symbolSet,
                                onSymbolSetChange = { updateSymbolSet(it) },
                                isBlitzMode = isBlitzMode,
                                onBlitzChanged = { isChecked ->
                                    isBlitzMode = isChecked
                                    gamePrefs.edit().putBoolean("blitz_mode_key", isChecked).apply()
                                },
                            onBack = { currentScreen = "menu" } // Возврат в меню
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun SplashScreen(
    currentButtonColor: Color,
    isDarkMode: Boolean,
    onFinished: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(2000)
        onFinished()
    }

    val backgroundColor = if (isDarkMode) Color(0xFF121212) else Color(0xFFF5F5F5)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "X O",
            fontSize = 100.sp,
            color = currentButtonColor,
            fontWeight = FontWeight.Bold
        )
    }
}



