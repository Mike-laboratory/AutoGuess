package com.example.autoguess

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

data class CarBrand(
    val name: String,
    val country: String,
    val accent: Color
)

private val brands = listOf(
    CarBrand("BMW", "Германия", Color(0xFF4DA3FF)),
    CarBrand("Mercedes-Benz", "Германия", Color(0xFFE7E7E7)),
    CarBrand("Audi", "Германия", Color(0xFFE21D2B)),
    CarBrand("Toyota", "Япония", Color(0xFFFF3030)),
    CarBrand("Honda", "Япония", Color(0xFFE60012)),
    CarBrand("Nissan", "Япония", Color(0xFFE21D2B)),
    CarBrand("Ford", "США", Color(0xFF3B8DFF)),
    CarBrand("Chevrolet", "США", Color(0xFFFFC400)),
    CarBrand("Volkswagen", "Германия", Color(0xFF4A91FF)),
    CarBrand("Porsche", "Германия", Color(0xFFFFB300)),
    CarBrand("Ferrari", "Италия", Color(0xFFFF2020)),
    CarBrand("Lamborghini", "Италия", Color(0xFFFFD21F)),
    CarBrand("Tesla", "США", Color(0xFFE82127)),
    CarBrand("Volvo", "Швеция", Color(0xFF7FB4E8)),
    CarBrand("Subaru", "Япония", Color(0xFF5C9BE8)),
    CarBrand("Mitsubishi", "Япония", Color(0xFFE21D2B)),
    CarBrand("Kia", "Южная Корея", Color(0xFFE63B3B)),
    CarBrand("Hyundai", "Южная Корея", Color(0xFF4EA2FF)),
    CarBrand("Lada", "Россия", Color(0xFF3A9BFF)),
    CarBrand("Skoda", "Чехия", Color(0xFF8BE05D))
)

enum class Screen { MENU, GAME, RESULT, GARAGE, RECORDS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AutoGuessApp() }
    }
}

@Composable
fun AutoGuessApp() {
    var screen by remember { mutableStateOf(Screen.MENU) }
    var hardMode by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var streak by remember { mutableIntStateOf(0) }
    var correctAnswers by remember { mutableIntStateOf(0) }
    var questionNumber by remember { mutableIntStateOf(1) }
    var current by remember { mutableStateOf(brands.random()) }
    var options by remember { mutableStateOf(makeOptions(current)) }
    var selected by remember { mutableStateOf<String?>(null) }
    var unlocked by remember { mutableStateOf(setOf("BMW", "Toyota", "Lada")) }

    fun startGame() {
        score = 0
        lives = 3
        streak = 0
        correctAnswers = 0
        questionNumber = 1
        selected = null
        current = brands.random()
        options = makeOptions(current)
        screen = Screen.GAME
    }

    fun answer(value: String) {
        if (selected != null) return
        selected = value
        if (value == current.name) {
            val points = if (hardMode) 200 else 100
            score += points + streak * 10
            streak++
            correctAnswers++
            unlocked = unlocked + current.name
        } else {
            lives--
            streak = 0
        }
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF07101D)
        ) {
            when (screen) {
                Screen.MENU -> MenuScreen(
                    hardMode = hardMode,
                    onHardMode = { hardMode = it },
                    onPlay = { startGame() },
                    onGarage = { screen = Screen.GARAGE },
                    onRecords = { screen = Screen.RECORDS }
                )

                Screen.GAME -> GameScreen(
                    brand = current,
                    options = options,
                    score = score,
                    lives = lives,
                    streak = streak,
                    number = questionNumber,
                    correctAnswers = correctAnswers,
                    hardMode = hardMode,
                    selected = selected,
                    onAnswer = { answer(it) },
                    onNext = {
                        if (lives <= 0 || questionNumber >= 20) {
                            if (score > best) best = score
                            screen = Screen.RESULT
                        } else {
                            questionNumber++
                            selected = null
                            current = brands.random()
                            options = makeOptions(current)
                        }
                    }
                )

                Screen.RESULT -> ResultScreen(
                    score = score,
                    correctAnswers = correctAnswers,
                    best = best,
                    onAgain = { startGame() },
                    onMenu = { screen = Screen.MENU }
                )

                Screen.GARAGE -> GarageScreen(
                    unlocked = unlocked,
                    onBack = { screen = Screen.MENU }
                )

                Screen.RECORDS -> RecordsScreen(
                    best = best,
                    onBack = { screen = Screen.MENU }
                )
            }
        }
    }
}

