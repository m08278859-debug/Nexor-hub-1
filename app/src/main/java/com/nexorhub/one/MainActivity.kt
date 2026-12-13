package com.nexorhub.one

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF0B1020)
private val CardBg = Color(0xFF17223A)
private val Cyan = Color(0xFF65E6F2)
private val Soft = Color(0xFF9EACC5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HubApp() }
    }
}

@Composable
private fun HubApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nexor_hub_profile", 0) }
    var nickname by remember { mutableStateOf(prefs.getString("nickname", "") ?: "") }
    var password by remember { mutableStateOf("") }
    var authMode by remember { mutableStateOf("register") }
    var captchaAnswer by remember { mutableStateOf("") }
    var page by remember { mutableStateOf("auth") }
    var submissionType by remember { mutableStateOf("game") }
    var selectedGame by remember { mutableStateOf("") }
    var fileName by remember { mutableStateOf("") }
    var gameName by remember { mutableStateOf("") }
    var version by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "APK выбран"
            notice = "Файл выбран. Пока он остаётся на устройстве: серверная передача и проверка ещё не подключены."
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, background = Night, surface = CardBg)) {
        Scaffold(
            containerColor = Night,
            bottomBar = {
                if (page !in listOf("submit_game", "submit_update", "auth")) {
                    NavigationBar(containerColor = CardBg) {
                        NavigationBarItem(page == "catalog", { page = "catalog" }, icon = { Icon(Icons.Default.Apps, null) }, label = { Text("Каталог") })
                        NavigationBarItem(page == "profile", { page = "profile" }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Профиль") })
                        NavigationBarItem(page == "admin", { page = "admin" }, icon = { Icon(Icons.Default.AdminPanelSettings, null) }, label = { Text("Админ") })
                    }
                }
            }
        ) { inset ->
            Column(Modifier.fillMaxSize().padding(inset)) {
                when (page) {
                    "auth" -> AuthScreen(
                        mode = authMode,
                        onMode = { authMode = it; password = ""; captchaAnswer = "" },
                        nickname = nickname,
                        onNickname = { nickname = it },
                        password = password,
                        onPassword = { password = it },
                        captchaAnswer = captchaAnswer,
                        onCaptchaAnswer = { captchaAnswer = it },
                        onSubmit = {
                            val passwordOk = password.length >= 8 && password.any { it.isLetter() } && password.any { it.isDigit() }
                            val captchaOk = captchaAnswer.trim() == "7"
                            notice = when {
                                nickname.trim().length < 3 -> "Никнейм должен содержать не менее 3 символов."
                                !passwordOk -> "Пароль должен содержать минимум 8 символов, буквы и цифры."
                                !captchaOk -> "Ответ на проверочный вопрос неверный."
                                else -> "Локальная проверка пройдена. Настоящая регистрация и вход пока не выполняются: сервер, защита пароля и CAPTCHA ещё не подключены."
                            }
                        }
                    )
                    "profile" -> ProfileScreen(
                        nickname = nickname,
                        onNickname = { nickname = it; prefs.edit().putString("nickname", it).apply() },
                        onGame = { gameName = ""; version = ""; notes = ""; fileName = ""; page = "submit_game" },
                        onUpdate = { selectedGame = ""; version = ""; notes = ""; fileName = ""; page = "submit_update" }
                    )
                    "submit_game" -> SubmissionScreen(
                        title = "Добавить игру",
                        isUpdate = false,
                        gameName = gameName,
                        onGameName = { gameName = it },
                        selectedGame = selectedGame,
                        onSelectedGame = { selectedGame = it },
                        version = version,
                        onVersion = { version = it },
                        notes = notes,
                        onNotes = { notes = it },
                        fileName = fileName,
                        onChooseFile = { filePicker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream")) },
                        onBack = { page = "profile" },
                        onSubmit = { notice = "Черновик заявки подготовлен. Отправка станет доступна после подключения сервера."; }
                    )
                    "submit_update" -> SubmissionScreen(
                        title = "Добавить обновление",
                        isUpdate = true,
                        gameName = gameName,
                        onGameName = { gameName = it },
                        selectedGame = selectedGame,
                        onSelectedGame = { selectedGame = it },
                        version = version,
                        onVersion = { version = it },
                        notes = notes,
                        onNotes = { notes = it },
                        fileName = fileName,
                        onChooseFile = { filePicker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream")) },
                        onBack = { page = "profile" },
                        onSubmit = { notice = "Черновик обновления подготовлен. Старая версия останется без изменений до одобрения новой."; }
                    )
                    "admin" -> AdminScreen { notice = "Защищённый вход и очередь заявок подключим через сервер. Встроенного пароля в приложении не будет." }
                    else -> CatalogScreen()
                }
                notice?.let {
                    AlertDialog(
                        onDismissRequest = { notice = null },
                        confirmButton = { TextButton(onClick = { notice = null }) { Text("Понятно") } },
                        title = { Text("Nexor Hub 1") }, text = { Text(it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthScreen(
    mode: String, onMode: (String) -> Unit,
    nickname: String, onNickname: (String) -> Unit,
    password: String, onPassword: (String) -> Unit,
    captchaAnswer: String, onCaptchaAnswer: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.Center) {
        Text("NEXOR HUB 1", color = Cyan, fontSize = 29.sp, fontWeight = FontWeight.Black)
        Text("Аккаунт пользователя", color = Soft)
        Spacer(Modifier.height(24.dp))
        Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (mode == "register") "Создать аккаунт" else "Войти", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = mode == "register", onClick = { onMode("register") }, label = { Text("Регистрация") })
                    FilterChip(selected = mode == "login", onClick = { onMode("login") }, label = { Text("Вход") })
                }
                OutlinedTextField(value = nickname, onValueChange = onNickname, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Никнейм") }, placeholder = { Text("Не менее 3 символов") })
                OutlinedTextField(value = password, onValueChange = onPassword, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Пароль") }, visualTransformation = PasswordVisualTransformation(), supportingText = { Text("Минимум 8 символов, буквы и цифры") })
                Text("Проверка от ботов · демо-вопрос", color = Cyan, fontWeight = FontWeight.SemiBold)
                Text("Сколько будет 4 + 3?", color = Color.White)
                OutlinedTextField(value = captchaAnswer, onValueChange = onCaptchaAnswer, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Ответ") })
                Button(onClick = onSubmit, modifier = Modifier.fillMaxWidth()) { Text(if (mode == "register") "Создать аккаунт" else "Войти") }
                Text("Внимание: сейчас это только экран и локальная проверка полей. Настоящая CAPTCHA, создание аккаунта, вход и безопасное хранение пароля требуют серверной части.", color = Soft, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun PageHeader(subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(20.dp)) {
        Text("NEXOR HUB 1", color = Cyan, fontSize = 25.sp, fontWeight = FontWeight.Black)
        Text(subtitle, color = Soft, fontSize = 13.sp)
    }
}

@Composable
private fun CatalogScreen() {
    Column(Modifier.fillMaxSize()) {
        PageHeader("Игры и приложения в одном месте")
        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text("Каталог пока пуст", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Здесь будут опубликованные и одобренные приложения.", color = Soft)
                Spacer(Modifier.height(10.dp))
                Text("У каждого приложения будет свой счётчик нажатий «Скачать».", color = Cyan, fontWeight = FontWeight.SemiBold)
                Text("На сервере учитывается каждое принятое нажатие, включая повторные. Это число нажатий, а не число уникальных установок.", color = Soft, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Text("Пользователей: —", color = Cyan, fontWeight = FontWeight.SemiBold)
                Text("Общий счётчик аккаунтов и статистика скачиваний появятся после подключения сервера.", color = Soft, fontSize = 12.sp)
            }
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Пока нет приложений", color = Soft)
        }
    }
}

@Composable
private fun ProfileScreen(
    nickname: String,
    onNickname: (String) -> Unit,
    onGame: () -> Unit,
    onUpdate: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PageHeader("Профиль пользователя")
        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), colors = CardDefaults.cardColors(containerColor = CardBg)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.AccountCircle, null, tint = Cyan, modifier = Modifier.size(42.dp))
                Text("Твой никнейм", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = nickname,
                    onValueChange = onNickname,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Введи никнейм") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Cyan,
                        unfocusedBorderColor = Soft
                    )
                )
                Text("Никнейм сохраняется на этом устройстве. Общая учётная запись появится после подключения сервера.", color = Soft, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        HubAction("Добавить игру", "Отправить новую игру на проверку", Icons.Default.AddBox, onGame)
        HubAction("Добавить обновление", "Выбрать свою игру и файл новой версии", Icons.Default.SystemUpdate, onUpdate)
    }
}

@Composable
private fun SubmissionScreen(
    title: String,
    isUpdate: Boolean,
    gameName: String,
    onGameName: (String) -> Unit,
    selectedGame: String,
    onSelectedGame: (String) -> Unit,
    version: String,
    onVersion: (String) -> Unit,
    notes: String,
    onNotes: (String) -> Unit,
    fileName: String,
    onChooseFile: () -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White) }
            Column {
                Text(title, color = Cyan, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Заявка на публикацию", color = Soft, fontSize = 12.sp)
            }
        }
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (isUpdate) {
                Text("Выбери свою игру", color = Color.White, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = selectedGame,
                    onValueChange = onSelectedGame,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Название опубликованной игры") }
                )
            } else {
                OutlinedTextField(value = gameName, onValueChange = onGameName, modifier = Modifier.fillMaxWidth(), label = { Text("Название игры") }, singleLine = true)
            }
            OutlinedTextField(value = version, onValueChange = onVersion, modifier = Modifier.fillMaxWidth(), label = { Text("Версия, например 1.0.1") }, singleLine = true)
            OutlinedTextField(value = notes, onValueChange = onNotes, modifier = Modifier.fillMaxWidth(), label = { Text("Что нового / описание") }, minLines = 3)
            OutlinedButton(onClick = onChooseFile, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.UploadFile, null)
                Spacer(Modifier.width(8.dp))
                Text(if (fileName.isBlank()) "Выбрать APK-файл" else "Файл: $fileName")
            }
            Text("После подключения сервера файл будет передан на автоматическую проверку, а затем отправлен администратору. Сейчас выбор файла работает локально и ничего не загружает.", color = Soft, fontSize = 12.sp)
            Button(
                onClick = onSubmit,
                enabled = version.isNotBlank() && fileName.isNotBlank() && (if (isUpdate) selectedGame.isNotBlank() else gameName.isNotBlank()),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Подготовить заявку") }
        }
    }
}

@Composable
private fun AdminScreen(onEnter: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        PageHeader("Закрытая панель управления")
        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), colors = CardDefaults.cardColors(containerColor = CardBg)) {
            Column(Modifier.padding(18.dp)) {
                Icon(Icons.Default.Lock, null, tint = Cyan, modifier = Modifier.size(34.dp))
                Text("Вход администратора", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Авторизация будет проверяться сервером. Секретный пароль не хранится в APK.", color = Soft)
                Spacer(Modifier.height(12.dp))
                Button(onClick = onEnter, modifier = Modifier.fillMaxWidth()) { Text("Войти") }
            }
        }
        Text("Очередь заявок появится здесь после подключения серверной части.", color = Soft, modifier = Modifier.padding(20.dp))
    }
}

@Composable
private fun HubAction(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, action: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), onClick = action, colors = CardDefaults.cardColors(containerColor = CardBg)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Cyan, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Soft, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Soft)
        }
    }
}
