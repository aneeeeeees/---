package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        GameRootScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun GameRootScreen(viewModel: GameViewModel = viewModel()) {
    val screenState by viewModel.screenState.collectAsState()

    // Base background gradient: Indigo & Purple Velvet theme for an engaging party night feel
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF140D2B),
                        Color(0xFF22113F),
                        Color(0xFF0F071D)
                    )
                )
            )
    ) {
        // Main Screen Router
        Crossfade(
            targetState = screenState,
            animationSpec = spring(),
            label = "ScreenTransition"
        ) { state ->
            when (state) {
                ScreenState.SETUP -> SetupScreen(viewModel)
                ScreenState.REVEAL_ROLES -> RevealRolesScreen(viewModel)
                ScreenState.QUESTION_PHASE -> QuestionPhaseScreen(viewModel)
                ScreenState.DISCUSSION -> DiscussionScreen(viewModel)
                ScreenState.VOTING -> VotingScreen(viewModel)
                ScreenState.RESULT -> ResultScreen(viewModel)
                
                ScreenState.ONLINE_CHOICE -> OnlineChoiceScreen(viewModel)
                ScreenState.ONLINE_LOBBY -> OnlineLobbyScreen(viewModel)
                ScreenState.ONLINE_REVEAL -> OnlineRevealScreen(viewModel)
                ScreenState.ONLINE_SELECT_TARGETS -> OnlineSelectTargetsScreen(viewModel)
                ScreenState.ONLINE_QUESTION_ROUND -> OnlineQuestionRoundScreen(viewModel)
                ScreenState.ONLINE_VOTING -> OnlineVotingScreen(viewModel)
                ScreenState.ONLINE_RESULT_SCREEN -> OnlineResultScreen(viewModel)
            }
        }

        // Mandatory Credit: "made with anes" bottom-right overlay
        Text(
            text = "made with anes",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Light,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 8.dp, end = 12.dp)
        )
    }
}

