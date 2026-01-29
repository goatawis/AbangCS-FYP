package org.example.mykmpapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.mykmpapp.data.model.Message
import org.example.mykmpapp.data.model.User
import org.example.mykmpapp.ui.theme.White
import kotlin.math.floor

/**
 * Displays a message bubble in the chat interface.
 * 
 * This composable renders a complete message item including:
 * - User avatar (positioned based on message sender)
 * - Username (for messages not from the current user)
 * - Message content in a styled bubble
 * 
 * The appearance changes based on whether the message is from the current user,
 * is an error message, or is a typing indicator. Messages from the current user
 * are aligned to the right, while messages from others are aligned to the left.
 * 
 * @param message The [Message] object containing the content and metadata to display.
 * @param user The [User] who sent the message.
 * @param modifier Optional [Modifier] for this composable.
 */
@Composable
fun MessageBubble(
    message: Message,
    user: User,
    onCopyMessage: (String) -> Unit = {},
    onSpeakMessage: (String) -> Unit = {},
    onViewFullReport: (String) -> Unit = {},
    onShareReport: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isFromCurrentUser = message.isFromUser

    // Different layout for AI messages vs user messages
    if (!isFromCurrentUser && !message.isTyping && !message.isError) {
        // AI Assistant messages - full width layout
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            // Report indicator or username
            if (message.isReport) {
                // Special badge for report messages
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Assessment,
                        contentDescription = "AI Report",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "AI Report",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // Username for AI Assistant
                Text(
                    text = user.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = White,
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
                )
            }
            
            // AI message content spanning full width with Markdown support or shimmer during regeneration
            if (message.content == "Regenerating…") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    ShimmerPlaceholder(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    )
                    Text(
                        text = "Regenerating...",
                        style = MaterialTheme.typography.bodySmall,
                        color = White.copy(alpha = 0.7f),
                        modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                    )
                }
            } else {
                MarkdownText(
                    text = message.content,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    color = White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                )
            }
            
            // Action buttons for AI responses
            if (message.isReport) {
                // Special action buttons for report messages
                ReportMessageActionButtons(
                    message = message,
                    onCopyMessage = onCopyMessage,
                    onViewFullReport = onViewFullReport,
                    onShareReport = onShareReport,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            } else {
                // Standard action buttons for regular AI messages
                MessageActionButtons(
                    message = message,
                    onCopyMessage = onCopyMessage,
                    onSpeakMessage = onSpeakMessage,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    } else {
        // User messages, typing indicators, and error messages - original bubble layout
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // For messages from others, show avatar on the left
            if (!isFromCurrentUser) {
                // Removed UserAvatar and Spacer
            } else {
                // Push message to the right for current user
                Spacer(modifier = Modifier.weight(1f))
            }

            // Message content
            if (isFromCurrentUser) {
                // User messages - use a Column to ensure proper right alignment
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    // Show attachment if present
                    message.attachment?.let { attachment ->
                        AttachmentBubble(attachment = attachment)
                    }
                    
                    // Show message content if present
                    if (message.content.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 4.dp,
                                bottomStart = 16.dp,
                                bottomEnd = 16.dp
                            ),
                            color = Color(0xFF0B2B26),
                            modifier = Modifier
                                .widthIn(min = 48.dp, max = 280.dp)
                                .padding(top = if (message.attachment != null) 4.dp else 0.dp)
                        ) {
                            Text(
                                text = message.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = White,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            } else {
                // Non-user messages (typing/error) - use Column with weight system
                Column(
                    modifier = Modifier.weight(0.85f, fill = false)
                ) {
                    // Username for messages from others (typing/error)
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = White,
                        modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
                    )

                    if (message.isTyping) {
                        // Typing indicator
                        TypingIndicator(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                        )
                    } else if (message.isError) {
                        // Error messages get a bubble with error styling
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 4.dp,
                                topEnd = 16.dp,
                                bottomStart = 16.dp,
                                bottomEnd = 16.dp
                            ),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = message.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = White,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }

            // For non-user messages, add spacer to push content left
            if (!isFromCurrentUser) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

/**
 * Displays a user avatar as a circular badge with the user's initial.
 * 
 * This composable creates a simple avatar representation using the user's profile color
 * as the background and the first letter of their name as the content. It's designed
 * to be used within message bubbles to identify the sender.
 * 
 * @param user The [User] whose avatar should be displayed.
 * @param modifier Optional [Modifier] for this composable.
 */
@Composable
fun UserAvatar(
    user: User,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(user.profileColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = user.name.first().toString(),
            color = Color.White,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

/**
 * Displays an animated typing indicator with three pulsing dots.
 * 
 * This composable creates an animation that shows the AI is "thinking" or generating a response.
 * It consists of three dots that pulse in sequence, creating a wave-like animation effect.
 * Each dot animates its alpha value from 0.2 to 1.0 and back, with staggered timing to
 * create the wave effect.
 * 
 * @param modifier Optional [Modifier] for this composable.
 */
@Composable
fun TypingIndicator(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")

    val dot1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1"
    )

    val dot2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2"
    )

    val dot3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot3"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Dot(alpha = dot1Alpha)
        Spacer(modifier = Modifier.width(4.dp))
        Dot(alpha = dot2Alpha)
        Spacer(modifier = Modifier.width(4.dp))
        Dot(alpha = dot3Alpha)
    }
}

/**
 * A private composable that renders a single dot for the typing indicator.
 * 
 * This composable creates a small circular dot with variable opacity used in the
 * typing indicator animation. The dot's alpha value is controlled by the animation
 * in the parent TypingIndicator composable.
 * 
 * @param alpha The opacity value for the dot, ranging from 0.0 to 1.0.
 */
@Composable
private fun Dot(alpha: Float) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = alpha))
    )
}

