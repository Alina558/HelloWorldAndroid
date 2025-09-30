package com.example.hello

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.hello.ui.theme.HelloTheme
import java.util.*

/**
 * MainActivity с TabRow: Регистрация | Правила | Авторы | Настройки
 *
 * - Правила загружаются из res/raw/rules.html (если нет — показывается текст-плейсхолдер).
 * - Авторы отображаются в LazyColumn с фото+именем (замени фото в drawable).
 * - Настройки сохраняются в SharedPreferences ("game_settings").
 *
 * После вставки: Build → Clean/Assemble → Run.
 */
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

/* -----------------------
   Верхний контейнер с вкладками
   ----------------------- */
@Composable
fun AppTabs() {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Регистрация", "Правила", "Авторы", "Настройки")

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

        // Контент вкладок
        when (selectedTab) {
            0 -> RegistrationForm()    // твоя форма (встроена ниже)
            1 -> RulesTab()
            2 -> AuthorsTab()
            3 -> SettingsTab()
        }
    }
}

/* -----------------------
   Вкладка: Правила (HTML из res/raw)
   ----------------------- */
@Composable
fun RulesTab() {
    val context = LocalContext.current
    // Попробуем найти raw resource named "rules"
    val rulesResId = remember {
        context.resources.getIdentifier("rules", "raw", context.packageName)
    }

    if (rulesResId != 0) {
        // Если есть файл res/raw/rules.html — показываем его в WebView
        AndroidView(factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = false
                // path to raw: "file:///android_res/raw/rules.html"
                loadUrl("file:///android_res/raw/rules.html")
            }
        }, modifier = Modifier.fillMaxSize())
    } else {
        // Иначе — простой текст-плейсхолдер (или можно использовать stringResource с HTML)
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)) {
            Text(text = "Файл правил не найден в res/raw/rules.html.")
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Добавь HTML-файл rules.html в папку app/src/main/res/raw/ и перезапусти приложение.")
        }
    }
}

/* -----------------------
   Вкладка: Авторы (список с фото + именем)
   ----------------------- */
data class Author(val name: String, val imageRes: Int)

@Composable
fun AuthorsTab() {
    // Пример: заменяй R.drawable.ic_launcher_foreground на свои фото: author_alina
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
            Row(modifier = Modifier.padding(8.dp)) {
                Image(
                    painter = painterResource(id = author.imageRes),
                    contentDescription = author.name,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = author.name, style = MaterialTheme.typography.bodyLarge)
                }
            }
            Divider()
        }
    }

/* -----------------------
   Вкладка: Настройки игры (сохранение в SharedPreferences)
   ----------------------- */
@Composable
fun SettingsTab() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("game_settings", Context.MODE_PRIVATE)

    // Загружаем значения (по умолчанию)
    var speed by remember { mutableStateOf(prefs.getFloat("speed", 1.0f)) }            // скорость игры (мультипликатор)
    var maxRoachesFloat by remember { mutableStateOf(prefs.getInt("max_roaches", 10).toFloat()) } // макс тараканов
    var bonusIntervalFloat by remember { mutableStateOf(prefs.getInt("bonus_interval", 10).toFloat()) } // секунды
    var roundDurationFloat by remember { mutableStateOf(prefs.getInt("round_duration", 60).toFloat()) } // секунды

    var savedMessage by remember { mutableStateOf("") }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {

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
                // Сохраняем в prefs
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
                // Восстановить значения из prefs (или по умолчанию)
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

/* -----------------------
   Твоя регистрационная форма (взята из текущего кода)
   ----------------------- */
@Composable
fun RegistrationForm() {
    var fullName by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("М") }
    var course by remember { mutableStateOf("1 курс") }
    var expanded by remember { mutableStateOf(false) }
    var difficulty by remember { mutableStateOf(1f) }
    var displayInfo by remember { mutableStateOf("") }

    // Дата рождения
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
        // --- ФИО ---
        Text(text = "Введите ФИО игрока:")
        TextField(
            value = fullName,
            onValueChange = { fullName = it },
            placeholder = { Text("ФИО") },
            modifier = Modifier.fillMaxWidth()
        )

        // --- Пол ---
        Text(text = "Выберите пол:")
        Row {
            RadioButton(selected = gender == "М", onClick = { gender = "М" })
            Text("М", modifier = Modifier.padding(start = 4.dp, end = 16.dp))
            RadioButton(selected = gender == "Ж", onClick = { gender = "Ж" })
            Text("Ж", modifier = Modifier.padding(start = 4.dp))
        }

        // --- Курс ---
        Text(text = "Выберите курс:")
        Box {
            Button(onClick = { expanded = true }) {
                Text(course)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                courses.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = {
                        course = option
                        expanded = false
                    })
                }
            }
        }

        // --- Уровень сложности ---
        Text(text = "Сложность: ${difficulty.toInt()}")
        Slider(value = difficulty, onValueChange = { difficulty = it }, valueRange = 1f..10f, steps = 8)

        // --- Дата рождения ---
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
            Text(if (birthDate.isEmpty()) "Выбрать дату" else birthDate)
        }

        // --- Кнопка показать ---
        Button(onClick = {
            displayInfo =
                "ФИО: $fullName\nПол: $gender\nКурс: $course\nСложность: ${difficulty.toInt()}\nДата рождения: $birthDate\nЗнак зодиака: $zodiac"
        }) {
            Text("Показать данные")
        }

        // --- Вывод ---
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

/* -----------------------
   getZodiac (оставляем ту же логику, что у тебя)
   ----------------------- */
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
