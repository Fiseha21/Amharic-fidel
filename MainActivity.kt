package com.fiseha.fidelstudio

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fiseha.fidelstudio.audio.AmharicAudio
import com.fiseha.fidelstudio.data.DictionaryData
import com.fiseha.fidelstudio.data.FeedbackPhrase
import com.fiseha.fidelstudio.data.FidelData
import com.fiseha.fidelstudio.ui.theme.*
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    FLASHCARDS("Flashcards"),
    WRITE("Write"),
    QUIZ("Quiz"),
    DICTIONARY("Dictionary")
}

class MainActivity : ComponentActivity() {
    private lateinit var audio: AmharicAudio

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        audio = AmharicAudio(this)

        setContent {
            FidelStudioTheme {
                FidelStudioApp(audio = audio)
            }
        }
    }

    override fun onDestroy() {
        audio.release()
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FidelStudioApp(audio: AmharicAudio) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("fidel_studio_prefs", Context.MODE_PRIVATE) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(AppTab.FLASHCARDS) }
    var soundEnabled by remember { mutableStateOf(prefs.getBoolean("sound_enabled", true)) }
    var speechRate by remember { mutableFloatStateOf(prefs.getFloat("speech_rate", 0.92f)) }
    var authorName by remember {
        mutableStateOf(prefs.getString("author_name", "Fiseha Gebremedhn") ?: "Fiseha Gebremedhn")
    }
    var authorEmail by remember {
        mutableStateOf(
            prefs.getString("author_email", "fisehagebremedhn1@gmail.com")
                ?: "fisehagebremedhn1@gmail.com"
        )
    }
    var learnedIds by remember {
        mutableStateOf(prefs.getStringSet("learned_ids", emptySet())?.toSet() ?: emptySet())
    }
    var bookmarkedIds by remember {
        mutableStateOf(
            prefs.getStringSet("bookmarked_ids", setOf("g1", "g4", "p3", "p4", "fd2"))?.toSet()
                ?: emptySet()
        )
    }
    var traceChar by remember { mutableStateOf("ሀ") }
    var showEditAuthorDialog by remember { mutableStateOf(false) }

    fun persistStringSet(key: String, set: Set<String>) {
        prefs.edit().putStringSet(key, set).apply()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = SurfaceWhite,
                modifier = Modifier.width(310.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("ፊ", color = Color(0xFFE5B94E), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Fidel Studio", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = InkPrimary)
                            Text("Offline Amharic App", fontSize = 12.sp, color = InkMuted)
                        }
                    }

                    HorizontalDivider(color = Hairline)

                    AppTab.entries.forEach { tab ->
                        NavigationDrawerItem(
                            label = { Text(tab.label, fontWeight = FontWeight.SemiBold) },
                            selected = activeTab == tab,
                            onClick = {
                                activeTab = tab
                                scope.launch { drawerState.close() }
                            },
                            icon = {
                                Icon(
                                    imageVector = when (tab) {
                                        AppTab.FLASHCARDS -> Icons.Default.Layers
                                        AppTab.WRITE -> Icons.Default.Create
                                        AppTab.QUIZ -> Icons.Default.Quiz
                                        AppTab.DICTIONARY -> Icons.Default.MenuBook
                                    },
                                    contentDescription = null
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = EmeraldSoft,
                                selectedIconColor = EmeraldDeep,
                                selectedTextColor = EmeraldDeep
                            )
                        )
                    }

                    HorizontalDivider(color = Hairline)

                    // Author Card inside Hamburger Menu
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Author", fontSize = 12.sp, color = InkMuted, fontWeight = FontWeight.Medium)
                        TextButton(onClick = { showEditAuthorDialog = true }) {
                            Text("Edit", fontSize = 12.sp, color = EmeraldDeep)
                        }
                    }

                    Surface(
                        color = CanvasBg,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(authorName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkPrimary)
                            Text("Creator & Author", fontSize = 12.sp, color = InkMuted)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Email, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(16.dp))
                                Text(authorEmail, fontSize = 12.sp, color = EmeraldDeep, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    HorizontalDivider(color = Hairline)

                    Text("Amharic Voice Feedback", fontSize = 12.sp, color = InkMuted, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sound Enabled", fontSize = 14.sp, color = InkPrimary)
                        Switch(
                            checked = soundEnabled,
                            onCheckedChange = {
                                soundEnabled = it
                                prefs.edit().putBoolean("sound_enabled", it).apply()
                            }
                        )
                    }

                    Text("Voice Speed: ${String.format("%.2f", speechRate)}x", fontSize = 12.sp, color = InkMuted)
                    Slider(
                        value = speechRate,
                        onValueChange = {
                            speechRate = it
                            prefs.edit().putFloat("speech_rate", it).apply()
                        },
                        valueRange = 0.7f..1.2f
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(
                            onClick = { audio.playQuizFeedback(FidelData.correctFeedback.first(), true, speechRate) },
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = EmeraldSoft, contentColor = EmeraldDeep),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("ትክክል ነህ", fontSize = 12.sp)
                        }
                        FilledTonalButton(
                            onClick = { audio.playQuizFeedback(FidelData.wrongFeedback.first(), true, speechRate) },
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = CrimsonSoft, contentColor = CrimsonError),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("ተሳስተሃል", fontSize = 12.sp)
                        }
                    }

                    Spacer(Modifier.weight(1f))
                    Text(
                        "100% Offline · ${learnedIds.size}/${FidelData.allChars.size} learned",
                        fontSize = 12.sp,
                        color = InkMuted
                    )
                }
            }
        }
    ) {
        Scaffold(
            containerColor = CanvasBg,
            topBar = {
                TopAppBar(
                    title = {
                        Text("Fidel Studio", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = InkPrimary)
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            soundEnabled = !soundEnabled
                            prefs.edit().putBoolean("sound_enabled", soundEnabled).apply()
                        }) {
                            Icon(
                                imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = "Toggle Voice Feedback",
                                tint = if (soundEnabled) EmeraldDeep else InkMuted
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = SurfaceWhite, tonalElevation = 0.dp) {
                    AppTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            icon = {
                                Icon(
                                    imageVector = when (tab) {
                                        AppTab.FLASHCARDS -> Icons.Default.Layers
                                        AppTab.WRITE -> Icons.Default.Create
                                        AppTab.QUIZ -> Icons.Default.Quiz
                                        AppTab.DICTIONARY -> Icons.Default.MenuBook
                                    },
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldDeep,
                                selectedTextColor = EmeraldDeep,
                                indicatorColor = EmeraldSoft
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (activeTab) {
                    AppTab.FLASHCARDS -> FlashcardsScreen(
                        learnedIds = learnedIds,
                        onToggleLearned = { id ->
                            learnedIds = if (learnedIds.contains(id)) learnedIds - id else learnedIds + id
                            persistStringSet("learned_ids", learnedIds)
                        },
                        onSpeak = { am, ph -> audio.speak(am, ph, soundEnabled, speechRate) },
                        onTrace = { ch ->
                            traceChar = ch
                            activeTab = AppTab.WRITE
                        }
                    )
                    AppTab.WRITE -> WriteScreen(
                        initialChar = traceChar,
                        onSpeak = { am, ph -> audio.speak(am, ph, soundEnabled, speechRate) }
                    )
                    AppTab.QUIZ -> QuizScreen(
                        soundEnabled = soundEnabled,
                        speechRate = speechRate,
                        audio = audio
                    )
                    AppTab.DICTIONARY -> DictionaryScreen(
                        bookmarkedIds = bookmarkedIds,
                        onToggleBookmark = { id ->
                            bookmarkedIds = if (bookmarkedIds.contains(id)) bookmarkedIds - id else bookmarkedIds + id
                            persistStringSet("bookmarked_ids", bookmarkedIds)
                        },
                        onSpeak = { am, ph -> audio.speak(am, ph, soundEnabled, speechRate) },
                        onTrace = { ch ->
                            traceChar = ch
                            activeTab = AppTab.WRITE
                        }
                    )
                }
            }
        }
    }

    if (showEditAuthorDialog) {
        var nameInput by remember { mutableStateOf(authorName) }
        var emailInput by remember { mutableStateOf(authorEmail) }
        AlertDialog(
            onDismissRequest = { showEditAuthorDialog = false },
            title = { Text("Edit Author Info") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Full Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Email Address") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    authorName = nameInput.trim().ifEmpty { authorName }
                    authorEmail = emailInput.trim().ifEmpty { authorEmail }
                    prefs.edit()
                        .putString("author_name", authorName)
                        .putString("author_email", authorEmail)
                        .apply()
                    showEditAuthorDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditAuthorDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun FlashcardsScreen(
    learnedIds: Set<String>,
    onToggleLearned: (String) -> Unit,
    onSpeak: (String, String) -> Unit,
    onTrace: (String) -> Unit
) {
    var starterOnly by remember { mutableStateOf(true) }
    val cards = remember(starterOnly) {
        if (starterOnly) FidelData.allChars.filter { FidelData.starterIds.contains(it.familyId) }
        else FidelData.allChars
    }
    var index by remember(starterOnly) { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }

    val card = cards[index.coerceIn(0, cards.lastIndex)]
    val isLearned = learnedIds.contains(card.id)
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(260),
        label = "card_flip"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Flashcards", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                Text("Card ${index + 1} / ${cards.size} · Tap card to flip", fontSize = 13.sp, color = InkMuted)
            }
            FilterChip(
                selected = !starterOnly,
                onClick = {
                    starterOnly = !starterOnly
                    flipped = false
                },
                label = { Text(if (starterOnly) "Starter 70" else "All 231") }
            )
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = if (rotation <= 90f) SurfaceWhite else EmeraldDeep,
            border = if (rotation <= 90f) BorderStroke(1.dp, Hairline) else null,
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                .clickable { flipped = !flipped }
        ) {
            if (rotation <= 90f) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${card.orderName} order", fontSize = 12.sp, color = InkMuted)
                        if (isLearned) {
                            Text("Learned", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = EmeraldDeep)
                        }
                    }
                    Text(card.char, fontSize = 96.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                    FilledTonalButton(
                        onClick = { onSpeak(card.char, card.syllable) },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = EmeraldSoft, contentColor = EmeraldDeep)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Listen")
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(card.syllable, fontSize = 44.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text(card.familyName, fontSize = 16.sp, color = Color(0xFFE5B94E), fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "${card.exampleAmharic} (${card.examplePhonetic}) — ${card.exampleEnglish}",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(card.tip, fontSize = 12.sp, color = Color.White.copy(alpha = 0.72f), textAlign = TextAlign.Center)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedIconButton(
                onClick = {
                    flipped = false
                    index = (index - 1 + cards.size) % cards.size
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous")
            }

            Button(
                onClick = { onToggleLearned(card.id) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLearned) EmeraldDeep else SurfaceWhite,
                    contentColor = if (isLearned) Color.White else InkPrimary
                ),
                border = if (isLearned) null else BorderStroke(1.dp, Hairline),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text(if (isLearned) "Mastered" else "Mark Learned", fontSize = 12.sp)
            }

            OutlinedButton(
                onClick = { onTrace(card.char) },
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Trace", fontSize = 12.sp)
            }

            OutlinedIconButton(
                onClick = {
                    flipped = false
                    index = (index + 1) % cards.size
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next")
            }
        }
    }
}

@Composable
fun WriteScreen(
    initialChar: String,
    onSpeak: (String, String) -> Unit
) {
    val startFam = remember(initialChar) {
        FidelData.allChars.find { it.char == initialChar }?.familyId ?: FidelData.families.first().id
    }
    var familyId by remember(initialChar) { mutableStateOf(startFam) }
    var orderIdx by remember(initialChar) {
        val found = FidelData.allChars.find { it.char == initialChar }
        mutableIntStateOf(
            if (found != null) FidelData.families.first { it.id == found.familyId }.orders.indexOfFirst { it.char == found.char }.coerceAtLeast(0)
            else 0
        )
    }
    val family = FidelData.families.first { it.id == familyId }
    val active = family.orders[orderIdx.coerceIn(0, 6)]

    var strokes by remember(active.char) { mutableStateOf<List<List<Offset>>>(emptyList()) }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var showGuide by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Write & Trace", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                Text("${family.familyName} · ${active.orderName} (${active.syllable})", fontSize = 13.sp, color = InkMuted)
            }
            FilledTonalButton(
                onClick = { onSpeak(active.char, active.syllable) },
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = EmeraldSoft, contentColor = EmeraldDeep)
            ) {
                Text("Hear ${active.syllable}")
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, Hairline),
            modifier = Modifier.fillMaxWidth().height(320.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (showGuide) {
                    Text(
                        text = active.char,
                        fontSize = 180.sp,
                        color = EmeraldDeep.copy(alpha = 0.14f),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(active.char) {
                            detectDragGestures(
                                onDragStart = { offset -> currentStroke = listOf(offset) },
                                onDrag = { change, _ ->
                                    change.consume()
                                    currentStroke = currentStroke + change.position
                                },
                                onDragEnd = {
                                    if (currentStroke.isNotEmpty()) {
                                        strokes = strokes + listOf(currentStroke)
                                        currentStroke = emptyList()
                                    }
                                }
                            )
                        }
                ) {
                    val all = if (currentStroke.isNotEmpty()) strokes + listOf(currentStroke) else strokes
                    all.forEach { points ->
                        if (points.size > 1) {
                            val path = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                points.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(
                                path = path,
                                color = InkPrimary,
                                style = Stroke(width = 18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { if (strokes.isNotEmpty()) strokes = strokes.dropLast(1) },
                enabled = strokes.isNotEmpty()
            ) { Text("Undo") }
            OutlinedButton(
                onClick = { strokes = emptyList() },
                enabled = strokes.isNotEmpty()
            ) { Text("Clear") }
            FilterChip(
                selected = showGuide,
                onClick = { showGuide = !showGuide },
                label = { Text("Guide") }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            family.orders.forEachIndexed { i, ord ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (i == orderIdx) EmeraldDeep else SurfaceWhite,
                    border = if (i == orderIdx) null else BorderStroke(1.dp, Hairline),
                    modifier = Modifier.size(width = 50.dp, height = 60.dp).clickable {
                        orderIdx = i
                        strokes = emptyList()
                    }
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(ord.char, fontSize = 20.sp, color = if (i == orderIdx) Color.White else InkPrimary)
                        Text(ord.syllable, fontSize = 10.sp, color = if (i == orderIdx) Color.White.copy(alpha = 0.85f) else InkMuted)
                    }
                }
            }
        }

        Text("Choose Fidel family", fontSize = 12.sp, color = InkMuted, fontWeight = FontWeight.Medium)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FidelData.families.forEach { fam ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (fam.id == familyId) EmeraldSoft else SurfaceWhite,
                    border = BorderStroke(1.dp, if (fam.id == familyId) EmeraldDeep else Hairline),
                    modifier = Modifier.size(46.dp).clickable {
                        familyId = fam.id
                        orderIdx = 0
                        strokes = emptyList()
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(fam.orders.first().char, fontSize = 20.sp, color = if (fam.id == familyId) EmeraldDeep else InkPrimary)
                    }
                }
            }
        }
    }
}

private data class QuizItem(
    val prompt: String,
    val hint: String?,
    val speakText: String,
    val speakPhonetic: String,
    val options: List<Pair<String, String>>, // id to label
    val correctId: String,
    val explanation: String
)

@Composable
fun QuizScreen(
    soundEnabled: Boolean,
    speechRate: Float,
    audio: AmharicAudio
) {
    fun buildQuiz(): List<QuizItem> {
        val pool = FidelData.allChars.filter { FidelData.starterIds.contains(it.familyId) }
        return List(8) { idx ->
            if (idx % 2 == 0) {
                val target = pool.random()
                val others = pool.filter { it.syllable != target.syllable }.shuffled().take(3)
                val opts = (others + target).shuffled().map { it.id to it.syllable }
                QuizItem(
                    prompt = target.char,
                    hint = "Choose the sound for this Fidel character",
                    speakText = target.char,
                    speakPhonetic = target.syllable,
                    options = opts,
                    correctId = target.id,
                    explanation = "${target.char} is pronounced \"${target.syllable}\"."
                )
            } else {
                val target = DictionaryData.entries.random()
                val others = DictionaryData.entries.filter { it.id != target.id }.shuffled().take(3)
                val opts = (others + target).shuffled().map { it.id to it.english }
                QuizItem(
                    prompt = target.amharic,
                    hint = target.phonetic,
                    speakText = target.amharic,
                    speakPhonetic = target.phonetic,
                    options = opts,
                    correctId = target.id,
                    explanation = "${target.amharic} means \"${target.english}\"."
                )
            }
        }
    }

    var questions by remember { mutableStateOf(buildQuiz()) }
    var qIndex by remember { mutableIntStateOf(0) }
    var chosenId by remember { mutableStateOf<String?>(null) }
    var feedback by remember { mutableStateOf<FeedbackPhrase?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (done) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, Hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        if (score >= 5) "ጎበዝ! በጣም ጥሩ!" else "ጥሩ ሙከራ!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDeep
                    )
                    Text("Score: $score / ${questions.size}", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Button(
                        onClick = {
                            questions = buildQuiz()
                            qIndex = 0
                            chosenId = null
                            feedback = null
                            score = 0
                            done = false
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Start New Quiz")
                    }
                }
            }
            return@Column
        }

        val current = questions[qIndex]
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Beginner Quiz", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
            Text("Q ${qIndex + 1}/${questions.size} · Score $score", fontSize = 13.sp, color = EmeraldDeep, fontWeight = FontWeight.SemiBold)
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, Hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(current.prompt, fontSize = if (current.prompt.length <= 2) 72.sp else 36.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                current.hint?.let { Text(it, fontSize = 13.sp, color = InkMuted) }
                FilledTonalButton(
                    onClick = { audio.speak(current.speakText, current.speakPhonetic, soundEnabled, speechRate) },
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = EmeraldSoft, contentColor = EmeraldDeep)
                ) {
                    Text("Hear Pronunciation")
                }
            }
        }

        current.options.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { (id, label) ->
                    val isRight = id == current.correctId
                    val isPicked = id == chosenId
                    val bgColor = when {
                        chosenId == null -> SurfaceWhite
                        isRight -> EmeraldSoft
                        isPicked -> CrimsonSoft
                        else -> SurfaceWhite
                    }
                    val txtColor = when {
                        chosenId == null -> InkPrimary
                        isRight -> EmeraldDeep
                        isPicked -> CrimsonError
                        else -> InkMuted
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(1.dp, if (chosenId != null && isRight) EmeraldDeep else if (isPicked) CrimsonError else Hairline),
                        modifier = Modifier
                            .weight(1f)
                            .height(68.dp)
                            .clickable(enabled = chosenId == null) {
                                chosenId = id
                                val phrase = if (isRight) {
                                    score += 1
                                    FidelData.correctFeedback.random()
                                } else {
                                    FidelData.wrongFeedback.random()
                                }
                                feedback = phrase
                                audio.playQuizFeedback(phrase, soundEnabled, speechRate)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            Text(label, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = txtColor, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        feedback?.let { fb ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (fb.isCorrect) EmeraldSoft else CrimsonSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = if (fb.isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = if (fb.isCorrect) EmeraldDeep else CrimsonError
                        )
                        Text(
                            "${fb.amharic}  ${fb.english}",
                            fontWeight = FontWeight.Bold,
                            color = if (fb.isCorrect) EmeraldDeep else CrimsonError
                        )
                    }
                    Text(current.explanation, fontSize = 13.sp, color = InkPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { audio.playQuizFeedback(fb, true, speechRate) }) {
                            Text("Replay Voice")
                        }
                        Button(
                            onClick = {
                                if (qIndex + 1 >= questions.size) {
                                    done = true
                                } else {
                                    qIndex += 1
                                    chosenId = null
                                    feedback = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if (fb.isCorrect) EmeraldDeep else CrimsonError)
                        ) {
                            Text(if (qIndex + 1 >= questions.size) "Finish" else "Next")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DictionaryScreen(
    bookmarkedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onSpeak: (String, String) -> Unit,
    onTrace: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }

    val filtered = remember(query, category, bookmarkedIds) {
        val q = query.trim().lowercase()
        DictionaryData.entries.filter { entry ->
            val catMatch = when (category) {
                "All" -> true
                "Saved" -> bookmarkedIds.contains(entry.id)
                else -> entry.category.equals(category, ignoreCase = true)
            }
            val qMatch = q.isEmpty() ||
                entry.amharic.lowercase().contains(q) ||
                entry.phonetic.lowercase().contains(q) ||
                entry.english.lowercase().contains(q)
            catMatch && qMatch
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Offline Dictionary", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = InkPrimary)

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search buna, coffee, ቡና...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DictionaryData.categories.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat) }
                )
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { entry ->
                val isSaved = bookmarkedIds.contains(entry.id)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, Hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                                    Text(entry.amharic, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                                    Text(entry.phonetic, fontSize = 13.sp, color = EmeraldDeep, fontWeight = FontWeight.Medium)
                                }
                                Text(entry.english, fontSize = 14.sp, color = InkMuted)
                            }
                            Row {
                                IconButton(onClick = { onSpeak(entry.amharic, entry.phonetic) }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen", tint = EmeraldDeep)
                                }
                                IconButton(onClick = { onToggleBookmark(entry.id) }) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Bookmark",
                                        tint = if (isSaved) OchreGold else InkMuted
                                    )
                                }
                            }
                        }
                        Text("${entry.exampleAmharic} — ${entry.exampleEnglish}", fontSize = 12.sp, color = InkMuted)
                        TextButton(
                            onClick = { onTrace(entry.amharic.first().toString()) },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Trace first letter (${entry.amharic.first()})", fontSize = 12.sp, color = EmeraldDeep)
                        }
                    }
                }
            }
        }
    }
}