/**
 * Renders text with basic Markdown formatting support.
 * 
 * This composable parses and renders basic Markdown syntax including:
 * - **Bold text** using **text**
 * - *Italic text* using *text*
 * - `Inline code` using `code`
 * - Code blocks using ```code```
 * 
 * @param text The Markdown text to render.
 * @param style The base text style to apply.
 * @param color The text color.
 * @param modifier Optional [Modifier] for this composable.
 */
@Composable
fun MarkdownText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    color: Color = White,
    modifier: Modifier = Modifier
) {
    val annotatedString = buildAnnotatedString {
        var currentIndex = 0
        val content = text
        
        while (currentIndex < content.length) {
            when {
                // Code blocks (```code```)
                content.startsWith("```", currentIndex) -> {
                    val endIndex = content.indexOf("```", currentIndex + 3)
                    if (endIndex != -1) {
                        val codeText = content.substring(currentIndex + 3, endIndex)
                        withStyle(
                            style = SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                background = Color.Gray.copy(alpha = 0.1f),
                                fontSize = style.fontSize * 0.9f
                            )
                        ) {
                            append(codeText)
                        }
                        currentIndex = endIndex + 3
                    } else {
                        append(content[currentIndex])
                        currentIndex++
                    }
                }
                // Inline code (`code`)
                content.startsWith("`", currentIndex) && !content.startsWith("```", currentIndex) -> {
                    val endIndex = content.indexOf("`", currentIndex + 1)
                    if (endIndex != -1) {
                        val codeText = content.substring(currentIndex + 1, endIndex)
                        withStyle(
                            style = SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                background = Color.Gray.copy(alpha = 0.1f),
                                fontSize = style.fontSize * 0.9f
                            )
                        ) {
                            append(codeText)
                        }
                        currentIndex = endIndex + 1
                    } else {
                        append(content[currentIndex])
                        currentIndex++
                    }
                }
                // Bold text (**text**)
                content.startsWith("**", currentIndex) -> {
                    val endIndex = content.indexOf("**", currentIndex + 2)
                    if (endIndex != -1) {
                        val boldText = content.substring(currentIndex + 2, endIndex)
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(boldText)
                        }
                        currentIndex = endIndex + 2
                    } else {
                        append(content[currentIndex])
                        currentIndex++
                    }
                }
                // Italic text (*text*)
                content.startsWith("*", currentIndex) && !content.startsWith("**", currentIndex) -> {
                    val endIndex = content.indexOf("*", currentIndex + 1)
                    if (endIndex != -1 && !content.startsWith("*", endIndex + 1)) {
                        val italicText = content.substring(currentIndex + 1, endIndex)
                        withStyle(style = SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(italicText)
                        }
                        currentIndex = endIndex + 1
                    } else {
                        append(content[currentIndex])
                        currentIndex++
                    }
                }
                else -> {
                    append(content[currentIndex])
                    currentIndex++
                }
            }
        }
    }
    
    Text(
        text = annotatedString,
        style = style,
        color = color,
        modifier = modifier
    )
}

/**
 * Action buttons displayed below AI Assistant responses.
 *
 * Provides quick actions for users to interact with AI responses including:
 * - Copy message content to clipboard
 * - Text-to-speech functionality
 *
 * @param message The message object containing the content.
 * @param onCopyMessage Callback when copy button is clicked.
 * @param onSpeakMessage Callback when text-to-speech button is clicked.
 * @param modifier Optional [Modifier] for this composable.
 */
