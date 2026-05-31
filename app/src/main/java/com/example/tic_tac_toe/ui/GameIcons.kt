package com.example.tic_tac_toe.ui

fun getIcons(symbolSet: Int): Pair<String, String> {
    return when (symbolSet) {
        1 -> "🐶" to "🐱" // Собака и Кошка
        2 -> "🔥" to "💧" // Огонь и Вода
        else -> "X" to "O" // Стандартные
    }
}