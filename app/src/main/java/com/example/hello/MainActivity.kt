package com.example.hello

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.hello.ui.theme.HelloTheme
import kotlinx.coroutines.delay
import kotlin.random.Random
import java.util.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import androidx.compose.runtime.LaunchedEffect


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HelloTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppTabs()
                }
            }
        }
    }
}

@Composable
fun AppTabs() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Регистрация", "Правила", "Авторы", "Настройки", "Игра")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        when (selectedTab) {
            0 -> RegistrationForm()
            1 -> RulesTab()
            2 -> AuthorsTab()
            3 -> SettingsTab()
            4 -> GameScreen()
        }
    }
}

@Composable
fun RulesTab() {
    val context = LocalContext.current
    val rulesResId = R.raw.rules

    val rulesExists = try {
        context.resources.openRawResource(rulesResId)
        true
    } catch (_: Exception) {
        false
    }

    if (rulesExists) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = false
                    loadUrl("file:///android_res/raw/rules.html")
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(text = "Файл правил не найден в res/raw/rules.html.")
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Добавь HTML-файл rules.html в папку app/src/main/res/raw/ и перезапусти приложение.")
        }
    }
}

data class Author(val name: String, val imageRes: Int)
data class Roach(
    val id: Int,
    var x: Float,
    var y: Float,
    val imageRes: Int,
    var visible: Boolean = true,
    var dx: Float = Random.nextFloat() * 4 - 2,
    var dy: Float = Random.nextFloat() * 4 - 2
)
data class Bonus(
    val id: Int,
    var x: Float,
    var y: Float,
    val imageRes: Int,
    var visible: Boolean = true
)

@Composable
fun AuthorsTab() {
    val authors = listOf(
        Author("Алина Колгинова", R.drawable.author_alina),
        Author("Мария Ивкина", R.drawable.author_maria)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        authors.forEach { author ->
            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = author.imageRes),
                    contentDescription = author.name,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = author.name, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@SuppressLint("CommitPrefEdits")
@Composable
fun SettingsTab() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("game_settings", Context.MODE_PRIVATE)

    var speed by remember { mutableFloatStateOf(prefs.getFloat("speed", 1.0f)) }
    var maxRoachesFloat by remember { mutableFloatStateOf(prefs.getInt("max_roaches", 10).toFloat()) }
    var bonusIntervalFloat by remember { mutableFloatStateOf(prefs.getInt("bonus_interval", 10).toFloat()) }
    var roundDurationFloat by remember { mutableFloatStateOf(prefs.getInt("round_duration", 60).toFloat()) }
    var savedMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Скорость игры: ${"%.2f".format(speed)}x")
        Slider(
            value = speed,
            onValueChange = { speed = it },
            valueRange = 0.5f..3f,
            steps = 20
        )

        Text("Максимум тараканов на экране: ${maxRoachesFloat.toInt()}")
        Slider(
            value = maxRoachesFloat,
            onValueChange = { maxRoachesFloat = it },
            valueRange = 1f..50f,
            steps = 49
        )

        Text("Интервал появления бонусов (сек): ${bonusIntervalFloat.toInt()}")
        Slider(
            value = bonusIntervalFloat,
            onValueChange = { bonusIntervalFloat = it },
            valueRange = 1f..60f,
            steps = 59
        )

        Text("Длительность раунда (сек): ${roundDurationFloat.toInt()}")
        Slider(
            value = roundDurationFloat,
            onValueChange = { roundDurationFloat = it },
            valueRange = 10f..600f,
            steps = 59
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                prefs.edit()
                    .putFloat("speed", speed)
                    .putInt("max_roaches", maxRoachesFloat.toInt())
                    .putInt("bonus_interval", bonusIntervalFloat.toInt())
                    .putInt("round_duration", roundDurationFloat.toInt())
                    .apply()
                savedMessage = "Сохранено"
            }) {
                Text("Сохранить")
            }

            Button(onClick = {
                speed = prefs.getFloat("speed", 1.0f)
                maxRoachesFloat = prefs.getInt("max_roaches", 10).toFloat()
                bonusIntervalFloat = prefs.getInt("bonus_interval", 10).toFloat()
                roundDurationFloat = prefs.getInt("round_duration", 60).toFloat()
                savedMessage = "Значения загружены"
            }) {
                Text("Загрузить")
            }
        }

        if (savedMessage.isNotEmpty()) {
            Text(text = savedMessage)
        }
    }
}

