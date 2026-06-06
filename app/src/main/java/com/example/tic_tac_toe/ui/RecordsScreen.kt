package com.example.tic_tac_toe.ui
import android.R
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RecordsScreen(
    isEnglish: Boolean,
    onBack: () -> Unit,
    textColor: Color,
    symbols: Pair<String, String>,
    buttonColor: Color
) {
    val context = LocalContext.current
    val bestPlayerTime = GameStorage.getBestTime(context, isPlayer = true)
    val bestSecondPlayerTime = GameStorage.getBestTime(context, isPlayer = false)
    var showConfirmDialog by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 40.dp)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = if (isEnglish) "Best Time" else "Лучшее время",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )

        Spacer(modifier = Modifier.height(24.dp))
        val timeLabel = if (isEnglish) "sec" else "сек"

        Text(
            text = "${symbols.first}: ${if (bestPlayerTime == 0) "—" else "$bestPlayerTime $timeLabel"}",
            fontSize = 24.sp,
            color = textColor
        )

        Text(
            text = "${symbols.second}: ${if (bestSecondPlayerTime == 0) "—" else "$bestSecondPlayerTime $timeLabel"}",
            fontSize = 24.sp,
            color = textColor
        )

        Spacer(modifier = Modifier.weight(1f))
        var showConfirmDialog by remember { mutableStateOf(false) }

        Button(
            onClick = {
                // ПРОСТО ОТКРЫВАЕМ ОКНО
                showConfirmDialog = true
            },
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(60.dp)
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Red
            )
        ) {
            Text(if (isEnglish) "Reset Records" else "Сбросить рекорды", color = Color.White)
        }

        if (showConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                modifier = Modifier.padding(horizontal = 24.dp),
                title = {
                    Text(if (isEnglish) "Reset Data" else "Сброс данных")
                },
                text = {
                    Text(if (isEnglish)
                        "Are you sure? All records will be deleted forever."
                    else "Вы уверены? Все рекорды будут удалены навсегда.")
                },
                confirmButton = {
                    // ВАЖНО: Мы используем обычный Button вместо TextButton,
                    // чтобы была заливка цветом
                    Button(
                        onClick = {
                            // 1. Очищаем правильный файл
                            val prefs = context.getSharedPreferences("game_records", Context.MODE_PRIVATE)
                            prefs.edit().clear().apply()

                            // 2. Toast
                            Toast.makeText(
                                context,
                                if (isEnglish) "Records are reset!" else "Рекорды сброшены!",
                                Toast.LENGTH_SHORT
                            ).show()

                            // 3. Закрываем окно
                            showConfirmDialog = false
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.5f) // Компактная ширина
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text(
                            text = if (isEnglish) "Reset" else "Да, сбросить",
                            color = Color.White
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showConfirmDialog = false },
                        colors = ButtonDefaults.textButtonColors(contentColor = buttonColor)
                    ) {
                        Text(if (isEnglish) "Cancel" else "Отмена")
                    }
                })

        }
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(60.dp)
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
        ) {
            Text(
                text = if (isEnglish) "Back" else "Назад",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
              color=textColor
            )
        }
    }

}
