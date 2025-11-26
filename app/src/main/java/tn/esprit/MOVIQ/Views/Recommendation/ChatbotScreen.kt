package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import tn.esprit.MOVIQ.Models.ChatMessage
import tn.esprit.MOVIQ.ModelViews.Recommendation.RecommendationViewModel
import tn.esprit.MOVIQ.Views.shared.AnimatedBackground
import tn.esprit.MOVIQ.utils.VoiceManager
import androidx.compose.runtime.DisposableEffect

@Composable
fun ChatbotScreen(
    navController: NavController,
    viewModel: RecommendationViewModel
) {
    val context = LocalContext.current
    val voiceManager = remember { VoiceManager(context) }
    var messageText by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var autoPlayVoice by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()
    
    // Permission launcher for microphone
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            voiceManager.startRecording { text ->
                messageText = text
            }
        } else {
            voiceManager.errorMessage = "Microphone permission is required for voice input"
        }
    }
    
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
            // Auto-play voice for bot responses
            if (autoPlayVoice) {
                val lastMessage = messages.last()
                if (!lastMessage.isFromUser && !voiceManager.isSpeaking) {
                    voiceManager.speak(lastMessage.content)
                }
            }
        }
    }
    
    // Cleanup on dispose
    DisposableEffect(Unit) {
        onDispose {
            voiceManager.cleanup()
        }
    }
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Animated background
        AnimatedBackground()
        
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            ChatbotHeader(navController)
            
            // Messages
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages) { message ->
                    ChatMessageBubble(message)
                }
            }
            
            // Input
            ChatInput(
                messageText = messageText,
                onMessageChange = { messageText = it },
                onSendMessage = {
                    if (messageText.isNotBlank()) {
                        messages = messages + ChatMessage(
                            content = messageText,
                            isFromUser = true,
                            timestamp = System.currentTimeMillis()
                        )
                        messageText = ""
                        
                        // Simulate bot response
                        messages = messages + ChatMessage(
                            content = "Merci pour votre message! Je suis en train de traiter votre demande...",
                            isFromUser = false,
                            timestamp = System.currentTimeMillis()
                        )
                    }
                },
                voiceManager = voiceManager,
                autoPlayVoice = autoPlayVoice,
                onAutoPlayVoiceChange = { autoPlayVoice = it },
                permissionLauncher = permissionLauncher
            )
        }
    }
}

@Composable
private fun ChatbotHeader(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        
        Column {
            Text(
                text = "Assistant IA",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Conseils personnalisés",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun ChatMessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (message.isFromUser) 16.dp else 4.dp,
                        bottomEnd = if (message.isFromUser) 4.dp else 16.dp
                    )
                )
                .background(
                    if (message.isFromUser)
                        Color(0xFF6B4CE5)
                    else
                        Color.White.copy(alpha = 0.1f)
                )
                .padding(12.dp)
        ) {
            Text(
                text = message.content,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }
    }
}

@Composable
private fun ChatInput(
    messageText: String,
    onMessageChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    voiceManager: VoiceManager,
    autoPlayVoice: Boolean,
    onAutoPlayVoiceChange: (Boolean) -> Unit,
    permissionLauncher: androidx.activity.result.ActivityResultLauncher<String>
) {
    val context = LocalContext.current
    Column {
        // Voice recording indicator with audio level
        if (voiceManager.isRecording) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF6B4CE5).copy(alpha = 0.8f))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (voiceManager.recognizedText.isNotEmpty()) 
                                voiceManager.recognizedText else "Listening...",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                    
                    // Audio level indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Audio level bars
                        repeat(5) { index ->
                            val barHeight = (8 + index * 4) * voiceManager.audioLevel.coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(barHeight.dp.coerceAtLeast(2.dp))
                                    .background(
                                        color = if (voiceManager.audioLevel > index * 0.2f) 
                                            Color.Green else Color.White.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(2.dp)
                                    )
                                    .padding(horizontal = 1.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (voiceManager.audioLevel < 0.1f) 
                                "Parlez plus fort" else "Microphone actif",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Microphone button
            IconButton(
                onClick = {
                    if (voiceManager.isRecording) {
                        voiceManager.stopRecording()
                    } else {
                        // Check and request permission before starting recording
                        val permission = android.content.pm.PackageManager.PERMISSION_GRANTED
                        val hasPermission = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.M ||
                            context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == permission
                        
                        if (hasPermission) {
                            voiceManager.startRecording { text ->
                                onMessageChange(text)
                            }
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                },
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (voiceManager.isRecording) 
                            Color(0xFFE50914) else Color(0xFF6B4CE5).copy(alpha = 0.5f)
                    )
            ) {
                Icon(
                    imageVector = if (voiceManager.isRecording) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = if (voiceManager.isRecording) "Stop" else "Record",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            TextField(
                value = messageText,
                onValueChange = onMessageChange,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.1f)),
                placeholder = {
                    Text(
                        text = "Votre message...",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 14.sp
                    )
                },
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White,
                    cursorColor = Color(0xFF6B4CE5),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSendMessage() }),
                singleLine = true
            )
            
            // Voice toggle button
            IconButton(
                onClick = {
                    onAutoPlayVoiceChange(!autoPlayVoice)
                    if (!autoPlayVoice) {
                        voiceManager.stopSpeaking()
                    }
                },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (autoPlayVoice) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    contentDescription = if (autoPlayVoice) "Voice On" else "Voice Off",
                    tint = if (autoPlayVoice) Color(0xFF6B4CE5) else Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            IconButton(
                onClick = onSendMessage,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF6B4CE5))
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