@Composable
fun RegistrationForm() {
    var fullName by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("М") }
    var course by remember { mutableStateOf("1 курс") }
    var expanded by remember { mutableStateOf(false) }
    var difficulty by remember { mutableFloatStateOf(1f) }
    var displayInfo by remember { mutableStateOf("") }

    val calendar = Calendar.getInstance()
    var birthDate by remember { mutableStateOf("") }
    var zodiac by remember { mutableStateOf("") }
    var zodiacRes by remember { mutableStateOf<Int?>(null) }

    val context = LocalContext.current
    val courses = listOf("1 курс", "2 курс", "3 курс", "4 курс")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Введите ФИО игрока:")
        TextField(
            value = fullName,
            onValueChange = { fullName = it },
            placeholder = { Text("ФИО") },
            modifier = Modifier.fillMaxWidth()
        )

        Text(text = "Выберите пол:")
        Row {
            RadioButton(selected = gender == "М", onClick = { gender = "М" })
            Text("М", modifier = Modifier.padding(start = 4.dp, end = 16.dp))
            RadioButton(selected = gender == "Ж", onClick = { gender = "Ж" })
            Text("Ж", modifier = Modifier.padding(start = 4.dp))
        }

        Text(text = "Выберите курс:")
        Box {
            Button(onClick = { expanded = true }) { Text(course) }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                courses.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = {
                        course = option
                        expanded = false
                    })
                }
            }
        }

        Text(text = "Сложность: ${difficulty.toInt()}")
        Slider(value = difficulty, onValueChange = { difficulty = it }, valueRange = 1f..10f, steps = 8)

        Text(text = "Выберите дату рождения:")
        Button(onClick = {
            val dpd = DatePickerDialog(
                context,
                { _, year, month, day ->
                    birthDate = "$day.${month + 1}.$year"
                    val (sign, resId) = getZodiac(day, month + 1)
                    zodiac = sign
                    zodiacRes = resId
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            dpd.show()
        }) {
            Text(birthDate.ifEmpty { "Выбрать дату" })
        }

        Button(onClick = {
            displayInfo =
                "ФИО: $fullName\nПол: $gender\nКурс: $course\nСложность: ${difficulty.toInt()}\nДата рождения: $birthDate\nЗнак зодиака: $zodiac"
        }) {
            Text("Показать данные")
        }

        if (displayInfo.isNotEmpty()) {
            Text(text = displayInfo)
            zodiacRes?.let {
                Image(
                    painter = painterResource(id = it),
                    contentDescription = "Знак зодиака",
                    modifier = Modifier.size(100.dp)
                )
            }
        }
    }
}

fun getZodiac(day: Int, month: Int): Pair<String, Int> {
    return when (month) {
        1 -> if (day < 20) "Козерог" to R.drawable.capricorn else "Водолей" to R.drawable.aquarius
        2 -> if (day < 19) "Водолей" to R.drawable.aquarius else "Рыбы" to R.drawable.pisces
        3 -> if (day < 21) "Рыбы" to R.drawable.pisces else "Овен" to R.drawable.aries
        4 -> if (day < 20) "Овен" to R.drawable.aries else "Телец" to R.drawable.taurus
        5 -> if (day < 21) "Телец" to R.drawable.taurus else "Близнецы" to R.drawable.gemini
        6 -> if (day < 21) "Близнецы" to R.drawable.gemini else "Рак" to R.drawable.cancer
        7 -> if (day < 23) "Рак" to R.drawable.cancer else "Лев" to R.drawable.leo
        8 -> if (day < 23) "Лев" to R.drawable.leo else "Дева" to R.drawable.virgo
        9 -> if (day < 23) "Дева" to R.drawable.virgo else "Весы" to R.drawable.libra
        10 -> if (day < 23) "Весы" to R.drawable.libra else "Скорпион" to R.drawable.scorpio
        11 -> if (day < 22) "Скорпион" to R.drawable.scorpio else "Стрелец" to R.drawable.sagittarius
        12 -> if (day < 22) "Стрелец" to R.drawable.sagittarius else "Козерог" to R.drawable.capricorn
        else -> "Неизвестно" to R.drawable.ic_launcher_foreground
    }
}