@Composable
fun MessageActionButtons(
    message: Message,
    onCopyMessage: (String) -> Unit,
    onSpeakMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Copy button
        IconButton(
            onClick = { onCopyMessage(message.content) },
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy message",
                modifier = Modifier.size(16.dp),
                tint = White.copy(alpha = 0.7f)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Text-to-speech button
        IconButton(
            onClick = { onSpeakMessage(message.content) },
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.VolumeUp,
                contentDescription = "Read message aloud",
                modifier = Modifier.size(16.dp),
                tint = White.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * Displays a file attachment in a message bubble.
 * 
 * @param attachment The attachment to display.
 * @param modifier Optional [Modifier] for this composable.
 */
@Composable
fun AttachmentBubble(
    attachment: org.example.mykmpapp.data.model.Attachment,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(min = 48.dp, max = 280.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // File icon based on file type
            Icon(
                imageVector = if (attachment.mimeType.startsWith("image/")) {
                    Icons.Default.Image
                } else {
                    Icons.Default.Description
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // File information
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = attachment.fileName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Text(
                    text = "${formatFileSize(attachment.fileSize)} • ${attachment.mimeType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = White.copy(alpha = 0.7f)
                )
            }
        }
    }
}

/**
 * Formats a file size in bytes to a human-readable string.
 * 
 * @param size The file size in bytes.
 * @return A formatted string representing the file size (e.g., "1.5 KB").
 */
fun formatFileSize(size: Long): String {
    return when {
        size < 1024 -> "$size B"
        size < 1024 * 1024 -> "${(size / 1024.0).format(1)} KB"
        size < 1024 * 1024 * 1024 -> "${(size / (1024.0 * 1024.0)).format(1)} MB"
        else -> "${(size / (1024.0 * 1024.0 * 1024.0)).format(1)} GB"
    }
}

/**
 * Formats a double value to a string with a specified number of decimal places.
 * 
 * @param decimalPlaces The number of decimal places to include.
 * @return A formatted string representation of the double value.
 */
fun Double.format(decimalPlaces: Int): String {
    val multiplier = 10.0.pow(decimalPlaces)
    return (floor(this * multiplier) / multiplier).toString()
}

fun Double.pow(power: Int): Double {
    var result = 1.0
    repeat(power) {
        result *= this
    }
    return result
}

@Composable
fun ShimmerPlaceholder(modifier: Modifier = Modifier) {
    val baseColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    val highlightColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)

    val transition = rememberInfiniteTransition(label = "shimmer")
    val offsetX by transition.animateFloat(
        initialValue = -400f,
        targetValue = 400f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "offset"
    )

    Surface(
        color = baseColor,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val width = size.width
                    val height = size.height
                    val gradientWidth = width / 2
                    val brush = Brush.linearGradient(
                        colors = listOf(
                            baseColor,
                            highlightColor,
                            baseColor
                        ),
                        start = Offset(offsetX - gradientWidth, 0f),
                        end = Offset(offsetX + gradientWidth, height)
                    )
                    drawRect(brush = brush)
                }
        )
    }
}

/**
 * Action buttons displayed below report messages.
 *
 * Provides quick actions for users to interact with report messages including:
 * - Copy report content to clipboard
 * - View full report in detailed view
 * - Share report via system share sheet
 *
 * @param message The message object containing the report content.
 * @param onCopyMessage Callback when copy button is clicked.
 * @param onViewFullReport Callback when view full report button is clicked.
 * @param onShareReport Callback when share button is clicked.
 * @param modifier Optional [Modifier] for this composable.
 */
@Composable
fun ReportMessageActionButtons(
    message: Message,
    onCopyMessage: (String) -> Unit,
    onViewFullReport: (String) -> Unit,
    onShareReport: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Copy button
        IconButton(
            onClick = { onCopyMessage(message.content) },
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy report",
                modifier = Modifier.size(16.dp),
                tint = White.copy(alpha = 0.7f)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // View full report button
        message.reportId?.let { reportId ->
            IconButton(
                onClick = { onViewFullReport(reportId) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.OpenInNew,
                    contentDescription = "View full report",
                    modifier = Modifier.size(16.dp),
                    tint = White.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))
        }

        // Share report button
        message.reportId?.let { reportId ->
            IconButton(
                onClick = { onShareReport(reportId) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share report",
                    modifier = Modifier.size(16.dp),
                    tint = White.copy(alpha = 0.7f)
                )
            }
        }
    }
}
