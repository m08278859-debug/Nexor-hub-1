package com.nexorhub.one

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
    var page by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, background = Night, surface = CardBg)) {
        Scaffold(
            containerColor = Night,
            bottomBar = {
                NavigationBar(containerColor = CardBg) {
                    NavigationBarItem(page == 0, { page = 0 }, icon = { Icon(Icons.Default.Apps, null) }, label = { Text("Каталог") })
                    NavigationBarItem(page == 1, { page = 1 }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Профиль") })
                    NavigationBarItem(page == 2, { page = 2 }, icon = { Icon(Icons.Default.AdminPanelSettings, null) }, label = { Text("Админ") })
                }
            }
        ) { inset ->
            Column(Modifier.fillMaxSize().padding(inset)) {
                when (page) {
                    1 -> ProfileScreen(
                        onGame = { message = "Форма отправки игры подключится вместе с сервером." },
                        onUpdate = { message = "Здесь появится выбор игры, затем выбор APK обновления." }
                    )
                    2 -> AdminScreen { message = "Защищённый вход и очередь заявок подключаются на серверном этапе." }
                    else -> CatalogScreen()
                }
                message?.let {
                    AlertDialog(
                        onDismissRequest = { message = null },
                        confirmButton = { TextButton(onClick = { message = null }) { Text("Понятно") } },
                        title = { Text("Nexor Hub 1") }, text = { Text(it) }
                    )
                }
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
            }
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Пока нет приложений", color = Soft)
        }
    }
}

@Composable
private fun ProfileScreen(onGame: () -> Unit, onUpdate: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        PageHeader("Профиль пользователя")
        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), colors = CardDefaults.cardColors(containerColor = CardBg)) {
            Column(Modifier.padding(18.dp)) {
                Icon(Icons.Default.AccountCircle, null, tint = Cyan, modifier = Modifier.size(42.dp))
                Text("Гость", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Регистрация по никнейму будет добавлена позже.", color = Soft)
            }
        }
        Spacer(Modifier.height(14.dp))
        HubAction("Добавить игру", "Отправить новую игру на проверку", Icons.Default.AddBox, onGame)
        HubAction("Добавить обновление", "Выбрать свою игру, затем файл обновления", Icons.Default.SystemUpdate, onUpdate)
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
