package com.yutong.careerresearchlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yutong.careerresearchlog.data.local.AppDatabase
import com.yutong.careerresearchlog.data.local.CompanyEntity
import com.yutong.careerresearchlog.data.local.InterviewLogEntity
import com.yutong.careerresearchlog.data.local.PrepItemEntity
import com.yutong.careerresearchlog.data.local.ResearchLogEntity
import com.yutong.careerresearchlog.data.repository.CompanyRepository
import com.yutong.careerresearchlog.data.repository.InterviewLogRepository
import com.yutong.careerresearchlog.data.repository.PrepRepository
import com.yutong.careerresearchlog.data.repository.ResearchRepository
import com.yutong.careerresearchlog.ui.theme.CareerResearchLogTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(applicationContext)
        val companyRepository = CompanyRepository(database.companyDao())
        val prepRepository = PrepRepository(database.prepItemDao())
        val interviewLogRepository = InterviewLogRepository(database.interviewLogDao())
        val researchRepository = ResearchRepository(database.researchLogDao())

        setContent {
            CareerResearchLogTheme {
                CareerResearchLogApp(
                    companyRepository = companyRepository,
                    prepRepository = prepRepository,
                    interviewLogRepository = interviewLogRepository,
                    researchRepository = researchRepository
                )
            }
        }
    }
}

@Composable
fun CareerResearchLogApp(
    companyRepository: CompanyRepository,
    prepRepository: PrepRepository,
    interviewLogRepository: InterviewLogRepository,
    researchRepository: ResearchRepository
) {
    var currentScreen by remember { mutableStateOf("dashboard") }
    var selectedCompanyId by remember { mutableStateOf<Long?>(null) }

    val companies by companyRepository.observeCompanies().collectAsState(initial = emptyList())
    val researchLogs by researchRepository.observeResearchLogs().collectAsState(initial = emptyList())

    val selectedCompany = companies.find { it.id == selectedCompanyId }

    val prepItems by if (selectedCompanyId != null) {
        prepRepository.observePrepItemsByCompany(selectedCompanyId!!)
            .collectAsState(initial = emptyList())
    } else {
        remember { mutableStateOf(emptyList<PrepItemEntity>()) }
    }

    val interviewLogs by if (selectedCompanyId != null) {
        interviewLogRepository.observeInterviewLogsByCompany(selectedCompanyId!!)
            .collectAsState(initial = emptyList())
    } else {
        remember { mutableStateOf(emptyList<InterviewLogEntity>()) }
    }

    val coroutineScope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (currentScreen) {
            "dashboard" -> DashboardScreen(
                companyCount = companies.size,
                researchLogCount = researchLogs.size,
                onCompanyListClick = {
                    currentScreen = "companies"
                },
                onResearchLogClick = {
                    currentScreen = "researchLogs"
                }
            )

            "companies" -> CompanyListScreen(
                companies = companies,
                onBackClick = {
                    currentScreen = "dashboard"
                },
                onCompanyClick = { company ->
                    selectedCompanyId = company.id
                    currentScreen = "companyDetail"
                },
                onAddCompanyClick = {
                    currentScreen = "addCompany"
                }
            )

            "companyDetail" -> {
                if (selectedCompany != null) {
                    CompanyDetailScreen(
                        company = selectedCompany,
                        prepItems = prepItems,
                        interviewLogs = interviewLogs,
                        onBackClick = {
                            currentScreen = "companies"
                        },
                        onEditClick = {
                            currentScreen = "editCompany"
                        },
                        onDeleteClick = {
                            coroutineScope.launch {
                                companyRepository.deleteCompanyById(selectedCompany.id)
                                selectedCompanyId = null
                                currentScreen = "companies"
                            }
                        },
                        onAddPrepClick = {
                            currentScreen = "addPrepItem"
                        },
                        onTogglePrepDone = { item ->
                            coroutineScope.launch {
                                prepRepository.updatePrepItem(
                                    item.copy(isDone = !item.isDone)
                                )
                            }
                        },
                        onDeletePrepItem = { item ->
                            coroutineScope.launch {
                                prepRepository.deletePrepItemById(item.id)
                            }
                        },
                        onAddInterviewLogClick = {
                            currentScreen = "addInterviewLog"
                        },
                        onDeleteInterviewLog = { log ->
                            coroutineScope.launch {
                                interviewLogRepository.deleteInterviewLogById(log.id)
                            }
                        }
                    )
                } else {
                    currentScreen = "companies"
                }
            }

            "addCompany" -> AddCompanyScreen(
                onBackClick = {
                    currentScreen = "companies"
                },
                onSaveClick = { newCompany ->
                    coroutineScope.launch {
                        companyRepository.insertCompany(newCompany)
                        currentScreen = "companies"
                    }
                }
            )

            "editCompany" -> {
                if (selectedCompany != null) {
                    EditCompanyScreen(
                        company = selectedCompany,
                        onBackClick = {
                            currentScreen = "companyDetail"
                        },
                        onSaveClick = { updatedCompany ->
                            coroutineScope.launch {
                                companyRepository.updateCompany(updatedCompany)
                                currentScreen = "companyDetail"
                            }
                        }
                    )
                } else {
                    currentScreen = "companies"
                }
            }

            "addPrepItem" -> {
                if (selectedCompanyId != null) {
                    AddPrepItemScreen(
                        onBackClick = {
                            currentScreen = "companyDetail"
                        },
                        onSaveClick = { title, content ->
                            coroutineScope.launch {
                                prepRepository.insertPrepItem(
                                    PrepItemEntity(
                                        companyId = selectedCompanyId!!,
                                        title = title,
                                        content = content,
                                        isDone = false
                                    )
                                )
                                currentScreen = "companyDetail"
                            }
                        }
                    )
                } else {
                    currentScreen = "companies"
                }
            }

            "addInterviewLog" -> {
                if (selectedCompanyId != null) {
                    AddInterviewLogScreen(
                        onBackClick = {
                            currentScreen = "companyDetail"
                        },
                        onSaveClick = { date, interviewer, questions, goodPoints, improvements, learning, nextActions ->
                            coroutineScope.launch {
                                interviewLogRepository.insertInterviewLog(
                                    InterviewLogEntity(
                                        companyId = selectedCompanyId!!,
                                        date = date,
                                        interviewer = interviewer,
                                        questions = questions,
                                        goodPoints = goodPoints,
                                        improvements = improvements,
                                        learning = learning,
                                        nextActions = nextActions
                                    )
                                )
                                currentScreen = "companyDetail"
                            }
                        }
                    )
                } else {
                    currentScreen = "companies"
                }
            }

            "researchLogs" -> ResearchLogScreen(
                researchLogs = researchLogs,
                onBackClick = {
                    currentScreen = "dashboard"
                },
                onAddResearchLogClick = {
                    currentScreen = "addResearchLog"
                },
                onDeleteResearchLog = { log ->
                    coroutineScope.launch {
                        researchRepository.deleteResearchLogById(log.id)
                    }
                }
            )

            "addResearchLog" -> AddResearchLogScreen(
                onBackClick = {
                    currentScreen = "researchLogs"
                },
                onSaveClick = { date, category, title, content, progress ->
                    coroutineScope.launch {
                        researchRepository.insertResearchLog(
                            ResearchLogEntity(
                                date = date,
                                category = category,
                                title = title,
                                content = content,
                                progress = progress
                            )
                        )
                        currentScreen = "researchLogs"
                    }
                }
            )
        }
    }
}

