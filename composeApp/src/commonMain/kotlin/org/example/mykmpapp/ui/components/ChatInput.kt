package org.example.mykmpapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Help
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.mykmpapp.ui.theme.Black
import org.example.mykmpapp.ui.theme.GreenPrimary
import org.example.mykmpapp.ui.theme.GreenSecondary
import org.example.mykmpapp.ui.theme.LightGray
import org.example.mykmpapp.ui.theme.White

/**
 * A composable that provides an input field for typing messages with a send button.
 *
 * This component creates a text input field with a send button, designed for chat interfaces.
 * It handles both keyboard "Send" action and button clicks, and prevents sending empty messages.
 * The input field supports multi-line text (up to 4 lines) and has a rounded corner appearance.
 * A character counter is displayed below the input field, with color-coded feedback when approaching the limit.
 *
 * @param value The current text value in the input field.
 * @param onValueChange Callback that is triggered when the input value changes.
 * @param onSendClick Callback that is triggered when the user clicks the send button or presses the IME action.
 * @param modifier Optional [Modifier] for this composable.
 * @param placeholder Text to display when the input field is empty.
 * @param maxCharacters Maximum number of characters allowed in the input field (default: 250).
 */
@Composable
fun ChatInput(
    value: String,
    onValueChange: (String) -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Ask me anything...",
    maxCharacters: Int = 250
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Text input field
            OutlinedTextField(
                value = value,
                onValueChange = { newValue ->
                    if (newValue.length <= maxCharacters) {
                        onValueChange(newValue)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp)),
                placeholder = {
                    Text(text = placeholder, color = White.copy(alpha = 0.7f))
                },
                supportingText = {
                    Text(
                        text = "${value.length}/$maxCharacters",
                        color = when {
                            value.length >= maxCharacters -> Color.Red
                            value.length >= maxCharacters * 0.9 -> Color.Yellow
                            else -> White.copy(alpha = 0.6f)
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = {
                        onSendClick()
                    }
                ),
                maxLines = 4,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = White,
                    unfocusedTextColor = White,
                    focusedPlaceholderColor = White.copy(alpha = 0.7f),
                    unfocusedPlaceholderColor = White.copy(alpha = 0.7f),
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    cursorColor = White
                ),
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Help icon inside input
                        IconButton(onClick = { onValueChange("/help ") }) {
                            Icon(
                                imageVector = Icons.Default.Help,
                                contentDescription = "Help",
                                tint = White
                            )
                        }
                    }
                } // End of trailingIcon
            ) // End of OutlinedTextField

            Spacer(modifier = Modifier.width(8.dp))

            // Send button (compact)
            Button(
                onClick = onSendClick,
                enabled = value.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(40.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenPrimary,
                    contentColor = Black,
                    disabledContainerColor = GreenSecondary.copy(alpha = 0.5f),
                    disabledContentColor = Black.copy(alpha = 0.5f)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Send message",
                    tint = Black,
                    modifier = Modifier.size(24.dp)
                )
            }
            // Slash command suggestions (below input row)
           run {
               val commands = listOf(
                   "/help" to "Show available commands"
               )
               val showBase = value.startsWith("/") && !value.contains(" ")
               if (showBase) {
                   val query = value.drop(1).takeWhile { !it.isWhitespace() }
                   val filtered = commands.filter { it.first.startsWith("/" + query) }
                   if (filtered.isNotEmpty()) {
                       Surface(
                           color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
                           shape = RoundedCornerShape(12.dp),
                           tonalElevation = 4.dp,
                           modifier = Modifier
                               .fillMaxWidth()
                               .padding(horizontal = 16.dp, vertical = 4.dp)
                       ) {
                           Column(modifier = Modifier.padding(vertical = 4.dp)) {
                               filtered.forEach { (cmd, desc) ->
                                   Row(
                                       modifier = Modifier
                                           .fillMaxWidth()
                                           .clickable { onValueChange("$cmd ") }
                                           .padding(horizontal = 12.dp, vertical = 10.dp),
                                       verticalAlignment = Alignment.CenterVertically
                                   ) {
                                       Column(modifier = Modifier.weight(1f)) {
                                           Text(text = cmd, style = MaterialTheme.typography.bodyMedium, color = White)
                                           Text(
                                               text = desc,
                                               style = MaterialTheme.typography.bodySmall,
                                               color = White.copy(alpha = 0.8f)
                                           )
                                       }
                                   }
                               }
                           }
                       }
                   }
               }
           }
       } // End of Row
   } // End of Surface
}
