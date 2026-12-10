package com.example.lab1navigation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import com.example.lab1navigation.ui.theme.Lab1NavigationTheme
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.text.font.FontWeight

class MainActivity : ComponentActivity() {
    private val labViewModel: LabViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab1NavigationTheme {
                Lab1NavigationApp(labViewModel)
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun Lab1NavigationApp(viewModel: LabViewModel = LabViewModel()) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.TASKS) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            painter = painterResource(it.icon),
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            val screenModifier = Modifier.padding(innerPadding)
            when (currentDestination) {
                AppDestinations.TASKS -> TasksScreen(viewModel = viewModel, modifier = screenModifier)
                AppDestinations.NOTES -> NotesScreen(modifier = screenModifier)
                AppDestinations.INFO -> InfoScreen(modifier = screenModifier)
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    TASKS("Завдання", android.R.drawable.ic_menu_agenda),
    NOTES("Нотатки", android.R.drawable.ic_menu_edit),
    INFO("Інфо", android.R.drawable.ic_dialog_info),
}


@Composable
fun TasksScreen(viewModel: LabViewModel, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // блок із 1-ї лабораторної роботи
        Text(
            text = viewModel.statusText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { viewModel.completeTask() }) {
            Text("Оновити статус")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // список, який займає увесь вільний простір, що залишився
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(
                items = viewModel.feedItems,
                key = { it.id }
            ) { item ->
                // зв'язування розміток відповідно до типу класу даних
                when (item) {
                    is TaskItem -> TaskItemCard(item)
                    is ReminderItem -> ReminderItemCard(item)
                    is CategoryRowItem -> CategoryHorizontalList(item)
                }
            }
        }
    }
}

// розмітка номер 1
@Composable
fun TaskItemCard(task: TaskItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Термін: ${task.deadline}",
                    fontSize = 13.sp
                )
            }
            Text(
                text = if (task.isCompleted) "✓" else "•",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}

// розмітка номер 2
@Composable
fun ReminderItemCard(reminder: ReminderItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = reminder.header,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = reminder.description,
                fontSize = 14.sp
            )
        }
    }
}

// розмітка 3
@Composable
fun CategoryHorizontalList(item: CategoryRowItem) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(item.categories) { category ->
            Card {
                Text(
                    text = category,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun NotesScreen(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "notes_main",
        modifier = modifier.fillMaxSize()
    ) {
        // розмітка з попередньої лаби + кнопка переходу
        composable("notes_main") {
            NotesMainSubScreen(
                onNavigateToDetails = { navController.navigate("notes_details") }
            )
        }

        // довільна розмітка + перехід далі та повернення назад
        composable("notes_details") {
            NotesDetailsSubScreen(
                onNavigateToExtra = { navController.navigate("notes_extra") },
                onBack = { navController.popBackStack() }
            )
        }

        // додатковий підекран із поверненням назад
        composable("notes_extra") {
            NotesExtraSubScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}

// екран 3 вирівнювання знизу справа, фіксований розмір кнопки
@Composable
fun InfoScreen(modifier: Modifier = Modifier) {
    var infoText by rememberSaveable { mutableStateOf("Лабораторна робота №1") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = infoText,
            fontSize = 16.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { infoText = "Розробник: студентка" },
            modifier = Modifier
                .width(220.dp)
                .height(56.dp)
        ) {
            Text("Показати автора")
        }
    }
}

// підекран 1 - розмітка з 1 лаби і нова кнопка
@Composable
fun NotesMainSubScreen(onNavigateToDetails: () -> Unit) {
    var noteText by rememberSaveable { mutableStateOf("Нотатка порожня") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = noteText,
            fontSize = 28.sp
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = { noteText = "Запис збережено" },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Зберегти запис", fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onNavigateToDetails,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Відкрити деталі нотатки →", fontSize = 16.sp)
        }
    }
}

// підекран 2 - довільна розмітка
@Composable
fun NotesDetailsSubScreen(
    onNavigateToExtra: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Деталі нотатки",
                    fontSize = 22.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Тут відображається розширений опис нотатки.",
                    fontSize = 16.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onNavigateToExtra,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Додаткові налаштування →")
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("← Назад до нотаток")
        }
    }
}

// підекран 3 - довільно
@Composable
fun NotesExtraSubScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Параметри нотатки",
            fontSize = 24.sp
        )
        Text(
            text = "Спробуйте натиснути системну кнопку « ← Назад» на панелі телефону або зробити свайп від краю екрана.",
            fontSize = 16.sp
        )
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(" ← Назад")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    Lab1NavigationTheme {
        Lab1NavigationApp()
    }
}

class LabViewModel : ViewModel() {
    private val repository = TasksRepository()

    var statusText by mutableStateOf("Статус: очікує виконання")
        private set

    var feedItems by mutableStateOf(repository.getFeedItems())
        private set

    fun completeTask() {
        statusText = "Статус: виконано!"
    }
}

sealed interface TaskListItem {
    val id: String
}

// завдання
data class TaskItem(
    override val id: String,
    val title: String,
    val deadline: String,
    val isCompleted: Boolean
) : TaskListItem

// важливе оголошення
data class ReminderItem(
    override val id: String,
    val header: String,
    val description: String
) : TaskListItem

// набір категорій для горизонтального списку
data class CategoryRowItem(
    override val id: String,
    val categories: List<String>
) : TaskListItem

// репозиторій із набором тестових даних
class TasksRepository {
    fun getFeedItems(): List<TaskListItem> = listOf(
        CategoryRowItem(
            id = "cat_row",
            categories = listOf("Усі", "Дім", "Покупки", "Здоров'я", "Особисте", "Відпочинок")
        ),
        ReminderItem(
            id = "rem_1",
            header = "Комунальні послуги",
            description = "Не забути передати показники лічильників води та електроенергії до кінця тижня."
        ),
        TaskItem(
            id = "task_1",
            title = "Зробити ранкову зарядку",
            deadline = "Виконано",
            isCompleted = true
        ),
        TaskItem(
            id = "task_2",
            title = "Забрати посилку з поштомату",
            deadline = "Виконано",
            isCompleted = true
        ),
        ReminderItem(
            id = "rem_2",
            header = "Перерва для відпочинку",
            description = "Випити склянку води та зробити 10-хвилинну розминку для спини й очей."
        ),
        TaskItem(
            id = "task_3",
            title = "Купити продукти на вечерю (овочі, сир, хліб)",
            deadline = "Сьогодні, 19:00",
            isCompleted = false
        ),
        TaskItem(
            id = "task_4",
            title = "Записатися на плановий огляд до стоматолога",
            deadline = "Завтра, 11:00",
            isCompleted = false
        ),
        TaskItem(
            id = "task_5",
            title = "Полити кімнатні рослини та розібрати речі в шафі",
            deadline = "У суботу",
            isCompleted = false
        ),
        TaskItem(
            id = "task_6",
            title = "Почитати книгу або подивитися фільм увечері",
            deadline = "На вихідних",
            isCompleted = false
        )
    )
}