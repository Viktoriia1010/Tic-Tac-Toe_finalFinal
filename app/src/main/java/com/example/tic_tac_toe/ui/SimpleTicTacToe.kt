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
fun SimpleTicTacToe(isEnglish: Boolean,
                    buttonColor: Color,
                    onBack: () -> Unit,
                    textColor: Color,
                    symbols: Pair<String,
                            String>, isVsBot: Boolean, onVsBotChanged: (Boolean) -> Unit, isHardMode: Boolean,  isBlitzMode: Boolean,     timeLeft: Int,   onTimeLeftChanged: (Int) -> Unit   ) {
    val context = LocalContext.current
    var isTimerActive by remember { mutableStateOf(true) }
    var board by remember { mutableStateOf(List(9) { "" }) }
    var playerXTurn by remember { mutableStateOf(true) }
    var winnerResult by remember { mutableStateOf<WinResult?>(null) }
    LaunchedEffect(playerXTurn, isVsBot) {
        if (!playerXTurn && isVsBot && winnerResult == null) {
            if (winnerResult != null) {
                isTimerActive = false
                return@LaunchedEffect

            }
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
    var localTimeDisplay by remember { mutableIntStateOf(5) }

    LaunchedEffect(key1 = playerXTurn, key2 = isBlitzMode, key3 = isVsBot) {

        if (!isBlitzMode || winnerResult != null) {
            return@LaunchedEffect
        }

        var localTime = 5
        localTimeDisplay = localTime
        onTimeLeftChanged(localTime)

        while (localTime > 0) {
            delay(2000)
            localTime--
            localTimeDisplay = localTime
            onTimeLeftChanged(localTime)
        }

        if (winnerResult == null) {
            playerXTurn = !playerXTurn
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (winnerResult == null && isBlitzMode) {
                Text(
                    text = if (playerXTurn) {
                        if (isEnglish) "Time left: $localTimeDisplay sec" else "Осталось: $localTimeDisplay сек"
                    } else {
                        if (isVsBot) (if (isEnglish) "Bot is thinking..." else "Бот думает...")
                        else (if (isEnglish) "Player 2" else "Ход игрока 2")
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (localTimeDisplay <= 2 && playerXTurn) Color.Red else textColor,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            Text(
                text = when {
                    // 1. Проверяем, заполнена ли доска и нет ли победителя
                    board.none { it.isEmpty() } && winnerResult == null ->
                        if (isEnglish) "Draw!" else "Ничья!"

                    // 2. Если есть победитель
                    winnerResult != null -> {
                        val winningSymbol = if (winnerResult!!.winner == "X") symbols.first else symbols.second
                        if (isEnglish) "Winner: $winningSymbol" else "Победитель: $winningSymbol"
                    }

                    // 3. Если игра продолжается
                    else -> {
                        val currentTurnSymbol = if (playerXTurn) symbols.first else symbols.second
                        if (isEnglish) "Turn: $currentTurnSymbol" else "Ходит: $currentTurnSymbol"
                    }
                },
                color = textColor,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(24.dp))

            LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.size(300.dp)) {
                items(count = 9) { index ->
                    val isBotThinking = !playerXTurn && isVsBot

                    Button(
                        onClick = {
                            val isBotTurn = !playerXTurn && isVsBot

                            if (!isBotTurn && board[index] == "" && winnerResult == null) {
                                triggerVibration(context)
                                val newBoard = board.toMutableList()
                                newBoard[index] = if (playerXTurn) "X" else "O"
                                board = newBoard

                                // 2. ОДИН РАЗ проверяем победителя
                                val result = checkWinner(newBoard)
                                if (result != null) {
                                    winnerResult = result
                                    // 3. Выбираем вибрацию: смех для 2-го игрока, обычная для 1-го
                                    if (!isVsBot && !playerXTurn) {
                                        triggerLaughVibration(context) // Ходил "O" (2-й игрок)
                                    } else {
                                        triggerVibration(context)      // Ходил "X" (1-й игрок)
                                    }
                                } else {
                                    // Если никто не выиграл — передаем ход
                                    playerXTurn = !playerXTurn
                                }

                                if (isBlitzMode) {
                                    onTimeLeftChanged(5)
                                }
                            }
                        },
                        modifier = Modifier.padding(4.dp).size(90.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = board[index].isEmpty() && winnerResult == null && !isBotThinking,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (winnerResult?.line?.contains(index) == true) Color.Yellow else buttonColor,
                            disabledContainerColor = if (winnerResult?.line?.contains(index) == true) Color.Yellow else buttonColor,
                            contentColor = Color.Black,
                            disabledContentColor = Color.Black
                        )
                    ) {
                        Text(
                            text = when (board[index]) {
                                "X" -> symbols.first
                                "O" -> symbols.second
                                else -> ""
                            },
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            onTimeLeftChanged(5)


            Button(
                onClick = {
                    board = List(9) { "" }
                    winnerResult = null
                    playerXTurn = true

                    onTimeLeftChanged(5)

                    isTimerActive = isBlitzMode
                },


                colors = ButtonDefaults.buttonColors(containerColor = buttonColor)

            ) {
                Text(text = if (isEnglish) "Restart" else "Заново")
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
    val winningPositions = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // Горизонтали
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // Вертикали
        listOf(0, 4, 8), listOf(2, 4, 6)                 // Диагонали
    )

    for (line in winningPositions) {
        if (board[line[0]] != "" &&
            board[line[0]] == board[line[1]] &&
            board[line[0]] == board[line[2]]) {
            // ВАЖНО: здесь мы возвращаем не только победителя, но и САМУ ЛИНИЮ
            return WinResult(board[line[0]], line)
        }
    }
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
// Функция, которая проверяет, есть ли победитель на текущей виртуальной доске
fun checkVirtualWinner(board: List<String>): String {
    val winPositions = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // Строки
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // Столбцы
        listOf(0, 4, 8), listOf(2, 4, 6)                   // Диагонали
    )
    for (pos in winPositions) {
        if (board[pos[0]].isNotEmpty() && board[pos[0]] == board[pos[1]] && board[pos[1]] == board[pos[2]]) {
            return board[pos[0]] // Возвращает "X" или "O"
        }
    }
    return ""
}

// Сам "Адский" алгоритм Минимакс
fun minimax(board: MutableList<String>, depth: Int, isMaximizing: Boolean): Int {
    val winner = checkVirtualWinner(board)
    if (winner == "O") return 10 - depth  // Бот выиграл (чем быстрее, тем лучше)
    if (winner == "X") return depth - 10  // Игрок выиграл (бот пытается этого не допустить)
    if (!board.contains("")) return 0     // Ничья

    if (isMaximizing) {
        var bestScore = Int.MIN_VALUE
        for (i in 0..8) {
            if (board[i].isEmpty()) {
                board[i] = "O" // Пробуем ход бота
                val score = minimax(board, depth + 1, false)
                board[i] = "" // Отменяем ход
                bestScore = maxOf(score, bestScore)
            }
        }
        return bestScore
    } else {
        var bestScore = Int.MAX_VALUE
        for (i in 0..8) {
            if (board[i].isEmpty()) {
                board[i] = "X" // Пробуем твой гипотетический ход
                val score = minimax(board, depth + 1, true)
                board[i] = "" // Отменяем ход
                bestScore = minOf(score, bestScore)
            }
        }
        return bestScore
    }
}

// Главная функция, которую мы вызываем, когда наступает ход бота
fun findBestMove(currentBoard: List<String>): Int {
    var bestScore = Int.MIN_VALUE
    var bestMove = -1
    val boardCopy = currentBoard.toMutableList()

    for (i in 0..8) {
        if (boardCopy[i].isEmpty()) {
            boardCopy[i] = "O" // Делаем пробный ход
            val score = minimax(boardCopy, 0, false)
            boardCopy[i] = "" // Откатываем назад

            if (score > bestScore) {
                bestScore = score
                bestMove = i
            }
        }
    }
    // Если по какой-то причине ходить некуда, просто ищем первую пустую
    return if (bestMove != -1) bestMove else currentBoard.indexOfFirst { it.isEmpty() }
}
fun triggerLaughVibration(context: Context) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    // Создаем ритм смеха: 50мс вибрируем, 50мс пауза, 50мс вибрируем...
    val timings = longArrayOf(0, 50, 50, 50, 50, 50)
    val amplitudes = intArrayOf(0, 200, 0, 200, 0, 200) // 200 — это сила вибрации

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createWaveform(timings, -1))
    } else {
        vibrator.vibrate(timings, -1)
    }
}