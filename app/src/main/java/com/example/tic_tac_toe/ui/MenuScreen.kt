package com.example.tictactoe
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MenuScreen(
    isEnglish: Boolean,
    buttonColor: Color,
    textColor: Color,
    onStartGame: () -> Unit,
    onShowSettings: () -> Unit,
    onExit: () -> Unit,
    onNavigateToRecords: () -> Unit,
    onOpenRecords: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = if (isEnglish) "Tic-Tac-Toe" else "Крестики-нолики",
            fontSize = 42.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor,
            modifier = Modifier.padding(bottom = 48.dp)
        )

        Button(
            onClick = onStartGame,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(60.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
        ) {
            Text(
                text = if (isEnglish) "Start Game" else "Начать игру",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onShowSettings,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(60.dp),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(2.dp, buttonColor)
        ) {
            Text(
                text = if (isEnglish) "Settings" else "Настройки",
                fontSize = 20.sp,
                color = buttonColor
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(

            onClick = onNavigateToRecords,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(60.dp),
            shape = RoundedCornerShape(size = 16.dp),
            border = BorderStroke(width = 2.dp, color = buttonColor)
        ) {
            Text(
                text = if (isEnglish) "Records" else "Рекорды",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = buttonColor
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onExit,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(60.dp),
            shape = RoundedCornerShape(size = 16.dp),
            border = androidx.compose.foundation.BorderStroke(width = 2.dp, color = buttonColor)
        ) {
            Text(
                text = if (isEnglish) "Exit" else "Выход",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = buttonColor
            )
        }
    }
}