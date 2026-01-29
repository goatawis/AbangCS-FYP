package org.example.mykmpapp.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.mykmpapp.data.model.PersonaType
import org.example.mykmpapp.ui.theme.Black
import org.example.mykmpapp.ui.theme.DarkGreen
import org.example.mykmpapp.ui.theme.GreenPrimary
import org.example.mykmpapp.ui.theme.GreenSecondary
import org.example.mykmpapp.ui.theme.White

/**
 * Composable that displays a persona selection screen.
 *
 * This component shows a welcome screen with two clickable cards representing
 * different AI personas: Business Analyst and Pricing Strategist. When a user
 * selects a persona, it triggers the callback with the selected PersonaType.
 *
 * @param onPersonaSelected Callback triggered when a persona card is clicked.
 * @param modifier Optional [Modifier] for this composable.
 */
@Composable
fun PersonaSelector(
    onPersonaSelected: (PersonaType) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkGreen),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Welcome title
            Text(
                text = "Welcome to AIMatrix",
                style = MaterialTheme.typography.headlineLarge,
                color = White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Description
            Text(
                text = "Choose your AI persona to get started",
                style = MaterialTheme.typography.bodyLarge,
                color = White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Persona cards row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Business Analyst Card
                PersonaCard(
                    title = "Business Analyst",
                    description = "Expert in business analysis and strategic planning",
                    icon = Icons.Default.BusinessCenter,
                    onClick = { onPersonaSelected(PersonaType.BUSINESS_ANALYST) },
                    modifier = Modifier.weight(1f)
                )

                // Pricing Strategist Card
                PersonaCard(
                    title = "Pricing Strategist",
                    description = "Specialist in pricing strategy and optimization",
                    icon = Icons.Default.AttachMoney,
                    onClick = { onPersonaSelected(PersonaType.PRICING_STRATEGIST) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * A clickable card representing a single persona option.
 *
 * @param title The title of the persona.
 * @param description A brief description of the persona's expertise.
 * @param icon The Material icon to display for this persona.
 * @param onClick Callback triggered when the card is clicked.
 * @param modifier Optional [Modifier] for this composable.
 */
@Composable
private fun PersonaCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .height(280.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Black.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp,
            pressedElevation = 8.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = GreenPrimary,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Title
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Description
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }
    }
}