private fun makeOptions(correct: CarBrand): List<CarBrand> {
    val others = brands.filter { it.name != correct.name }.shuffled().take(3)
    return (others + correct).shuffled()
}

@Composable
fun MenuScreen(
    hardMode: Boolean,
    onHardMode: (Boolean) -> Unit,
    onPlay: () -> Unit,
    onGarage: () -> Unit,
    onRecords: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(36.dp))
        Text("CAR", fontSize = 48.sp, fontWeight = FontWeight.Black, color = Color.White)
        Text("MASTER", fontSize = 48.sp, fontWeight = FontWeight.Black, color = Color(0xFF38A8FF))
        Text("УГАДАЙ МАРКУ АВТО", color = Color(0xFF7BD2FF), fontSize = 18.sp)

        Spacer(Modifier.height(20.dp))

        CarSilhouette(
            modifier = Modifier.fillMaxWidth().height(190.dp),
            accent = Color(0xFF19A9FF)
        )

        Button(
            onClick = onPlay,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF20C84A)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("ИГРАТЬ", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF101C2C)).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (hardMode) "СЛОЖНЫЙ РЕЖИМ" else "ЛЁГКИЙ РЕЖИМ",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold
            )
            Switch(checked = hardMode, onCheckedChange = onHardMode)
        }

        Spacer(Modifier.height(12.dp))
        MenuButton("🚗  ГАРАЖ", onGarage)
        Spacer(Modifier.height(8.dp))
        MenuButton("🏆  РЕКОРДЫ", onRecords)
    }
}

@Composable
fun MenuButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(text, fontSize = 17.sp)
    }
}