@Suppress("BoxWithConstraintsScopeUnused")
@Composable
fun GameScreen() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("game_settings", Context.MODE_PRIVATE)

    val speed = prefs.getFloat("speed", 1.0f)
    val maxRoaches = prefs.getInt("max_roaches", 10)
    val bonusInterval = prefs.getInt("bonus_interval", 10).toLong()
    val roundDuration = prefs.getInt("round_duration", 30).toLong()

    val roaches = remember { mutableStateListOf<Roach>() }
    val bonuses = remember { mutableStateListOf<Bonus>() }

    var score by remember { mutableStateOf(0) }
    var timeLeft by remember { mutableStateOf(roundDuration) }
    var gameOver by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val scope = this
        val screenWidth = scope.maxWidth.value
        val screenHeight = scope.maxHeight.value

// Постоянное пополнение тараканов
        LaunchedEffect(maxRoaches, gameOver) {
            while (!gameOver) {
                // Убираем "мертвых" тараканов, чтобы не засоряли список
                roaches.removeAll { !it.visible }

                // Если на экране меньше, чем нужно — добавляем
                if (roaches.size < maxRoaches) {
                    roaches.add(
                        Roach(
                            id = roaches.size,
                            x = Random.nextFloat() * (screenWidth - 60f),
                            y = Random.nextFloat() * (screenHeight - 60f),
                            dx = (Random.nextFloat() - 0.5f) * 8f,
                            dy = (Random.nextFloat() - 0.5f) * 8f,
                            imageRes = R.drawable.roach
                        )
                    )
                }

                delay(300L)
            }
        }

        // Движение тараканов
        LaunchedEffect(roaches, speed, gameOver) {
            while (!gameOver) {
                roaches.forEach { r ->
                    if (r.visible) {
                        r.x += r.dx * speed
                        r.y += r.dy * speed

                        if (r.x < 0f) { r.x = 0f; r.dx = -r.dx }
                        if (r.y < 0f) { r.y = 0f; r.dy = -r.dy }
                        if (r.x > screenWidth - 60f) { r.x = screenWidth - 60f; r.dx = -r.dx }
                        if (r.y > screenHeight - 60f) { r.y = screenHeight - 60f; r.dy = -r.dy }
                    }
                }
                delay(50L)
            }
        }

        // Таймер раунда
        LaunchedEffect(Unit) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            gameOver = true
        }

        // Генерация бонусов
        LaunchedEffect(Unit) {
            while (!gameOver) {
                delay(bonusInterval * 1000L)
                if (!gameOver) {
                    var x: Float
                    var y: Float
                    do {
                        x = Random.nextFloat() * (screenWidth - 40f)
                        y = Random.nextFloat() * (screenHeight - 40f)
                    } while (roaches.any { it.visible && intersect(x, y, 40f, 40f, it.x, it.y, 60f, 60f) })

                    bonuses.add(Bonus(bonuses.size, x, y, R.drawable.bonus))
                }
            }
        }

        // Отображение
        Box(modifier = Modifier.fillMaxSize()) {
            if (!gameOver) {
                roaches.forEach { r ->
                    if (r.visible) {
                        Image(
                            painter = painterResource(id = r.imageRes),
                            contentDescription = "Таракан",
                            modifier = Modifier
                                .offset(r.x.dp, r.y.dp)
                                .size(60.dp)
                                .clickable {
                                    r.visible = false
                                    score += 1
                                }
                        )
                    }
                }

                bonuses.forEach { b ->
                    if (b.visible) {
                        Image(
                            painter = painterResource(id = b.imageRes),
                            contentDescription = "Бонус",
                            modifier = Modifier
                                .offset(b.x.dp, b.y.dp)
                                .size(40.dp)
                                .clickable {
                                    b.visible = false
                                    score += 10
                                }
                        )
                    }
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Очки: $score", style = MaterialTheme.typography.headlineSmall)
                    Text(text = "Время: $timeLeft сек", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xAA000000))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Раунд окончен!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Твой счёт: $score",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = {
                        score = 0
                        timeLeft = roundDuration
                        gameOver = false
                        roaches.forEach { it.visible = true }
                        bonuses.clear()
                    }) {
                        Text("Играть снова")
                    }
                }
            }
        }
    }
}

fun intersect(x1: Float, y1: Float, w1: Float, h1: Float, x2: Float, y2: Float, w2: Float, h2: Float): Boolean {
    return x1 < x2 + w2 && x1 + w1 > x2 && y1 < y2 + h2 && y1 + h1 > y2
}

