package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ==================== ONLINE CHOICE / LOADING SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineChoiceScreen(viewModel: GameViewModel) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isGenerating by viewModel.isGeneratingWithAI.collectAsState()
    val onlineError by viewModel.onlineError.collectAsState()

    val roomCodeInput by viewModel.onlineRoomCodeInput.collectAsState()
    val playerNameInput by viewModel.onlinePlayerNameInput.collectAsState()

    var showJoinDialog by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedCommsMode by remember { mutableStateOf("TEXT") } // "TEXT", "VOICE", "FREE"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Large Decorative Icon / App Logo Area
        Text("🕵️‍♂️", fontSize = 72.sp, modifier = Modifier.padding(bottom = 8.dp))
        Text(
            text = "بَرَّا السَّالْفَة",
            color = Color(0xFFFFBF00),
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
        Text(
            text = "لعبة الحفلات والتمويه والذكاء العربي",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.padding(top = 4.dp, bottom = 28.dp)
        )

        // Error message card
        if (onlineError != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFC62828).copy(alpha = 0.15f)),
                border = BorderStroke(1.dp, Color(0xFFC62828)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = onlineError ?: "",
                    color = Color(0xFFFF8A80),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Category 1: Local Offline Play (📱 العب بـ هاتف واحد)
        Card(
            onClick = { viewModel.changeToOfflineScreen() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .testTag("offline_play_card"),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "📱 لعب جماعي (هاتف واحد)",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "كل اللاعبين يجتمعون على هذا الهاتف ويمررونه بالتناوب لكشف الكلمة ومرحلة الأسئلة.",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Right
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Box(
                    modifier = Modifier
                        .background(Color(0xFF4A148C), CircleShape)
                        .size(52.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Phone,
                        contentDescription = "Offline Play",
                        tint = Color(0xFFFFBF00),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Category 2: Online Multiplayer Play (🌍 غرف أونلاين عبر الإنترنت)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.07f)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, Color(0xFF5E2CAF)),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "🌍 لعب أونلاين (كل لاعب بهاتفه)",
                            color = Color(0xFFFFBF00),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Right
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "أنشئ غرفة تجمعك مع أصدقائك عن بُعد بمزايا الشات المطور والمايكروفون المفتوح واللعب الحر السريع!",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            textAlign = TextAlign.Right
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFBF00).copy(alpha = 0.1f), CircleShape)
                            .size(52.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Online Play",
                            tint = Color(0xFFFFBF00),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons inside Online card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Create Room Button
                    Button(
                        onClick = {
                            showCreateDialog = true
                            showJoinDialog = false
                            viewModel.clearOnlineError()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("create_room_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E2CAF)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "أنشئ غرفة", tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("أنشئ غرفة 🔑", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    // Join Room Button
                    Button(
                        onClick = {
                            showJoinDialog = true
                            showCreateDialog = false
                            viewModel.clearOnlineError()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("join_room_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFBF00)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Face, contentDescription = "انضم لغرفة", tint = Color(0xFF140D2B))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("انضم لغرفة 🚪", color = Color(0xFF140D2B), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Loading animation or Dialog triggers
        if (isGenerating) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFFFBF00))
            }
        }

        // --- Dialogs / Forms ---
        if (showCreateDialog) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1335)),
                border = BorderStroke(1.dp, Color(0xFF5E2CAF)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "🛠️ إنشاء غرفة جديدة أونلاين",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Nickname Input
                    TextField(
                        value = playerNameInput,
                        onValueChange = { viewModel.updateOnlinePlayerNameInput(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp)),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.08f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.04f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        placeholder = {
                            Text("اكتب اسمك المستعار...", color = Color.White.copy(alpha = 0.35f), textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "💬 اختر وضع التواصل والأسئلة:",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Communication Mode Toggle Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Free Play
                        Card(
                            onClick = { selectedCommsMode = "FREE" },
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedCommsMode == "FREE") Color(0xFF5E2CAF) else Color.White.copy(alpha = 0.05f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("🎮", fontSize = 18.sp)
                                Text("لعب حر", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Voice Chat
                        Card(
                            onClick = { selectedCommsMode = "VOICE" },
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedCommsMode == "VOICE") Color(0xFF5E2CAF) else Color.White.copy(alpha = 0.05f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("🎙️", fontSize = 18.sp)
                                Text("فويس شات", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Text Chat
                        Card(
                            onClick = { selectedCommsMode = "TEXT" },
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedCommsMode == "TEXT") Color(0xFF5E2CAF) else Color.White.copy(alpha = 0.05f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("💬", fontSize = 18.sp)
                                Text("شات كتابة", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.createOnlineRoom(playerNameInput, selectedCommsMode)
                            keyboardController?.hide()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E2CAF)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("إنشاء غرفة الآن 🔑", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (showJoinDialog) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1335)),
                border = BorderStroke(1.dp, Color(0xFFFFBF00)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "🚪 انضمام لغرفة أونلاين قائمة",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Nickname Input
                    TextField(
                        value = playerNameInput,
                        onValueChange = { viewModel.updateOnlinePlayerNameInput(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp)),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.08f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.04f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        placeholder = {
                            Text("اكتب اسمك المستعار...", color = Color.White.copy(alpha = 0.35f), textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Room Code Input (4 Digits)
                    TextField(
                        value = roomCodeInput,
                        onValueChange = { viewModel.updateOnlineRoomCodeInput(it.take(4)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp)),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.08f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.04f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        placeholder = {
                            Text("رمز الغرفة (4 أرقام)...", color = Color.White.copy(alpha = 0.35f), textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            viewModel.joinOnlineRoom(roomCodeInput, playerNameInput)
                            keyboardController?.hide()
                        })
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.joinOnlineRoom(roomCodeInput, playerNameInput)
                            keyboardController?.hide()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFBF00)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("انضم للغرفة 🚪", color = Color(0xFF140D2B), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


// ==================== ONLINE LOBBY SCREEN ====================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnlineLobbyScreen(viewModel: GameViewModel) {
    val room by viewModel.onlineRoomState.collectAsState()
    val isGenerating by viewModel.isGeneratingWithAI.collectAsState()
    val onlineError by viewModel.onlineError.collectAsState()
    val myPlayerId by viewModel.myOnlinePlayerId.collectAsState()
    val customizedPrompt by viewModel.customAIPrompt.collectAsState()

    val clipboardManager = LocalClipboardManager.current

    val currentRoom = room ?: return
    val isHost = currentRoom.hostId == myPlayerId
    val categories = viewModel.categories

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("رمز الغرفة أونلاين 🔑", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentRoom.roomCode,
                        color = Color(0xFFFFBF00),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { clipboardManager.setText(AnnotatedString(currentRoom.roomCode)) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Copy", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }

                Text(
                    text = when (currentRoom.communicationMode) {
                        "TEXT" -> "💬 طور التواصل: شات كتابي مغلق (2 رسائل فقط بكل جولة)"
                        "VOICE" -> "🎙️ طور التواصل: فويس شات صوتي (مايك للأطراف والباقي منصتين)"
                        else -> "🎮 طور التواصل: لعب حر متصل (بدون أدوات، للتحدث المباشر)"
                    },
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Categories Configuration Area
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "🏷️ فئة اللعبة والكلمة",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (isHost) {
                    // Host can configure categories
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        // AI Prompt toggle
                        FilterChip(
                            selected = currentRoom.isAIGenerated,
                            onClick = { viewModel.updateOnlineCategoryAndMode(currentRoom.selectedCategoryId, !currentRoom.isAIGenerated) },
                            label = { Text("ذكاء اصطناعي 🧑‍💻", color = Color.White, fontSize = 11.sp) },
                            modifier = Modifier.padding(2.dp)
                        )

                        categories.forEach { cat ->
                            FilterChip(
                                selected = !currentRoom.isAIGenerated && currentRoom.selectedCategoryId == cat.id,
                                onClick = { viewModel.updateOnlineCategoryAndMode(cat.id, false) },
                                label = { Text("${cat.icon} ${cat.nameAr}", color = Color.White, fontSize = 11.sp) },
                                modifier = Modifier.padding(2.dp)
                            )
                        }
                    }

                    if (currentRoom.isAIGenerated) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "صف الكلمة للذكاء الاصطناعي (أو اترك فارغاً لعشوائي):",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        TextField(
                            value = customizedPrompt,
                            onValueChange = { viewModel.updateCustomAIPrompt(it) },
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.1f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            placeholder = { Text("مثلاً: أكلة سعودية، سيارة رياضية...", color = Color.White.copy(alpha = 0.3f), fontSize = 12.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth()) }
                        )
                    }
                } else {
                    // Members see configured room category
                    val activeCategory = categories.firstOrNull { it.id == currentRoom.selectedCategoryId }
                    Text(
                        text = if (currentRoom.isAIGenerated) "الفئة المحددة: ✨ ذكاء اصطناعي مخصص"
                               else "الفئة المحددة: ${activeCategory?.icon} ${activeCategory?.nameAr}",
                        color = Color(0xFFFFBF00),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Players section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الحد الأدنى 3 أبطال للبدء",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp
                    )
                    Text(
                        text = "👥 اللاعبين المتصلين (${currentRoom.players.size})",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    currentRoom.players.forEach { player ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (player.isReady) "جاهز ✓" else "انتظار...",
                                color = if (player.isReady) Color(0xFF4CAF50) else Color(0xFFFFC107),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (player.isHost) {
                                    Text(
                                        text = "المضيف 👑",
                                        color = Color(0xFFFFBF00),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .background(Color(0xFFFFBF00).copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = player.name,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (onlineError != null) {
            Text(
                text = onlineError ?: "",
                color = Color(0xFFFF5252),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        if (isGenerating) {
            CircularProgressIndicator(color = Color(0xFFFFBF00))
        }

        // CTAs in the footer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Leave room button
            Button(
                onClick = { viewModel.leaveRoom() },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.weight(0.4f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("خروج 🚪", color = Color.White, fontSize = 13.sp)
            }

            if (isHost) {
                // Host Starts game
                val canStart = currentRoom.players.size >= 3 && currentRoom.players.all { it.isReady }
                Button(
                    onClick = { viewModel.startOnlineGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    enabled = canStart,
                    modifier = Modifier.weight(0.6f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("ابدأ اللعبة 🚀", color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                // Client sets Ready status
                val amIReady = currentRoom.players.firstOrNull { it.id == myPlayerId }?.isReady ?: false
                Button(
                    onClick = { viewModel.toggleOnlineReady() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (amIReady) Color.White.copy(alpha = 0.15f) else Color(0xFFFFBF00)
                    ),
                    modifier = Modifier.weight(0.6f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (amIReady) "جاهز! (تراجع)" else "جاهز للعب! ✓",
                        color = if (amIReady) Color.White else Color(0xFF140D2B),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}


// ==================== ONLINE REVEAL SCREEN ====================
@Composable
fun OnlineRevealScreen(viewModel: GameViewModel) {
    val room by viewModel.onlineRoomState.collectAsState()
    val myId by viewModel.myOnlinePlayerId.collectAsState()
    val isRevealed by viewModel.isOnlineRevealOpened.collectAsState()

    val currentRoom = room ?: return
    val myPlayerObj = currentRoom.players.firstOrNull { it.id == myId } ?: return
    val isImpostor = myPlayerObj.role == "OUTSIDE"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "🤫 كشف الأدوار أونلاين",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { 1.0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(0xFFFFBF00),
                trackColor = Color.White.copy(alpha = 0.1f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "مرحباً بطل الغرفة:",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 16.sp
            )
            Text(
                text = myPlayerObj.name,
                color = Color(0xFFFFBF00),
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isRevealed) Color(0xFF1E133F) else Color(0xFF2E1A4E)
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = 2.dp,
                    color = if (isRevealed) Color(0xFF5A2BB1) else Color.White.copy(alpha = 0.15f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 250.dp)
                    .clickable { viewModel.markOnlineRevealDone() },
                elevation = CardDefaults.cardElevation(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (!isRevealed) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = "Unrevealed", tint = Color(0xFFFFBF00), modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("اضغط هنا لكشف دورك بحذر! 🤫", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("أبقِ الشاشة بعيدة عن عيون المتطفلين", color = Color.White.copy(alpha = 0.4f), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    } else {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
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
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "أنت داخل السالفة كشريك!",
                                    color = Color(0xFF4CAF50),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "الكلمة السرية تظهر نصفها فقط لحمايتك:",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = viewModel.getHalfObscuredWord(currentRoom.secretWord),
                                    color = Color(0xFFFFBF00),
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                Text(
                                    text = "⚠️ الكلمة مغطاة جزئياً! خمن الحروف المتبقية بحذر لئلا تكشف نفسك للي برا السالفة.",
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { viewModel.markOnlineRevealDone() },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRevealed) Color(0xFFFFBF00) else Color.White.copy(alpha = 0.1f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (isRevealed) "أنا جاهز للانتقال للأسئلة! ⚔️" else "اكشف أولاً للتأكيد...",
                color = if (isRevealed) Color(0xFF140D2B) else Color.White.copy(alpha = 0.5f),
                fontWeight = FontWeight.Bold
            )
        }
    }
}


// ==================== ONLINE SELECT TARGETS SCREEN ====================
@Composable
fun OnlineSelectTargetsScreen(viewModel: GameViewModel) {
    val room by viewModel.onlineRoomState.collectAsState()
    val myId by viewModel.myOnlinePlayerId.collectAsState()

    val currentRoom = room ?: return
    val isPhase1 = currentRoom.status == "ONLINE_SELECT_TARGETS"
    val myPlayerObj = currentRoom.players.firstOrNull { it.id == myId } ?: return

    var selectedPlayerId by remember { mutableStateOf<String?>(null) }

    // Logic: filter out ourselves AND if Phase 2: filter out the target we asked in Phase 1!
    val alreadyAskedId = if (!isPhase1) myPlayerObj.targetIdPhase1 else null
    val eligiblePlayers = currentRoom.players.filter {
        it.id != myId && (alreadyAskedId == null || it.id != alreadyAskedId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isPhase1) "الجولة الأولى: تحديد الأهداف 🎯" else "الجولة الثانية: تحديد أهداف جديدة 🎯",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "كل شخص يختار لاعباً مختلفاً ليسأله. يمنع سؤال نفس الشخص مرتين بمسار اللعبة!",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            if (myPlayerObj.isReady) {
                // Done selecting, show loading state
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(180.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFFFFBF00))
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "تم إرسال خيارك للسيفر! ✓",
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "بانتظار بقية اللاعبين لاختيار هدفهم لبدء جولات الأسئلة...",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Display options
                Text(
                    text = "اختر من تريد أن توجه له سؤالك 👇:",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.End).padding(bottom = 10.dp)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(eligiblePlayers) { target ->
                        val isSelected = selectedPlayerId == target.id
                        Card(
                            onClick = { selectedPlayerId = target.id },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFF5E2CAF) else Color.White.copy(alpha = 0.05f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Color(0xFFFFBF00) else Color.White.copy(alpha = 0.1f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = "Selected", tint = Color(0xFFFFBF00))
                                } else {
                                    Spacer(modifier = Modifier.width(20.dp))
                                }
                                Text(
                                    text = target.name,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!myPlayerObj.isReady) {
            Button(
                onClick = {
                    selectedPlayerId?.let { viewModel.submitOnlineTargetSelection(it) }
                },
                enabled = selectedPlayerId != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFBF00),
                    disabledContainerColor = Color.White.copy(alpha = 0.1f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("تأكيد وإرسال الهدف 🎯", color = Color(0xFF140D2B), fontWeight = FontWeight.Bold)
            }
        } else {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}


// ==================== ONLINE QUESTION ROUND SCREEN ====================
@Composable
fun OnlineQuestionRoundScreen(viewModel: GameViewModel) {
    val context = LocalContext.current
    val room by viewModel.onlineRoomState.collectAsState()
    val myId by viewModel.myOnlinePlayerId.collectAsState()
    val chatText by viewModel.onlineChatText.collectAsState()
    val isRecordingVoice by viewModel.isRecordingVoice.collectAsState()

    val currentRoom = room ?: return
    val turnIdx = currentRoom.currentTurnIndex
    val activeTurn = currentRoom.turnsList.getOrNull(turnIdx)

    // Handling transition to Results / Guessing:
    val isResultGuessMode = currentRoom.status == "ONLINE_RESULT_GUESS"

    val recordPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                viewModel.startOnlineVoiceRecording(context)
            }
        }
    )

    if (isResultGuessMode) {
        // Render guessing interface for the outsider player
        val myPlayerObj = currentRoom.players.firstOrNull { it.id == myId } ?: return
        val isImpostor = myPlayerObj.role == "OUTSIDE"

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "🚨 كُشف بَرَّا السَّالْفَة!",
                    color = Color(0xFFFF5252),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "تم اتهام اللاعب المصاب بنجاح! الآن حانت فرصة الغشاش لتخمين الكلمة السرية والربح بالتمويه!",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
                )

                if (isImpostor) {
                    Text(
                        text = "اختر الكلمة التي تعتقد أنها السالفة بدقة 👇:",
                        color = Color(0xFFFFBF00),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(currentRoom.relatedWords) { word ->
                            Card(
                                onClick = { viewModel.submitOnlineGuessWord(word) },
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                                border = BorderStroke(1.dp, Color(0xFFFFBF00)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(word, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = Color(0xFFFFBF00))
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "الغشاش يخمن الكلمة حالياً...",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "إذا خمن الكلمة السرية بشكل صحيح فسوف ينتصر. خلاف ذلك ينتصر فريق الشركاء!",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
        return
    }

    if (activeTurn == null) return

    val askerObj = currentRoom.players.firstOrNull { it.id == activeTurn.askerId }
    val targetObj = currentRoom.players.firstOrNull { it.id == activeTurn.targetId }

    if (askerObj == null || targetObj == null) return

    val iamAsker = activeTurn.askerId == myId
    val iamTarget = activeTurn.targetId == myId
    val isHost = currentRoom.hostId == myId

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Turn indicator header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "جولة ${activeTurn.phase} • سؤال ${turnIdx + 1} من ${currentRoom.turnsList.size}",
                color = Color(0xFFFFBF00),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(targetObj.name, color = Color(0xFFFF2E93), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(" ➔ ", color = Color.White.copy(alpha = 0.5f), fontSize = 14.sp)
                Text(askerObj.name, color = Color(0xFF42A5F5), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Large Banner card explaining what is happening
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (iamAsker) {
                    Text("🗣️ دورك للسؤال!", color = Color(0xFF42A5F5), fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text("وجه سؤالاً ذكياً لـ (${targetObj.name}) لتكتشف دَوْره دون أن تعطي تلميحاً للي برا السالفة!", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                } else if (iamTarget) {
                    Text("🛡️ دورك للإجابة!", color = Color(0xFFFF2E93), fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text("(${askerObj.name}) يوجه لك سؤالاً الآن! أجب بذكاء وتمثيل ملموس كيلا تكشف دَوْرك!", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                } else {
                    Text("👀 أنت متفرج الآن", color = Color.White.copy(alpha = 0.5f), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("تابع السجال والحوار الدائر بين اللاعبين لكشف بَرَّا السَّالْفَة!", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- Active Communication View Mode Panels ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                .padding(10.dp)
        ) {
            when (currentRoom.communicationMode) {
                "TEXT" -> {
                    // Chat messages rendering
                    Column(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            reverseLayout = true
                        ) {
                            items(activeTurn.textMessages.reversed()) { msg ->
                                val isMe = msg.senderId == myId
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isMe) Arrangement.Start else Arrangement.End
                                ) {
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isMe) Color(0xFF5E2CAF) else Color.White.copy(alpha = 0.08f)
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(msg.senderName, fontSize = 10.sp, color = Color(0xFFFFBF00), fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(msg.text, fontSize = 14.sp, color = Color.White, textAlign = TextAlign.Right)
                                        }
                                    }
                                }
                            }
                        }

                        // Message controls inside turn
                        val mySentCount = activeTurn.textMessages.count { it.senderId == myId }
                        val canSendText = (iamAsker || iamTarget) && mySentCount < 2

                        if (canSendText) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewModel.sendOnlineTextMessage(chatText) },
                                    modifier = Modifier.background(Color(0xFFFFBF00), CircleShape)
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color(0xFF140D2B))
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                TextField(
                                    value = chatText,
                                    onValueChange = { viewModel.updateOnlineChatText(it) },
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
                                            text = "رسالتك (المتبقي: ${2 - mySentCount})...",
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.4f),
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = {
                                        viewModel.sendOnlineTextMessage(chatText)
                                    })
                                )
                            }
                        } else {
                            Text(
                                text = if (iamAsker || iamTarget) "⚠️ استهلكت حد الكتابة الأقصى (رسالتين)" else "بانتظار سجال السائل والمجيب...",
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                "VOICE" -> {
                    // Voice playback snippets and animations
                    val coroutineScope = rememberCoroutineScope()

                    // Auto play newly arrived voice snippets
                    LaunchedEffect(activeTurn.voiceSnippets) {
                        val latest = activeTurn.voiceSnippets.lastOrNull()
                        if (latest != null && latest.senderId != myId) {
                            viewModel.triggerLocalVoicePlaybackIfNew(context, latest)
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Soundwave glow visualizer
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            val infiniteTransition = rememberInfiniteTransition()
                            val glowScale by infiniteTransition.animateFloat(
                                initialValue = 0.85f,
                                targetValue = 1.15f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1000, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                )
                            )

                            Box(
                                modifier = Modifier
                                    .scale(if (isRecordingVoice) glowScale else 1.0f)
                                    .background(
                                        if (isRecordingVoice) Color(0xFFFF5252).copy(alpha = 0.2f)
                                        else Color(0xFF5E2CAF).copy(alpha = 0.15f),
                                        CircleShape
                                    )
                                    .size(150.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isRecordingVoice) "🎙️ يسجل..." else "🎙️ فويس شات",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }

                        // List of recorded snippets
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .padding(vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(activeTurn.voiceSnippets) { snippet ->
                                Card(
                                    onClick = { viewModel.playTurnAudio(context, snippet.audioBase64) },
                                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                                    border = BorderStroke(1.dp, Color(0xFF5E2CAF)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color(0xFFFFBF00))
                                        Text(
                                            text = "صوت من: ${snippet.senderName} 🔊 (اضغط للاستماع)",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Recording controllers
                        val canRecord = iamAsker || iamTarget
                        if (canRecord) {
                            Button(
                                onClick = {
                                    // Handle permissions on click
                                    val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                    if (hasMic) {
                                        if (isRecordingVoice) {
                                            viewModel.stopAndSendOnlineVoiceRecording(context)
                                        } else {
                                            viewModel.startOnlineVoiceRecording(context)
                                        }
                                    } else {
                                        recordPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isRecordingVoice) Color(0xFFFF5252) else Color(0xFF5E2CAF)
                                ),
                                modifier = Modifier.fillMaxWidth().height(48.dp).padding(top = 4.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (isRecordingVoice) "🛑 اضغط هنا لإرسال التسجيل" else "🎤 اضغط للبدء بتسجيل صوتك",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Text(
                                "الميكروفون مفعل حصرياً للسائل والمجيب الآن 🔒",
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                else -> {
                    // FREE Mode: Dynamic timer
                    var timeLeft by remember { mutableStateOf(45) }
                    LaunchedEffect(timeLeft, turnIdx) {
                        // Reset timer on turn index change!
                        if (timeLeft > 0) {
                            delay(1000)
                            timeLeft -= 1
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "⏱️ مؤشر الحوار المتبقي",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "$timeLeft",
                            color = if (timeLeft <= 10) Color(0xFFFF5252) else Color(0xFFFFBF00),
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "تحدثوا بحرية خارج التطبيق أو باللقاء المباشر!",
                            color = Color.White,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Navigation Footer Button / Back control
        Button(
            onClick = { viewModel.advanceOnlineTurn() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFBF00)),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("next_online_turn_btn"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "تم، الانتقال للتالي ➡️",
                color = Color(0xFF140D2B),
                fontWeight = FontWeight.Bold
            )
        }
    }
}


// ==================== ONLINE VOTING SCREEN ====================
@Composable
fun OnlineVotingScreen(viewModel: GameViewModel) {
    val room by viewModel.onlineRoomState.collectAsState()
    val myId by viewModel.myOnlinePlayerId.collectAsState()

    val currentRoom = room ?: return
    val myPlayerObj = currentRoom.players.firstOrNull { it.id == myId } ?: return

    var selectedSuspectId by remember { mutableStateOf<String?>(null) }
    val candidates = currentRoom.players.filter { it.id != myId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "🗳️ التصويت الجماعي أونلاين",
                color = Color(0xFFFFBF00),
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "صوّت بحرص الآن على اللاعب الذي تشك تماماً أنه بَرَّا السَّالْفَة!",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
            )

            if (myPlayerObj.hasVoted) {
                // Done voting view
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(180.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFFFFBF00))
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "تم تسجيل تصويتك بنجاح! 🗳️",
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "بانتظار بقية الشركاء لإتمام تصويتهم تمهيداً لكشف الحقيقة...",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            } else {
                Text(
                    text = "اختر من تظن أنه الغشاش:",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.End).padding(bottom = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 350.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(candidates) { candidate ->
                        val isSelected = selectedSuspectId == candidate.id
                        Card(
                            onClick = { selectedSuspectId = candidate.id },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFF5E2CAF) else Color.White.copy(alpha = 0.05f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Color(0xFFFFBF00) else Color.White.copy(alpha = 0.1f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = "Active", tint = Color(0xFFFFBF00))
                                } else {
                                    Spacer(modifier = Modifier.width(20.dp))
                                }

                                Text(
                                    candidate.name,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!myPlayerObj.hasVoted) {
            Button(
                onClick = {
                    selectedSuspectId?.let { viewModel.submitOnlineVote(it) }
                },
                enabled = selectedSuspectId != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFBF00),
                    disabledContainerColor = Color.White.copy(alpha = 0.1f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("إرسال صوتي النهائي 🗳️", color = Color(0xFF140D2B), fontWeight = FontWeight.Bold)
            }
        } else {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}


// ==================== ONLINE RESULT SCREEN ====================
@Composable
fun OnlineResultScreen(viewModel: GameViewModel) {
    val room by viewModel.onlineRoomState.collectAsState()
    val myId by viewModel.myOnlinePlayerId.collectAsState()

    val currentRoom = room ?: return
    val isHost = currentRoom.hostId == myId

    val outsiderPlayer = currentRoom.players.firstOrNull { it.role == "OUTSIDE" }
    val winnersList = currentRoom.winnerSide

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "🏁 نهاية اللعبة أونلاين!",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Big Celebration Emoji
            Text(
                text = if (winnersList == "OUTSIDER") "👑🏆" else "👥🏆",
                fontSize = 72.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Winner Banner
            Text(
                text = if (winnersList == "OUTSIDER") "بَرَّا السَّالْفَة انتصر!" else "شركاء السالفة انتصروا!",
                color = if (winnersList == "OUTSIDER") Color(0xFFFFBF00) else Color(0xFF4CAF50),
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Reveal the Roles Box
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "الكلمة السرية الأصلية كانت:",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                    Text(
                        text = currentRoom.secretWord,
                        color = Color(0xFFFFBF00),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (outsiderPlayer != null) {
                        Text(
                            text = "بَرَّا السَّالْفَة كان البطل:",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                        Text(
                            text = "🕵️‍♂️ ${outsiderPlayer.name}",
                            color = Color(0xFFFF5252),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // CTAs
        Column(modifier = Modifier.fillMaxWidth()) {
            if (isHost) {
                Button(
                    onClick = { viewModel.startOnlineGame() }, // restarts the room immediately using same player base!
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFBF00)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("العب مرة أخرى مع نفس الفريق 🔄", color = Color(0xFF140D2B), fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            Button(
                onClick = { viewModel.leaveRoom() },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("المغادرة والعودة للرئيسية 🚪", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