@Composable
fun GameScreen(
    brand: CarBrand,
    options: List<CarBrand>,
    score: Int,
    lives: Int,
    streak: Int,
    number: Int,
    correctAnswers: Int,
    hardMode: Boolean,
    selected: String?,
    onAnswer: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("⭐ $score", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("❤️ $lives", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("🔥 $streak", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))

        Text(
            if (hardMode) "СЛОЖНЫЙ РЕЖИМ" else "ЛЁГКИЙ РЕЖИМ",
            color = if (hardMode) Color(0xFFFF4545) else Color(0xFF49E66D),
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        CarSilhouette(
            modifier = Modifier.fillMaxWidth().height(250.dp),
            accent = brand.accent
        )

        if (!hardMode) {
            LogoBadge(brand)
        }

        Spacer(Modifier.height(12.dp))
        Text("Какая марка автомобиля?", fontSize = 19.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(12.dp))

        options.forEach { option ->
            val isCorrect = selected != null && option.name == brand.name
            val isWrong = selected == option.name && option.name != brand.name

            val bg = when {
                isCorrect -> Color(0xFF178E38)
                isWrong -> Color(0xFFB3261E)
                else -> Color(0xFF172437)
            }

            Box(
                Modifier.fillMaxWidth().height(54.dp).padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(bg)
                    .clickable { onAnswer(option.name) },
                contentAlignment = Alignment.Center
            ) {
                Text(option.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("$number / 20    Правильно: $correctAnswers", color = Color.LightGray)

        if (selected != null) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF20C84A))
            ) {
                Text(if (lives <= 0) "РЕЗУЛЬТАТ" else "ДАЛЬШЕ", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun LogoBadge(brand: CarBrand) {
    Row(
        modifier = Modifier.clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF111C2A))
            .border(1.dp, brand.accent, RoundedCornerShape(14.dp))
            .padding(horizontal = 18.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(42.dp).clip(RoundedCornerShape(50))
                .background(brand.accent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                brand.name.take(2).uppercase(),
                color = Color.Black,
                fontWeight = FontWeight.Black
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(brand.name.uppercase(), fontWeight = FontWeight.Black)
    }
}

@Composable
fun CarSilhouette(modifier: Modifier, accent: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val car = Path().apply {
            moveTo(w * .12f, h * .65f)
            lineTo(w * .22f, h * .48f)
            lineTo(w * .36f, h * .40f)
            lineTo(w * .48f, h * .23f)
            lineTo(w * .67f, h * .24f)
            lineTo(w * .79f, h * .42f)
            lineTo(w * .89f, h * .49f)
            lineTo(w * .94f, h * .66f)
            lineTo(w * .91f, h * .76f)
            lineTo(w * .15f, h * .76f)
            close()
        }

        drawPath(car, color = Color.Black)
        drawPath(car, color = accent, style = Stroke(width = 5f))

        drawCircle(Color(0xFF0A101A), w * .19f, Offset(w * .27f, h * .76f))
        drawCircle(Color(0xFF0A101A), w * .19f, Offset(w * .76f, h * .76f))

        drawCircle(Color(0xFF2B3442), w * .09f, Offset(w * .27f, h * .76f))
        drawCircle(Color(0xFF2B3442), w * .09f, Offset(w * .76f, h * .76f))

        drawLine(
            accent,
            Offset(w * .25f, h * .57f),
            Offset(w * .35f, h * .54f),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        drawLine(
            accent,
            Offset(w * .67f, h * .54f),
            Offset(w * .78f, h * .57f),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun ResultScreen(score: Int, best: Int, onAgain: () -> Unit, onMenu: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🏆", fontSize = 72.sp)
        Text("ОТЛИЧНО!", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Color(0xFF55E85F))
        Spacer(Modifier.height(15.dp))
        Text("ТВОЙ РЕЗУЛЬТАТ", color = Color.LightGray)
        Text("$score", fontSize = 54.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD33D))
        Spacer(Modifier.height(8.dp))
        Text("Лучший результат: $best", color = Color(0xFF5BC7FF))
        Spacer(Modifier.height(30.dp))
        Button(onClick = onAgain, Modifier.fillMaxWidth().height(56.dp)) {
            Text("ИГРАТЬ СНОВА", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = onMenu, Modifier.fillMaxWidth().height(52.dp)) {
            Text("В МЕНЮ")
        }
    }
}

@Composable
fun GarageScreen(unlocked: Set<String>, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
            }
            Text("ГАРАЖ", fontSize = 28.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.weight(1f))
            Text("${unlocked.size}/20")
        }

        Spacer(Modifier.height(12.dp))

        Column(Modifier.fillMaxWidth()) {
            brands.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { brand ->
                        GarageCard(
                            brand = brand,
                            unlocked = brand.name in unlocked,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun GarageCard(brand: CarBrand, unlocked: Boolean, modifier: Modifier) {
    Card(
        modifier = modifier.padding(5.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111D2D))
    ) {
        Column(
            Modifier.fillMaxWidth().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (unlocked) {
                CarSilhouette(Modifier.fillMaxWidth().height(70.dp), brand.accent)
                Text(brand.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            } else {
                Text("🔒", fontSize = 40.sp)
                Text("ЗАКРЫТО", fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun RecordsScreen(best: Int, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
            }
            Text("РЕКОРДЫ", fontSize = 28.sp, fontWeight = FontWeight.Black)
        }

        Spacer(Modifier.height(80.dp))
        Text("🏆", fontSize = 70.sp)
        Spacer(Modifier.height(15.dp))
        Text("ЛУЧШИЙ РЕЗУЛЬТАТ", color = Color.LightGray)
        Text("$best", fontSize = 56.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD33D))
    }
}
