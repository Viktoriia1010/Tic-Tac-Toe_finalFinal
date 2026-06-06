package com.example.tictactoe
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun SettingsScreen(
    isEnglish: Boolean,
    isDarkMode: Boolean,
    vsBotEnabled: Boolean,
    onVsBotChanged: (Boolean) -> Unit,
    isHardMode: Boolean,
    onHardModeChanget: (Boolean) -> Unit,
    currentButtonColor: Color,
    textColor: Color,
    onLanguageChanged: (Boolean) -> Unit,
    onThemeChanged: (Boolean) -> Unit,
    onColorSelected: (Color) -> Unit,
    onBack: () -> Unit,
    currentSymbolSet: Int,
    onSymbolSetChange:(Int) -> Unit,
    isBlitzMode: Boolean,
    onBlitzChanged: (Boolean) -> Unit

) {

    val cardBackgroundColor = if (isDarkMode) Color(0xFF252525) else Color(0xFFF0F0F0)
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp) // Отступы от краев экрана
            .verticalScroll(scrollState), // ЭТО ВКЛЮЧАЕТ ПРОКРУТКУ
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isEnglish) "Settings" else "Настройки",
            color = textColor,
            fontSize = 32.sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBackgroundColor, shape = RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isEnglish) "English Language" else "Английский язык",
                    color = textColor,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Switch(checked = isEnglish, onCheckedChange = onLanguageChanged,colors = SwitchDefaults.colors(
                    checkedThumbColor = currentButtonColor,
                    checkedTrackColor = currentButtonColor.copy(alpha = 0.5f)
                ))
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 0.5.dp,
                color = textColor.copy(alpha = 0.1f)
            )


            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isEnglish) "Dark Mode" else "Темная тема",
                    color = textColor,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Switch(checked = isDarkMode, onCheckedChange = onThemeChanged, colors = SwitchDefaults.colors(
                    checkedThumbColor = currentButtonColor,
                    checkedTrackColor = currentButtonColor.copy(alpha = 0.5f)
                ))
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 0.5.dp,
                color = textColor.copy(alpha = 0.1f)
            )


            Text(
                text = if (isEnglish) "Choose Symbols" else "Выбор символов",
                color = textColor,
                fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Button(
                    onClick = { onSymbolSetChange(0) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (currentSymbolSet == 0) currentButtonColor else Color.Gray
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("X O", color = Color.White)
                }


                Button(
                    onClick = { onSymbolSetChange(1) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (currentSymbolSet == 1) currentButtonColor else Color.Gray
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("🐱🐶")
                }


                Button(
                    onClick = { onSymbolSetChange(2) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (currentSymbolSet == 2) currentButtonColor else Color.Gray
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("🔥❄️")
                }

            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 0.5.dp,
                color = textColor.copy(alpha = 0.1f)
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isEnglish) "Play with Bot" else "Игра с ботом",
                    color = textColor,
                    fontSize = 18.sp
                )
                Switch(
                    checked = vsBotEnabled,
                    onCheckedChange = { onVsBotChanged(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = currentButtonColor,
                        checkedTrackColor = currentButtonColor.copy(alpha = 0.5f)
                    )

                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 0.5.dp,
                color = textColor.copy(alpha = 0.1f)
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isEnglish) "Hard mode" else "Повышенная сложность",
                    color = textColor,
                    fontSize = 18.sp
                )
                Switch(
                    checked = isHardMode,
                    onCheckedChange = { onHardModeChanget(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = currentButtonColor,
                        checkedTrackColor = currentButtonColor.copy(alpha = 0.5f)
                    )

                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 0.5.dp,
                color = textColor.copy(alpha = 0.1f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween // Разносим текст и свитч по краям
            ) {
                Text(
                    text = if (isEnglish) "Blitz Mode (5s)" else "Режим Блиц (5 сек)",
                    color = textColor,
                    fontSize = 18.sp // Делаем размер шрифта 18.sp, как у остальных кнопок
                )
                Switch(
                    checked = isBlitzMode,
                    onCheckedChange = { isChecked ->
                        onBlitzChanged(isChecked)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = currentButtonColor, // Делает ползунок розовым при включении
                        checkedTrackColor = currentButtonColor.copy(alpha = 0.5f) // Неоновый полупрозрачный фон
                    )
                )
            }
        }




            Spacer(modifier = Modifier.height(24.dp))


            Text(
                text = if (isEnglish) "Button Color" else "Цвет кнопок",
                fontSize = 20.sp,
                color = textColor,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            val colors = listOf(
                Color(0xFF006766),
                Color(0xFF6200EE),
                Color(0xFFD32F2F),
                Color(0xFFFF69B4),
                Color(0xFFF57C00)

            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)


            ) {
                colors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (currentButtonColor == color) 3.dp else 0.dp,
                                color = textColor,
                                shape = CircleShape
                            )
                            .clickable { onColorSelected(color) }
                    )
                }
            }


            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(0.5f).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = currentButtonColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = if (isEnglish) "Back" else "Назад")
            }
        }
    }




