package org.example.mykmpapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import mykmpapp2025.composeapp.generated.resources.Res
import mykmpapp2025.composeapp.generated.resources.bns_bg
import org.jetbrains.compose.resources.painterResource
import kotlinx.coroutines.launch
import org.example.mykmpapp.data.agent.CustomerServicePrompts
import org.example.mykmpapp.data.agent.InquiryType
import org.example.mykmpapp.data.ai.AIModel
import org.example.mykmpapp.data.model.Message
import org.example.mykmpapp.data.model.User
import org.example.mykmpapp.getPlatform
import org.example.mykmpapp.ui.components.ChatInput
import org.example.mykmpapp.ui.components.MessageBubble
import org.example.mykmpapp.ui.components.SidebarMenu
import org.example.mykmpapp.ui.components.TasksSidebar
import org.example.mykmpapp.ui.screens.SettingsScreen
import org.example.mykmpapp.ui.components.SuggestedPrompts
import org.example.mykmpapp.ui.theme.GreenPrimary
import org.example.mykmpapp.ui.theme.White
import org.example.mykmpapp.viewmodel.ChatViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val conversation by viewModel.conversationState.collectAsState()
    val inputText = viewModel.inputText
    val isAiTyping by viewModel.isAiTyping.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val chatHistory by viewModel.chatHistory.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val suggestedPrompts = listOf(
        "What is Kotlin Multiplatform?",
        "Explain the benefits of KMP",
        "How does KMP work?",
        "What are some popular KMP libraries?",
        "Show me a KMP code example"
    )

    var showSettings by remember { mutableStateOf(false) }
    var showComplaints by remember { mutableStateOf(false) }
    var showComplaintList by remember { mutableStateOf(false) }
    var showTasks by remember { mutableStateOf(false) }
    var showEditTitleDialog by remember { mutableStateOf(false) }
    var editedTitle by remember { mutableStateOf("") }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color(0xFF2A2A2A)
            ) {
                SidebarMenu(
                    chatHistory = chatHistory,
                    onHistoryItemClick = {
                        viewModel.loadConversation(it)
                        scope.launch {
                            drawerState.close()
                        }
                    },
                    onSignOut = {
                        onLogout()
                        scope.launch {
                            drawerState.close()
                        }
                    },
                    onDeleteConversation = { conversation ->
                        viewModel.deleteConversation(conversation)
                        scope.launch {
                            drawerState.close()
                        }
                    },
                    onOpenComplaints = {
                        showComplaints = true
                        scope.launch { drawerState.close() }
                    },
                    onOpenTasks = {
                        showTasks = true
                        scope.launch { drawerState.close() }
                    },
                    onOpenSettings = {
                        showSettings = true
                        scope.launch { drawerState.close() }
                    },
                    onNewChat = {
                        viewModel.startNewConversation()
                        scope.launch {
                            drawerState.close()
                        }
                    },
                    viewModel = viewModel
                )
            }
        }
    ) {
        // Navigation routing
        when {
            showTasks -> {
                TasksSidebar(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
                return@ModalNavigationDrawer
            }
            showSettings -> {
                SettingsScreen(viewModel = viewModel, onBack = { showSettings = false })
                return@ModalNavigationDrawer
            }
            showComplaintList -> {
                ComplaintScreenWrapper(
                    showList = true,
                    onNavigateBack = { showComplaintList = false },
                    onOpenSettings = {
                        showComplaintList = false
                        showSettings = true
                    },
                    onViewComplaints = { },
                    onBackToSubmission = {
                        showComplaintList = false
                        showComplaints = true
                    },
                    modifier = Modifier.fillMaxSize()
                )
                return@ModalNavigationDrawer
            }
            showComplaints -> {
                ComplaintScreenWrapper(
                    showList = false,
                    onNavigateBack = { showComplaints = false },
                    onOpenSettings = {
                        showComplaints = false
                        showSettings = true
                    },
                    onViewComplaints = {
                        showComplaints = false
                        showComplaintList = true
                    },
                    onBackToSubmission = { },
                    modifier = Modifier.fillMaxSize()
                )
                return@ModalNavigationDrawer
            }
        }

        Scaffold(
            modifier = modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text(conversation.title) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        // Edit title button
                        IconButton(onClick = {
                            editedTitle = conversation.title
                            showEditTitleDialog = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Title")
                        }

                        // New chat button
                        IconButton(onClick = { viewModel.startNewConversation() }) {
                            Icon(Icons.Default.Add, contentDescription = "New Chat")
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                val listState = rememberLazyListState()

                LaunchedEffect(conversation.messages.size) {
                    if (conversation.messages.isNotEmpty()) {
                        listState.animateScrollToItem(conversation.messages.size - 1)
                    }
                }

                Box(
                    modifier = Modifier.weight(1f)
                ) {
                    // Background Image
                    Image(
                        painter = painterResource(Res.drawable.bns_bg),
                        contentDescription = "Background",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Content
                    if (conversation.messages.isEmpty()) {
                        // Show welcome menu for customer service
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
                        ) {
                            // Welcome Header
                            Text(
                                text = "Welcome to AbangCS! I'm here to help you with:",
                                style = MaterialTheme.typography.headlineSmall,
                                color = White,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Menu Buttons
                            InquiryMenuButton(
                                text = "Order status and tracking",
                                onClick = { viewModel.startInquiry(InquiryType.ORDER_STATUS) }
                            )

                            InquiryMenuButton(
                                text = "Returns",
                                onClick = { viewModel.startInquiry(InquiryType.RETURNS) }
                            )

//                            InquiryMenuButton(
//                                text = "Refunds",
//                                onClick = { viewModel.startInquiry(InquiryType.REFUNDS) }
//                            )

                            InquiryMenuButton(
                                text = "Shipping address updates",
                                onClick = { viewModel.startInquiry(InquiryType.ADDRESS_UPDATE) }
                            )

                            InquiryMenuButton(
                                text = "Others",
                                onClick = { viewModel.startInquiry(InquiryType.GENERAL) }
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = listState
                        ) {
                            items(
                                items = conversation.messages,
                                key = { it.id }
                            ) { message ->
                                MessageBubble(
                                    message = message,
                                    user = getUserForMessage(message),
                                    onCopyMessage = { content ->
                                        getPlatform().copyToClipboard(content)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                message = "Message copied to clipboard",
                                                withDismissAction = true
                                            )
                                        }
                                    },
                                    onSpeakMessage = { content ->
                                        getPlatform().speakText(content)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                message = "Speaking message...",
                                                withDismissAction = true
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // Show error message if there is one
                errorMessage?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                    
                    TextButton(
                        onClick = { viewModel.clearError() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text("Dismiss", color = White)
                    }
                }

                Divider()

                // SuggestedPrompts - Hidden per user request
                /*
                SuggestedPrompts(
                    prompts = viewModel.suggestedPrompts.collectAsState().value,
                    onPromptClick = { viewModel.sendMessage(it) },
                    modifier = Modifier.fillMaxWidth()
                )
                */

                ChatInput(
                    value = inputText,
                    onValueChange = viewModel::updateInputText,
                    onSendClick = viewModel::sendMessage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                )
            }
        }
    }

    // Edit Title Dialog
    if (showEditTitleDialog) {
        AlertDialog(
            onDismissRequest = { showEditTitleDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Edit Chat Title", color = GreenPrimary) },
            text = {
                OutlinedTextField(
                    value = editedTitle,
                    onValueChange = { newValue ->
                        if (newValue.length <= 50) {
                            editedTitle = newValue
                        }
                    },
                    label = { Text("Chat Title", color = GreenPrimary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    supportingText = {
                        Text(
                            text = "${editedTitle.length}/50 characters",
                            color = if (editedTitle.length > 45) {
                                Color.Red
                            } else {
                                GreenPrimary
                            }
                        )
                    },
                    isError = editedTitle.length > 50,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = GreenPrimary,
                        unfocusedTextColor = GreenPrimary,
                        focusedBorderColor = GreenPrimary,
                        unfocusedBorderColor = GreenPrimary.copy(alpha = 0.7f),
                        cursorColor = GreenPrimary,
                        focusedLabelColor = GreenPrimary,
                        unfocusedLabelColor = GreenPrimary
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editedTitle.isNotBlank() && editedTitle.length <= 50) {
                            viewModel.updateChatTitle(editedTitle)
                            showEditTitleDialog = false
                        }
                    },
                    enabled = editedTitle.isNotBlank() && editedTitle.length <= 50
                ) {
                    Text("Save", color = GreenPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditTitleDialog = false }) {
                    Text("Cancel", color = GreenPrimary)
                }
            }
        )
    }
}

@Composable
private fun getUserForMessage(message: Message): User {
    return when {
        message.isFromUser -> User.CURRENT_USER
        message.authorId == "system" -> User.SYSTEM
        else -> User.AI_ASSISTANT
    }
}

@Composable
private fun InquiryMenuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF0B2B26),
            contentColor = Color(0xFFFFFFFF)
        ),
        border = BorderStroke(
            width = 1.dp,       // Adjust thickness as needed
            color = Color.White // Sets the outline color to White
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}
