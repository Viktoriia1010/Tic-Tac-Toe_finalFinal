package com.example.tictactoe
import android.content.Context
import android.os.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit

data class WinResult(val winner: String, val line: List<Int>)
val victoryKonfettiPreset = Party(
    speed = 10f,
    maxSpeed = 30f,
    damping = 0.9f,
    spread = 360,
    colors = listOf(0xfce762, 0xff7171, 0x6befff, 0xa7ff7d),
    position = Position.Relative(0.5, 0.4),
    emitter = Emitter(duration = 150, TimeUnit.MILLISECONDS).max(100)
)

@Composable
fun SimpleTicTacToe(isEnglish: Boolean, buttonColor: Color, onBack: () -> Unit, textColor: Color, symbols: Pair<String, String>, isVsBot: Boolean, onVsBotChanged: (Boolean) -> Unit, isHardMode: Boolean) {


    val context = LocalContext.current
    var board by remember { mutableStateOf(List(9) { "" }) }
    var playerXTurn by remember { mutableStateOf(true) }
    var winnerResult by remember { mutableStateOf<WinResult?>(null) }
    LaunchedEffect(playerXTurn, isVsBot) {
        if (!playerXTurn && isVsBot && winnerResult == null) {
            delay(600)

            val botMove = if (isHardMode) {
                findBestMove(board, "O", "X")
            } else {
                val emptyIndices = board.indices.filter { board[it] == "" }
                if (emptyIndices.isNotEmpty()) emptyIndices.random() else -1
            }

            if (botMove != -1) {
                val newBoard = board.toMutableList()
                newBoard[botMove] = "O"
                board = newBoard
                playerXTurn = true
                winnerResult = checkWinner(newBoard)
            }
        }
    }
    var isVsBot by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = when {
                    winnerResult?.winner == "Draw" -> if (isEnglish) "Draw!" else "Ничья!"
                    winnerResult != null -> {
                        val winningSymbol =
                            if (winnerResult!!.winner == "X") symbols.first else symbols.second
                        (if (isEnglish) "Winner: " else "Победил: ") + winningSymbol
                    }

                    else -> {
                        val currentTurnSymbol = if (playerXTurn) symbols.first else symbols.second
                        (if (isEnglish) "Turn: " else "Ходит: ") + currentTurnSymbol
                    }
                },
                color = textColor,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(24.dp))

            LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.size(300.dp)) {
                items(9) { index ->
                    val isWinningCell = winnerResult?.line?.contains(index) == true
                    Button(
                        onClick = {
                            if (board[index] == "" && winnerResult == null) {
                                triggerVibration(context)
                                val newBoard = board.toMutableList()
                                newBoard[index] = if (playerXTurn) "X" else "O"
                                board = newBoard
                                playerXTurn = !playerXTurn
                                winnerResult = checkWinner(board)
                            }
                        },
                        modifier = Modifier.padding(4.dp).size(90.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isWinningCell) Color(0xFFFFD700) else buttonColor
                        )
                    ) {
                        val cellText = when (board[index]) {
                            "X" -> symbols.first
                            "O" -> symbols.second
                            else -> ""
                        }

                        Text(
                            text = cellText,
                            fontSize = 36.sp,
                            color = if (isWinningCell) Color.Black else textColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    board = List(9) { "" }
                    winnerResult = null
                    playerXTurn = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
            ) {
                Text(if (isEnglish) "Restart" else "Заново")
            }

            TextButton(onClick = onBack) {
                Text(if (isEnglish) "Back" else "Назад", color = buttonColor)
            }
        }
    }
    if (winnerResult != null && winnerResult?.winner == "X") {
        KonfettiView(
            modifier = Modifier.fillMaxSize(),
            parties = listOf(victoryKonfettiPreset)
        )
    }
}



fun checkWinner(board: List<String>): WinResult? {
    val lines = listOf(listOf(0,1,2), listOf(3,4,5), listOf(6,7,8), listOf(0,3,6), listOf(1,4,7), listOf(2,5,8), listOf(0,4,8), listOf(2,4,6))
    for (line in lines) {
        if (board[line[0]].isNotEmpty() && board[line[0]] == board[line[1]] && board[line[0]] == board[line[2]]) {
            return WinResult(board[line[0]], line)
        }
    }
    if (board.none { it.isEmpty() }) return WinResult("Draw", emptyList())
    return null
}

fun triggerVibration(context: Context) {

    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        "DEPRECATION"
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    vibrator?.let {
        if (it.hasVibrator()) {
            it.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }
}
fun findBestMove(board: List<String>, botSymbol: String, playerSymbol: String): Int {
    // 1. Если бот может выиграть ОДНИМ ходом — выигрываем!
    for (i in board.indices) {
        if (board[i] == "") {
            val nextBoard = board.toMutableList()
            nextBoard[i] = botSymbol
            if (checkWinner(nextBoard)?.winner == botSymbol) return i
        }
    }

    // 2. Если игрок может выиграть следующим ходом — БЛОКИРУЕМ его!
    for (i in board.indices) {
        if (board[i] == "") {
            val nextBoard = board.toMutableList()
            nextBoard[i] = playerSymbol
            // ДОПИСАЛИ ?.winner
            if (checkWinner(nextBoard)?.winner == playerSymbol) return i
        }
    }

    // 3. Тактика: занимаем центр, если он пуст
    if (board[4] == "") return 4

    // 4. Занимаем углы, если они свободны
    val corners = listOf(0, 2, 6, 8)
    val emptyCorners = corners.filter { board[it] == "" }
    if (emptyCorners.isNotEmpty()) return emptyCorners.random()

    // 5. Если ничего не осталось — берем любую свободную клетку
    val emptyIndices = board.indices.filter { board[it] == "" }
    if (emptyIndices.isNotEmpty()) return emptyIndices.random()

    return -1
}