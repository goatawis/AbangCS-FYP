package org.example.mykmpapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.example.mykmpapp.data.model.Conversation
import org.example.mykmpapp.data.model.PersonaType
import org.example.mykmpapp.ui.theme.GreenPrimary
import org.example.mykmpapp.viewmodel.ChatViewModel

@Composable
fun SidebarMenu(
    chatHistory: List<Conversation>,
    onHistoryItemClick: (Conversation) -> Unit,
    onSignOut: () -> Unit,
    onDeleteConversation: (Conversation) -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenComplaints: () -> Unit = {},
    onOpenTasks: () -> Unit = {},
    onNewChat: () -> Unit = {},
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    var conversationToDelete by remember { mutableStateOf<Conversation?>(null) }
    val darkGrey = Color(0xFF2A2A2A)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(darkGrey)
    ) {
        // Header with New Chat button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Chat History",
                style = MaterialTheme.typography.titleMedium,
                color = GreenPrimary
            )

            IconButton(
                onClick = onNewChat,
                modifier = Modifier.padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New Chat",
                    tint = GreenPrimary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(chatHistory) { conversation ->
                Row(
                    modifier = Modifier
                        .fillParentMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Persona icon
                    val personaIcon = when (conversation.personaType) {
                        PersonaType.BUSINESS_ANALYST -> Icons.Default.BusinessCenter
                        PersonaType.PRICING_STRATEGIST -> Icons.Default.AttachMoney
                        PersonaType.NONE, null -> Icons.Default.Chat
                    }

                    Icon(
                        imageVector = personaIcon,
                        contentDescription = conversation.personaType?.displayName ?: "Chat",
                        tint = GreenPrimary,
                        modifier = Modifier.padding(end = 8.dp)
                    )

                    Text(
                        text = conversation.title,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onHistoryItemClick(conversation) },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = GreenPrimary
                    )

                    IconButton(
                        onClick = { conversationToDelete = conversation },
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete conversation",
                            tint = GreenPrimary
                        )
                    }
                }
            }
        }

        // Tasks
        Divider()
        TextButton(
            onClick = onOpenTasks,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Tasks",
                    tint = GreenPrimary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Tasks",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GreenPrimary
                )
            }
        }

        // Customer Complaints
        Divider()
        TextButton(
            onClick = onOpenComplaints,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Assignment,
                    contentDescription = "Customer Complaints",
                    tint = GreenPrimary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Customer Complaints",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GreenPrimary
                )
            }
        }

        // Settings
        TextButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = GreenPrimary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GreenPrimary
                )
            }
        }
        
        // Sign Out Section
        Divider()
        TextButton(
            onClick = onSignOut,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = "Sign Out",
                    tint = Color.Red
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Sign Out",
                    color = Color.Red,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
    
    // Delete confirmation dialog
    conversationToDelete?.let { conversation ->
        AlertDialog(
            onDismissRequest = { conversationToDelete = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Delete Conversation", color = GreenPrimary) },
            text = {
                Text(
                    "Are you sure you want to delete \"${conversation.title}\"? This action cannot be undone.",
                    color = GreenPrimary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteConversation(conversation)
                        conversationToDelete = null
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { conversationToDelete = null }
                ) {
                    Text("Cancel", color = GreenPrimary)
                }
            }
        )
    }
}