@Composable
fun DashboardScreen(
    companyCount: Int,
    researchLogCount: Int,
    onCompanyListClick: () -> Unit,
    onResearchLogClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Career Research Log",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "博士課程での研究活動と就職活動を一元管理するアプリ",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Active Companies",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$companyCount companies",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Research Logs",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$researchLogCount logs",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Recent Learning",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "面接準備・振り返り・研究進捗を一元管理します。")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onCompanyListClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "企業リストを見る")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onResearchLogClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "研究ログを見る")
        }
    }
}

@Composable
fun CompanyListScreen(
    companies: List<CompanyEntity>,
    onBackClick: () -> Unit,
    onCompanyClick: (CompanyEntity) -> Unit,
    onAddCompanyClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Button(
            onClick = onBackClick
        ) {
            Text(text = "戻る")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Companies",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "企業研究・選考状況・面接準備を管理します",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onAddCompanyClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "企業を追加")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (companies.isEmpty()) {
            Text(
                text = "まだ企業が登録されていません。",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(companies) { company ->
                    CompanyCard(
                        company = company,
                        onClick = {
                            onCompanyClick(company)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CompanyCard(
    company: CompanyEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = company.name,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = company.position,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(text = "Status: ${company.status}")
            Text(text = "Priority: ${"★".repeat(company.priority)}")
            Text(text = "Next: ${company.nextEvent}")
        }
    }
}

@Composable
fun AddCompanyScreen(
    onBackClick: () -> Unit,
    onSaveClick: (CompanyEntity) -> Unit
) {
    CompanyFormScreen(
        title = "Add Company",
        initialCompany = CompanyEntity(
            id = 0,
            name = "",
            position = "",
            status = "書類選考",
            priority = 3,
            nextEvent = ""
        ),
        onBackClick = onBackClick,
        onSaveClick = onSaveClick
    )
}

@Composable
fun EditCompanyScreen(
    company: CompanyEntity,
    onBackClick: () -> Unit,
    onSaveClick: (CompanyEntity) -> Unit
) {
    CompanyFormScreen(
        title = "Edit Company",
        initialCompany = company,
        onBackClick = onBackClick,
        onSaveClick = onSaveClick
    )
}

@Composable
fun CompanyFormScreen(
    title: String,
    initialCompany: CompanyEntity,
    onBackClick: () -> Unit,
    onSaveClick: (CompanyEntity) -> Unit
) {
    var name by remember { mutableStateOf(initialCompany.name) }
    var position by remember { mutableStateOf(initialCompany.position) }
    var status by remember { mutableStateOf(initialCompany.status) }
    var priorityText by remember { mutableStateOf(initialCompany.priority.toString()) }
    var nextEvent by remember { mutableStateOf(initialCompany.nextEvent) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Button(
            onClick = onBackClick
        ) {
            Text(text = "戻る")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("会社名") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = position,
            onValueChange = { position = it },
            label = { Text("応募職種") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = status,
            onValueChange = { status = it },
            label = { Text("選考状況") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = priorityText,
            onValueChange = { priorityText = it },
            label = { Text("志望度 1〜5") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = nextEvent,
            onValueChange = { nextEvent = it },
            label = { Text("次回予定") },
            placeholder = { Text("例：2026/06/24 13:00") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val priority = priorityText.toIntOrNull()?.coerceIn(1, 5) ?: 3

                if (name.isNotBlank() && position.isNotBlank()) {
                    onSaveClick(
                        CompanyEntity(
                            id = initialCompany.id,
                            name = name,
                            position = position,
                            status = status.ifBlank { "未設定" },
                            priority = priority,
                            nextEvent = nextEvent.ifBlank { "未定" }
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "保存")
        }
    }
}

@Composable
fun CompanyDetailScreen(
    company: CompanyEntity,
    prepItems: List<PrepItemEntity>,
    interviewLogs: List<InterviewLogEntity>,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onAddPrepClick: () -> Unit,
    onTogglePrepDone: (PrepItemEntity) -> Unit,
    onDeletePrepItem: (PrepItemEntity) -> Unit,
    onAddInterviewLogClick: () -> Unit,
    onDeleteInterviewLog: (InterviewLogEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onBackClick
            ) {
                Text(text = "戻る")
            }
        }

        item {
            Text(
                text = company.name,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = company.position,
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onEditClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "編集")
                }

                OutlinedButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "削除")
                }
            }
        }

        item {
            InfoCard(
                title = "Selection Status",
                content = company.status
            )
        }

        item {
            InfoCard(
                title = "Priority",
                content = "${"★".repeat(company.priority)}"
            )
        }

        item {
            InfoCard(
                title = "Next Event",
                content = company.nextEvent
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Interview Preparation",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            Button(
                onClick = onAddPrepClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "準備項目を追加")
            }
        }

        if (prepItems.isEmpty()) {
            item {
                Text(
                    text = "まだ準備項目がありません。",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            items(prepItems) { item ->
                PrepItemCard(
                    item = item,
                    onToggleDone = {
                        onTogglePrepDone(item)
                    },
                    onDeleteClick = {
                        onDeletePrepItem(item)
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Interview Logs",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            Button(
                onClick = onAddInterviewLogClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "面接ログを追加")
            }
        }

        if (interviewLogs.isEmpty()) {
            item {
                Text(
                    text = "まだ面接ログがありません。",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            items(interviewLogs) { log ->
                InterviewLogCard(
                    log = log,
                    onDeleteClick = {
                        onDeleteInterviewLog(log)
                    }
                )
            }
        }
    }
}

@Composable
fun ResearchLogScreen(
    researchLogs: List<ResearchLogEntity>,
    onBackClick: () -> Unit,
    onAddResearchLogClick: () -> Unit,
    onDeleteResearchLog: (ResearchLogEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Button(
            onClick = onBackClick
        ) {
            Text(text = "戻る")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Research Logs",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "研究・論文・実験・開発の進捗を記録します",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onAddResearchLogClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "研究ログを追加")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (researchLogs.isEmpty()) {
            Text(
                text = "まだ研究ログがありません。",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(researchLogs) { log ->
                    ResearchLogCard(
                        log = log,
                        onDeleteClick = {
                            onDeleteResearchLog(log)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AddResearchLogScreen(
    onBackClick: () -> Unit,
    onSaveClick: (
        date: String,
        category: String,
        title: String,
        content: String,
        progress: Int
    ) -> Unit
) {
    var date by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("研究") }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var progressText by remember { mutableStateOf("50") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onBackClick
            ) {
                Text(text = "戻る")
            }
        }

        item {
            Text(
                text = "Add Research Log",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("日付") },
                placeholder = { Text("例：2026/06/24") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("カテゴリ") },
                placeholder = { Text("例：論文 / 実験 / 開発 / 倫理審査") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("タイトル") },
                placeholder = { Text("例：NIME投稿準備") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LargeTextField(
                value = content,
                onValueChange = { content = it },
                label = "内容",
                placeholder = "今日進めたこと、課題、次にやることなど"
            )
        }

        item {
            OutlinedTextField(
                value = progressText,
                onValueChange = { progressText = it },
                label = { Text("進捗 0〜100") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(
                onClick = {
                    val progress = progressText.toIntOrNull()?.coerceIn(0, 100) ?: 0

                    if (date.isNotBlank() && title.isNotBlank()) {
                        onSaveClick(
                            date,
                            category.ifBlank { "未設定" },
                            title,
                            content.ifBlank { "未入力" },
                            progress
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "保存")
            }
        }
    }
}

@Composable
fun ResearchLogCard(
    log: ResearchLogEntity,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = log.title,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${log.date} / ${log.category}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = log.content,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { log.progress / 100f },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Progress: ${log.progress}%",
                style = MaterialTheme.typography.labelMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onDeleteClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "削除")
            }
        }
    }
}

@Composable
fun AddPrepItemScreen(
    onBackClick: () -> Unit,
    onSaveClick: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Button(
            onClick = onBackClick
        ) {
            Text(text = "戻る")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Add Preparation Item",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("タイトル") },
            placeholder = { Text("例：志望理由") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("内容") },
            placeholder = { Text("面接で話す内容や準備メモを入力") },
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (title.isNotBlank() && content.isNotBlank()) {
                    onSaveClick(title, content)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "保存")
        }
    }
}

@Composable
fun AddInterviewLogScreen(
    onBackClick: () -> Unit,
    onSaveClick: (
        date: String,
        interviewer: String,
        questions: String,
        goodPoints: String,
        improvements: String,
        learning: String,
        nextActions: String
    ) -> Unit
) {
    var date by remember { mutableStateOf("") }
    var interviewer by remember { mutableStateOf("") }
    var questions by remember { mutableStateOf("") }
    var goodPoints by remember { mutableStateOf("") }
    var improvements by remember { mutableStateOf("") }
    var learning by remember { mutableStateOf("") }
    var nextActions by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onBackClick
            ) {
                Text(text = "戻る")
            }
        }

        item {
            Text(
                text = "Add Interview Log",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("面接日") },
                placeholder = { Text("例：2026/06/24") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = interviewer,
                onValueChange = { interviewer = it },
                label = { Text("面接官") },
                placeholder = { Text("例：山田様") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LargeTextField(
                value = questions,
                onValueChange = { questions = it },
                label = "聞かれた質問",
                placeholder = "研究内容、志望理由、開発経験など"
            )
        }

        item {
            LargeTextField(
                value = goodPoints,
                onValueChange = { goodPoints = it },
                label = "良かった点",
                placeholder = "うまく説明できた点"
            )
        }

        item {
            LargeTextField(
                value = improvements,
                onValueChange = { improvements = it },
                label = "改善点",
                placeholder = "次回改善したい点"
            )
        }

        item {
            LargeTextField(
                value = learning,
                onValueChange = { learning = it },
                label = "学び",
                placeholder = "面接を通じて得た気づき"
            )
        }

        item {
            LargeTextField(
                value = nextActions,
                onValueChange = { nextActions = it },
                label = "次回アクション",
                placeholder = "次の面接までに準備すること"
            )
        }

        item {
            Button(
                onClick = {
                    if (date.isNotBlank()) {
                        onSaveClick(
                            date,
                            interviewer.ifBlank { "未設定" },
                            questions.ifBlank { "未入力" },
                            goodPoints.ifBlank { "未入力" },
                            improvements.ifBlank { "未入力" },
                            learning.ifBlank { "未入力" },
                            nextActions.ifBlank { "未入力" }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "保存")
            }
        }
    }
}

@Composable
fun InterviewLogCard(
    log: InterviewLogEntity,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = log.date,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Interviewer: ${log.interviewer}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            LogSection(title = "Questions", content = log.questions)
            LogSection(title = "Good Points", content = log.goodPoints)
            LogSection(title = "Improvements", content = log.improvements)
            LogSection(title = "Learning", content = log.learning)
            LogSection(title = "Next Actions", content = log.nextActions)

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onDeleteClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "削除")
            }
        }
    }
}

@Composable
fun LogSection(
    title: String,
    content: String
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge
    )

    Spacer(modifier = Modifier.height(4.dp))

    Text(
        text = content,
        style = MaterialTheme.typography.bodyMedium
    )

    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
fun LargeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
    )
}

@Composable
fun PrepItemCard(
    item: PrepItemEntity,
    onToggleDone: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = item.isDone,
                    onCheckedChange = {
                        onToggleDone()
                    }
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = item.content,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (item.isDone) "Done" else "Not yet",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onDeleteClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "削除")
            }
        }
    }
}

@Composable
fun InfoCard(
    title: String,
    content: String
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}