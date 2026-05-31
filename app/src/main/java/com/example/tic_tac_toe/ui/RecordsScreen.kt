package com.example.tic_tac_toe.ui
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 40.dp)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Заголовок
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

        Spacer(modifier = Modifier.weight(1f)) // Это выталкивает кнопку вниз

        // Кнопка назад
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth(0.7f) // Делаем кнопку такой же ширины, как в меню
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