// ==================== SETUP SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(viewModel: GameViewModel) {
    val players by viewModel.players.collectAsState()
    val categories = viewModel.categories
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val isAIGeneratedMode by viewModel.isAIGeneratedMode.collectAsState()
    val isGeneratingWithAI by viewModel.isGeneratingWithAI.collectAsState()
    val aiError by viewModel.aiError.collectAsState()
    val customAIPrompt by viewModel.customAIPrompt.collectAsState()

    var newPlayerName by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Decorative Hero Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
                .clip(RoundedCornerShape(16.dp)),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Box {
                Image(
                    painter = painterResource(id = R.drawable.img_bra_alsalfa_header),
                    contentDescription = "بَرًّا السَّالْفَة",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Black scratch overlay to make text pop
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                            )
                        )
                )
                Text(
                    text = "بَرَّا السَّالْفَة\nArabic Party Game",
                    color = Color(0xFFFFBF00),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 28.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Players Section Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.07f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "👥 اللاعبين (${players.size})",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Right
                    )
                    Text(
                        text = "الحد الأدنى 3 لاعبين",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Input field
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (newPlayerName.isNotBlank()) {
                                viewModel.addPlayer(newPlayerName)
                                newPlayerName = ""
                                keyboardController?.hide()
                            }
                        },
                        modifier = Modifier
                            .background(Color(0xFF5E2CAF), CircleShape)
                            .size(44.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "أضف", tint = Color.White)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    TextField(
                        value = newPlayerName,
                        onValueChange = { newPlayerName = it },
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp)),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.1f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        placeholder = {
                            Text(
                                "اكتب اسم اللاعب هنا...",
                                color = Color.White.copy(alpha = 0.4f),
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            if (newPlayerName.isNotBlank()) {
                                viewModel.addPlayer(newPlayerName)
                                newPlayerName = ""
                                keyboardController?.hide()
                            }
                        }),
                        textStyle = LocalTextStyle.current.copy(
                            textAlign = TextAlign.Right,
                            fontSize = 14.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Players Chip group
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    players.forEach { p ->
                        Surface(
                            color = Color(0xFF2C1E4E),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                            modifier = Modifier.clickable { viewModel.removePlayer(p.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "حذف",
                                    tint = Color.Red.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = p.name,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Categories & AI Section
        Text(
            text = "📂 اختر فئة أو ولد بالذكاء الاصطناعي",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            textAlign = TextAlign.Right
        )

        // Category options row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
        ) {
            // AI Category option first
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isAIGeneratedMode) Color(0xFF5A2BB1) else Color.White.copy(alpha = 0.07f)
                ),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = 2.dp,
                    color = if (isAIGeneratedMode) Color(0xFFFFBF00) else Color.Transparent
                ),
                modifier = Modifier
                    .width(130.dp)
                    .height(90.dp)
                    .clickable { viewModel.setAIGeneratedMode(true) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("🧠", fontSize = 24.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "ذكاء اصطناعي",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Normal Offline Categories
            categories.forEach { cat ->
                val isSelected = selectedCategory?.id == cat.id && !isAIGeneratedMode
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFF3F2582) else Color.White.copy(alpha = 0.05f)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = if (isSelected) Color(0xFFFFBF00) else Color.Transparent
                    ),
                    modifier = Modifier
                        .width(130.dp)
                        .height(90.dp)
                        .clickable { viewModel.selectCategory(cat) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(cat.icon, fontSize = 24.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            cat.nameAr,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Custom AI Prompt Field (Only if AI Mode is selected)
        AnimatedVisibility(visible = isAIGeneratedMode) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.07f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🧠 فكرة التوليد بالذكاء الاصطناعي (اختياري)",
                        color = Color(0xFFFFBF00),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Right
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = customAIPrompt,
                        onValueChange = { viewModel.updateCustomAIPrompt(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp)),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.1f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        placeholder = {
                            Text(
                                "مثال: مأكولات شعبية، ماركات سيارات مشهورة، أفلام خيال علمي... اتركه فارغاً لعشوائي",
                                color = Color.White.copy(alpha = 0.35f),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        textStyle = LocalTextStyle.current.copy(
                            textAlign = TextAlign.Right,
                            fontSize = 13.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "💡 سيقوم Gemini بنمذجة كلمة سرية و9 خيارات متشابهة لمستوى فائق التحدي!",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Right
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Error message if any
        if (!aiError.isNullOrEmpty()) {
            Text(
                text = aiError!!,
                color = Color(0xFFFF5252),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Start button!
        Button(
            onClick = { viewModel.startRound() },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFBF00)
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !isGeneratingWithAI
        ) {
            if (isGeneratingWithAI) {
                CircularProgressIndicator(color = Color(0xFF130924), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text("جاري استدعاء الذكاء الاصطناعي...", color = Color(0xFF130924), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            } else {
                Text("ابدأ الجولة 🎮", color = Color(0xFF130924), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ==================== REVEAL ROLES SCREEN ====================
@Composable
fun RevealRolesScreen(viewModel: GameViewModel) {
    val players by viewModel.players.collectAsState()
    val revealIndex by viewModel.revealIndex.collectAsState()
    val isRoleRevealed by viewModel.isRoleRevealed.collectAsState()
    val secretWord by viewModel.secretWord.collectAsState()
    val braAlsalfaPlayer by viewModel.braAlsalfaPlayer.collectAsState()

    val currentPlayer = players.getOrNull(revealIndex) ?: return
    val isImpostor = currentPlayer.id == braAlsalfaPlayer?.id

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // TOP Section
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "🤫 مرحلة كشف الأدوار",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { (revealIndex + 0.5f) / players.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(0xFFFFBF00),
                trackColor = Color.White.copy(alpha = 0.1f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "اللاعب ${revealIndex + 1} من ${players.size}",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )
        }

        // MID Section: Pass instructions & Card
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "سلم الهاتف باليد لـ:",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = currentPlayer.name,
                color = Color(0xFFFFBF00),
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Mystery Revealing Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isRoleRevealed) Color(0xFF1E133F) else Color(0xFF2E1A4E)
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = 2.dp,
                    color = if (isRoleRevealed) Color(0xFF5A2BB1) else Color.White.copy(alpha = 0.15f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 260.dp)
                    .clickable { viewModel.toggleReveal() },
                elevation = CardDefaults.cardElevation(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 260.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (!isRoleRevealed) {
                        // Unrevealed view
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "مغلق",
                                tint = Color(0xFFFFBF00),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "اضغط لـكـشـف الـسّـالـفـة 👆",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "تأكد ألا يشاهد الكلمة أحد غيرك!",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // REVEALED View
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (isImpostor) {
                                Text("🕵️‍♂️", fontSize = 56.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "أنت بَرَّا السَّالْفَة!",
                                    color = Color(0xFFFF5252),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "أنت لا تعرف الكلمة السرية! تموه بذكاء وراقب الكلمات التي يقولها اللاعبون لتكتشف السالفة قبل أن يكتشفوك!",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Text("👍", fontSize = 56.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "أنت داخل السالفة كشريك!",
                                    color = Color(0xFF4CAF50),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "الكلمة السرية هي:",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = viewModel.getHalfObscuredWord(secretWord),
                                    color = Color(0xFFFFBF00),
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                Text(
                                    text = "⚠️ الكلمة مغطاة جزئياً لحمايتها! خمن النصف الآخر بحذر.",
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                Text(
                                    text = "تكلم بحذر مع الشركاء حتى لا يكتشف بَرَّا السَّالْفَة الكلمة السرية!",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // BOTTOM Action Button
        Button(
            onClick = { viewModel.nextReveal() },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRoleRevealed) Color(0xFFFFBF00) else Color.White.copy(alpha = 0.1f)
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = isRoleRevealed
        ) {
            val nextPlayer = players.getOrNull(revealIndex + 1)
            val btnText = if (nextPlayer != null) {
                "فهمت، اخبر اللاعب التالي 🤫"
            } else {
                "بدء مرحلة التحقيق والأسئلة 🔎"
            }
            Text(
                text = btnText,
                color = if (isRoleRevealed) Color(0xFF130924) else Color.White.copy(alpha = 0.4f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ==================== QUESTION PHASE SCREEN (NEWLY ENHANCED!) ====================
@Composable
fun QuestionPhaseScreen(viewModel: GameViewModel) {
    val questionTurns by viewModel.questionTurns.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()

    val activeTurn = questionTurns.getOrNull(currentIndex) ?: return

    // Countdown timer setup
    var timeLeft by remember { mutableStateOf(45) }
    var isTimerRunning by remember { mutableStateOf(true) }

    LaunchedEffect(key1 = timeLeft, key2 = isTimerRunning, key3 = currentIndex) {
        if (isTimerRunning && timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
        }
    }

    // Reset timer on turn shift
    LaunchedEffect(key1 = currentIndex) {
        timeLeft = 45
        isTimerRunning = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "🔎 مرحلة الأسئلة والتحقيق",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "وجهوا الأسئلة حسب تدوير هاتف اللعبة المنظم",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { (currentIndex + 1) / questionTurns.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(0xFFFFBF00),
                trackColor = Color.White.copy(alpha = 0.1f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "السؤال ${currentIndex + 1} من ${questionTurns.size}",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )
        }

        // Active Turn Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "دور السؤال الآن:",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Respondent
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(Color(0xFF5A2BB1), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👤", fontSize = 28.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeTurn.answerer,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("يجيب", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Text(
                        text = "⬅️\nيسأل\n⬅️",
                        color = Color(0xFFFFBF00),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.width(20.dp))

                    // Interrogator
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(Color(0xFFFFBF00), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🎤", fontSize = 28.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeTurn.asker,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("يسأل", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "يا ${activeTurn.asker}، اسأل ${activeTurn.answerer} سؤالاً ملمحاً ذكياً لتتأكد من معرفته بالسالفة دون الإفصاح عن الكلمات صراحة!",
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Circular Timer Visualizer
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(Color.White.copy(alpha = 0.05f), CircleShape)
                    .border(
                        2.5.dp,
                        if (timeLeft < 10) Color(0xFFFF5252) else Color(0xFFFFBF00),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "00:${if (timeLeft < 10) "0$timeLeft" else timeLeft}",
                        color = if (timeLeft < 10) Color(0xFFFF5252) else Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ثانية متبقية",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 9.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Timer controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { timeLeft = 45 },
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.White.copy(alpha = 0.08f), CircleShape)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "إعادة", tint = Color.White, modifier = Modifier.size(18.dp))
                }

                IconButton(
                    onClick = { isTimerRunning = !isTimerRunning },
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (isTimerRunning) Color(0xFFFF5252).copy(alpha = 0.3f) else Color(0xFF4CAF50).copy(alpha = 0.3f),
                            CircleShape
                        )
                ) {
                    if (isTimerRunning) {
                        Text("⏸", color = Color(0xFFFF5252), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "تحكم",
                            tint = Color(0xFF4CAF50)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.skipToDiscussion() },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("تخطي للنقاش ⏭️", color = Color.White, fontSize = 14.sp)
            }

            Button(
                onClick = { viewModel.nextQuestionTurn() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFBF00)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1.2f)
                    .height(48.dp)
            ) {
                val buttonLabel = if (currentIndex + 1 < questionTurns.size) "السؤال التالي ➡️" else "انتقال للنقاش 💬"
                Text(buttonLabel, color = Color(0xFF130924), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==================== DISCUSSION SCREEN ====================
@Composable
fun DiscussionScreen(viewModel: GameViewModel) {
    // Countdown timer for general discussion
    var chatTimeLeft by remember { mutableStateOf(60) }
    var running by remember { mutableStateOf(true) }

    LaunchedEffect(key1 = chatTimeLeft, key2 = running) {
        if (running && chatTimeLeft > 0) {
            delay(1000L)
            chatTimeLeft -= 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // TOP Section
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "💬 مرحلة النقاش والمواجهة",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "كل اللاعبين سألوا وسُئلوا! الآن تناقشوا بحرية وصوبوا أصابع الاتهام. من المحتار؟ من كانت إجابته متناقضة أو غامضة جداً؟",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }

        // Timer Panel
        Box(
            modifier = Modifier
                .size(170.dp)
                .background(Color.White.copy(alpha = 0.05f), CircleShape)
                .border(2.dp, Color(0xFFFFBF00), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "00:${if (chatTimeLeft < 10) "0$chatTimeLeft" else chatTimeLeft}",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "وقت النقاش الموصى به",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(
                        onClick = { chatTimeLeft = 60 },
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "إعادة ثانية", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                    IconButton(
                        onClick = { running = !running },
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        if (running) {
                            Text("⏸", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "توقف",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Guidelines
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.06f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "📌 ارشادات هامة للتحقيق",
                    color = Color(0xFFFFBF00),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "اتفاق الحكايات والتحايل هما سلاح الشركاء، بينما الشكوك والاستدراج هما غاية بَرَّا السَّالْفَة!",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.startVoting() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFBF00)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = "🗳️ الانتقال للتصويت السري 🗳️",
                color = Color(0xFF130924),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ==================== VOTING SCREEN ====================
@Composable
fun VotingScreen(viewModel: GameViewModel) {
    val players by viewModel.players.collectAsState()
    val votes by viewModel.votes.collectAsState()
    val currentVoterIndex by viewModel.currentVoterIndex.collectAsState()

    // The player who is currently voting
    val currentVoter = players.getOrNull(currentVoterIndex)

    var hasConfirmedTurn by remember(currentVoterIndex) { mutableStateOf(false) }
    var selectedPlayer by remember(currentVoterIndex) { mutableStateOf<Player?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        if (currentVoter == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFFFBF00))
            }
        } else if (!hasConfirmedTurn) {
            // Pass phone cover screen to prevent players spying on other player's votes
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(Color.White.copy(alpha = 0.08f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🗳️", fontSize = 48.sp)
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "دور اللاعب الحالي للتصويت:",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = currentVoter.name,
                    color = Color(0xFFFFBF00),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "مرّر الهاتف إلى [ ${currentVoter.name} ] واضغط على الزر للتصويت بسريّة تامة!",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp),
                    lineHeight = 20.sp
                )
            }

            Button(
                onClick = { hasConfirmedTurn = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E2CAF)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "أنا جاهز للتصويت 🤫",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            // Actual voting screen
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "🗳️ تصويت سري وفردي",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "المُصوّت الحالي: ",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 15.sp
                    )
                    Text(
                        text = currentVoter.name,
                        color = Color(0xFFFFBF00),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "اختر الشخص الذي تعتقد قناعةً أنه \"بَرَّا السَّالْفَة\"",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Candidates are all players except the current voter (cannot vote for oneself)
            val candidates = players.filter { it.id != currentVoter.id }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(candidates) { p ->
                    val isSelected = selectedPlayer?.id == p.id
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFFF5252).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.06f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = 2.dp,
                            color = if (isSelected) Color(0xFFFF5252) else Color.White.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPlayer = p }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(Color(0xFFFF5252), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "محدد",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = p.name,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color.White.copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("👤", fontSize = 18.sp)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Confirm vote
            Button(
                onClick = {
                    selectedPlayer?.let { suspect ->
                        viewModel.submitIndividualVote(currentVoter.id, suspect.id)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF5252)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = selectedPlayer != null
            ) {
                val progressText = "${currentVoterIndex + 1} من ${players.size}"
                val label = if (selectedPlayer != null) {
                    "تسجيل اتهام ضد: [ ${selectedPlayer!!.name} ] ($progressText) 🔴"
                } else {
                    "اختر المتهم لتسجيل صوتك"
                }
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ==================== RESULT SCREEN ====================
@Composable
fun ResultScreen(viewModel: GameViewModel) {
    val braAlsalfaPlayer by viewModel.braAlsalfaPlayer.collectAsState()
    val votedPlayer by viewModel.votedPlayer.collectAsState()
    val secretWord by viewModel.secretWord.collectAsState()
    val wordsForGuessing by viewModel.wordsForGuessing.collectAsState()
    val guessResult by viewModel.guessResult.collectAsState()
    val votes by viewModel.votes.collectAsState()
    val players by viewModel.players.collectAsState()
    val isBraAlsalfaRevealed by viewModel.isBraAlsalfaRevealed.collectAsState()

    val scope = rememberCoroutineScope()
    val correctAccusation = votedPlayer?.id == braAlsalfaPlayer?.id

    // Use local Compose states to transition to Guessing Phone-Pass and actual Guessing list
    var isGuessingPhaseStarted by remember { mutableStateOf(false) }
    var showPassPhoneForGuessing by remember { mutableStateOf(true) }
    var suspenseCountdown by remember { mutableStateOf(-1) }

    LaunchedEffect(suspenseCountdown) {
        if (suspenseCountdown > 0) {
            scope.launch { SoundSynthesizer.playSuspense() }
            delay(1500)
            suspenseCountdown -= 1
            if (suspenseCountdown == 0) {
                viewModel.revealBraAlsalfa()
                suspenseCountdown = -1
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Main Screen Header depending on phase
        Text(
            text = if (guessResult != null) "🏁 النتيجة النهائية للعبة" else if (isGuessingPhaseStarted) "🔮 مرحلة التخمين والسرقة" else "📊 نتائج واعترافات الدورة",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (suspenseCountdown > 0) {
            // ==================== SUSPENSE COUNTDOWN MODE ====================
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E0C3F)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(3.dp, Color(0xFFFFBF00)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "🚨 كشف المتسلل 🚨",
                        color = Color(0xFFFF5252),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "جاري كشف من هو بَرَّا السَّالْفَة الحقيقي...",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(48.dp))
                    
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .background(Color(0xFFFFBF00).copy(alpha = 0.12f), CircleShape)
                            .border(4.dp, Color(0xFFFFBF00), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = suspenseCountdown.toString(),
                            color = Color(0xFFFFBF00),
                            fontSize = 72.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(48.dp))
                    Text(
                        text = "استعدوا للصدمة! 😱🔥",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else if (!isBraAlsalfaRevealed) {
            // ==================== PHASE 1: DISPLAY DETAILED VOTING STATISTICS ====================
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "📊 إحصائيات تصويت اللاعبين",
                        color = Color(0xFFFFBF00),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    players.forEach { p ->
                        val count = votes.values.count { it == p.id }
                        val progress = if (players.isNotEmpty()) count.toFloat() / players.size else 0f

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = p.name,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$count أصوات 🗳️",
                                    color = if (count > 0) Color(0xFFFF5252) else Color.White.copy(alpha = 0.5f),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = if (count > 0) Color(0xFFFF5252) else Color(0xFF5E2CAF),
                                trackColor = Color.White.copy(alpha = 0.1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "صوتّ الأغلبية على اتهام: [ ${votedPlayer?.name ?: "لا أحد"} ]",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { suspenseCountdown = 3 },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFBF00)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "🔥 كشف هوية بَرَّا السَّالْفَة الحقيقي 🔥",
                    color = Color(0xFF130924),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black
                )
            }

        } else if (!isGuessingPhaseStarted) {
            // ==================== PHASE 2: REVEAL WHO WAS BRA ALSALFA AND SHOW SUSPENSE CARDS ====================
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (correctAccusation) Color(0xFF4CAF50).copy(alpha = 0.12f) else Color(0xFFFF5252).copy(alpha = 0.12f)
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(2.dp, if (correctAccusation) Color(0xFF4CAF50) else Color(0xFFFF5252)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (correctAccusation) {
                        Text("🎯", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "لقد كشفتم بَرَّا السَّالْفَة! 🎉",
                            color = Color(0xFF81C784),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "كفو! لقد صوتّم بنجاح على المتسلل الحقيقي:\n[ ${votedPlayer?.name} ]",
                            color = Color.White,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                    } else {
                        Text("🤪", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "أوووبس! لقد نجح المتسلل في خداع الجلسة! 🤣",
                            color = Color(0xFFFF8A8A),
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "لقد اتهمتم الشريك البريء [ ${votedPlayer?.name} ]!\nبينما كان بَرَّا السَّالْفَة الحقيقي يراقب حيرتكم ويستمتع بانتصاره في صمت!",
                            color = Color.White,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "بَرَّا السَّالْفَة الحقيقي في هذه الدورة:",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 13.sp
                    )
                    Text(
                        text = "🕵️‍♂️ ${braAlsalfaPlayer?.name} 🕵️‍♂️",
                        color = Color(0xFFFFBF00),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "⚠️ لم ينتهي التحدي بعد! الكلمة السرية (السالفة) محجوبة الآن ولا يمكن لأحد كشفها حتى تخمينها!",
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    isGuessingPhaseStarted = true
                    showPassPhoneForGuessing = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E2CAF)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "🔮 انتقال لمرحلة تخمين الكلمة السرية 🔮",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

        } else if (guessResult == null) {
            // ==================== PHASE 3: GUESSING MODE (PHONE PASS & 10 WORD BUTTONS) ====================
            if (showPassPhoneForGuessing) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(Color.White.copy(alpha = 0.08f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🤫🕵️‍♂️", fontSize = 48.sp)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "مرحلة تخمين وسرقة الدورة",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "مرّر الهاتف للذي برا سالفة: [ ${braAlsalfaPlayer?.name} ]",
                        color = Color(0xFFFFBF00),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "يا [ ${braAlsalfaPlayer?.name} ]، ستظهر لك الآن ١٠ كلمات متقاربة جداً، من ضمنها الكلمة السرية الحقيقية (السالفة) التي كان يدور حولها النقاش. خمنها واغنم بفوز الدورة بالرغم من كل شيء!",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 21.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = { showPassPhoneForGuessing = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E2CAF)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text(
                            text = "أنا [ ${braAlsalfaPlayer?.name} ] وجاهز للسرقة 😎",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // Actual guessing process: 10 options cleanly rendered for Bra Alsalfa
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E113F)),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, Color(0xFFFFBF00).copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🎯 فرصتك الأخيرة للتسلل والسرقة 🎯",
                            color = Color(0xFFFFBF00),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "يا [ ${braAlsalfaPlayer?.name} ]، خمن السالفة لتكسب الرهان!",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "👇 اختر كلمة واحدة من الكلمات العشر التالية:",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Grid layout with 10 closely matching options
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    wordsForGuessing.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { item ->
                                Button(
                                    onClick = { viewModel.guessWord(item) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White.copy(alpha = 0.08f)
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.18f)),
                                    modifier = Modifier
                                        .weight(1.0f)
                                        .height(52.dp)
                                ) {
                                    Text(
                                        text = item,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // ==================== PHASE 4: FINAL REVELATION SUMMARY ====================
            val guessedCorrectly = guessResult == true
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (guessedCorrectly) Color(0xFF4CAF50).copy(alpha = 0.12f) else Color(0xFFFF5252).copy(alpha = 0.12f)
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(2.dp, if (guessedCorrectly) Color(0xFF4CAF50) else Color(0xFFFF5252)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (guessedCorrectly) {
                        Text("💋😘", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "الله عليك! 🔥",
                            color = Color(0xFF81C784),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "بَرَّا السَّالْفَة الأسطوري [ ${braAlsalfaPlayer?.name} ] داهية وغيّر مجرى الأمور! لقد نجح في تخمين السالفة بالرغم من كافة الظنون وسرق فوز الدورة بالكامل بجدارة وسرور!",
                            color = Color.White,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(
                            onClick = { scope.launch { SoundSynthesizer.playKiss() } },
                            colors = ButtonDefaults.textButtonColors(containerColor = Color.White.copy(alpha = 0.08f))
                        ) {
                            Text("🔊 تشغيل صوت البوسة مجدداً", color = Color.White)
                        }
                    } else {
                        Text("💨🤢", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "خيرها في غيرها! 🤣",
                            color = Color(0xFFFF8A8A),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "بَرَّا السَّالْفَة [ ${braAlsalfaPlayer?.name} ] لم يحالفه الحظ وأخطأ في تخمينه، لتلاحقه ضحكات الخسارة الفكاهية والضرطة الطريفة من شركاء السالفة الحقيقيين داخل الحكاية!",
                            color = Color.White,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(
                            onClick = { scope.launch { SoundSynthesizer.playFart() } },
                            colors = ButtonDefaults.textButtonColors(containerColor = Color.White.copy(alpha = 0.08f))
                        ) {
                            Text("🔊 تشغيل صوت الضرطة مجدداً", color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "الكلمة السرية (السالفة) الحقيقية كانت:",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 13.sp
                    )
                    Text(
                        text = "✨ [ $secretWord ] ✨",
                        color = Color(0xFFFFBF00),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Replay button
            Button(
                onClick = { viewModel.resetToSetup() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFBF00)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "العودة للرئيسية واللعب مجدداً 🔄",
                    color = Color(0xFF130924),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}
