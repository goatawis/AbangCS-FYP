package org.example.mykmpapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.russhwolf.settings.Settings
import org.example.mykmpapp.data.model.LlmProvider
import org.example.mykmpapp.di.AppContainer
import org.example.mykmpapp.viewmodel.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val prompts by viewModel.suggestedPrompts.collectAsState()
    var localPrompts by remember(prompts) { mutableStateOf(prompts) }
    val scope = rememberCoroutineScope()

    // Load settings from SharedPreferences
    val settings = remember { Settings() }
    var useHuggingFace by remember { mutableStateOf(settings.getBooleanOrNull("use_hugging_face") ?: false) }
    var geminiApiKey by remember { mutableStateOf(settings.getStringOrNull("gemini_api_key") ?: "") }
    var huggingFaceToken by remember { mutableStateOf(settings.getStringOrNull("hugging_face_token") ?: "") }
    var selectedModel by remember { mutableStateOf(settings.getStringOrNull("hugging_face_model") ?: "deepseek-ai/DeepSeek-R1:novita") }

    // Chat LLM Provider settings
    val llmPrefsRepo = remember { AppContainer.llmPreferencesRepository }
    val initialPrefs = remember { llmPrefsRepo.loadPreferences() }
    var chatLlmProvider by remember { mutableStateOf(initialPrefs.provider) }
    var chatHuggingFaceToken by remember { mutableStateOf(initialPrefs.huggingFaceToken) }
    var chatHuggingFaceModel by remember { mutableStateOf(initialPrefs.huggingFaceModel) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Settings") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            }
        )
        
        Surface(modifier = Modifier.fillMaxSize()) {
            SnackbarHost(hostState = snackbarHostState)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
//                Text("Customize Suggested Prompts", style = MaterialTheme.typography.titleMedium)
//                Divider()
//
//                localPrompts.forEachIndexed { index, value ->
//                    OutlinedTextField(
//                        value = value,
//                        onValueChange = { newValue ->
//                            localPrompts = localPrompts.toMutableList().also { it[index] = newValue }
//                        },
//                        modifier = Modifier.fillMaxWidth(),
//                        singleLine = true,
//                        label = { Text("Prompt ${index + 1}") }
//                    )
//                }

//                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
//                    Button(onClick = { localPrompts = localPrompts + "" }) {
//                        Text("Add Prompt")
//                    }
//                    Button(onClick = { if (localPrompts.isNotEmpty()) localPrompts = localPrompts.dropLast(1) }) {
//                        Text("Remove Last")
//                    }
//                }

//                Spacer(modifier = Modifier.height(8.dp))

//                Button(onClick = {
//                    viewModel.setSuggestedPrompts(localPrompts)
//                    scope.launch {
//                        snackbarHostState.showSnackbar("Prompts saved")
//                    }
//                }) {
//                    Text("Save Prompts")
//                }

//                Spacer(modifier = Modifier.height(24.dp))

                // Chat LLM Provider Settings Section
//                Text(
//                    text = "Chat LLM Provider",
//                    style = MaterialTheme.typography.titleMedium
//                )
//                Divider()
//
//                Text(
//                    text = "Choose the LLM provider for the customer service chatbot.",
//                    style = MaterialTheme.typography.bodySmall,
//                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                )
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                // Provider Selection
//                Card(
//                    modifier = Modifier.fillMaxWidth(),
//                    colors = CardDefaults.cardColors(
//                        containerColor = MaterialTheme.colorScheme.surfaceVariant
//                    )
//                ) {
//                    Column(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(16.dp),
//                        verticalArrangement = Arrangement.spacedBy(8.dp)
//                    ) {
//                        Text(
//                            text = "Select Provider",
//                            style = MaterialTheme.typography.bodyLarge
//                        )
//
//                        // OpenRouter option
//                        Row(
//                            modifier = Modifier.fillMaxWidth(),
//                            verticalAlignment = Alignment.CenterVertically
//                        ) {
//                            androidx.compose.material3.RadioButton(
//                                selected = chatLlmProvider == LlmProvider.OPENROUTER,
//                                onClick = { chatLlmProvider = LlmProvider.OPENROUTER }
//                            )
//                            Spacer(modifier = Modifier.width(8.dp))
//                            Column {
//                                Text(
//                                    text = "OpenRouter (Default)",
//                                    style = MaterialTheme.typography.bodyMedium
//                                )
//                                Text(
//                                    text = "Uses built-in API key. No configuration needed.",
//                                    style = MaterialTheme.typography.bodySmall,
//                                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                                )
//                            }
//                        }
//
//                        // Hugging Face option
//                        Row(
//                            modifier = Modifier.fillMaxWidth(),
//                            verticalAlignment = Alignment.CenterVertically
//                        ) {
//                            androidx.compose.material3.RadioButton(
//                                selected = chatLlmProvider == LlmProvider.HUGGING_FACE,
//                                onClick = { chatLlmProvider = LlmProvider.HUGGING_FACE }
//                            )
//                            Spacer(modifier = Modifier.width(8.dp))
//                            Column {
//                                Text(
//                                    text = "Hugging Face",
//                                    style = MaterialTheme.typography.bodyMedium
//                                )
//                                Text(
//                                    text = "Requires your own API token.",
//                                    style = MaterialTheme.typography.bodySmall,
//                                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                                )
//                            }
//                        }
//                    }
//                }

                // Hugging Face configuration (shown only when HF is selected)
                if (chatLlmProvider == LlmProvider.HUGGING_FACE) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Hugging Face Configuration",
                                style = MaterialTheme.typography.bodyLarge
                            )

                            OutlinedTextField(
                                value = chatHuggingFaceToken,
                                onValueChange = { chatHuggingFaceToken = it },
                                label = { Text("API Token") },
                                placeholder = { Text("hf_...") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                supportingText = {
                                    Text("Get token from https://huggingface.co/settings/tokens")
                                }
                            )

                            // Model selection
                            Text(
                                text = "Select Model",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            val chatModels = listOf(
                                "ragib01/Qwen3-4B-customer-support" to "Qwen3 4B Customer Support (Recommended)",
                                "mistralai/Mistral-7B-Instruct-v0.3" to "Mistral 7B Instruct",
                                "meta-llama/Llama-3.2-3B-Instruct" to "Llama 3.2 3B Instruct"
                            )

                            chatModels.forEach { (modelId, displayName) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    androidx.compose.material3.RadioButton(
                                        selected = chatHuggingFaceModel == modelId,
                                        onClick = { chatHuggingFaceModel = modelId }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            Text(
                                text = "Note: First request may take 20-30 seconds while model loads.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Save Chat LLM Provider Settings
//                Button(
//                    onClick = {
//                        val prefs = org.example.mykmpapp.data.model.LlmPreferences(
//                            provider = chatLlmProvider,
//                            huggingFaceToken = chatHuggingFaceToken,
//                            huggingFaceModel = chatHuggingFaceModel
//                        )
//                        llmPrefsRepo.savePreferences(prefs)
//                        // Clear the service cache to use new settings
//                        org.example.mykmpapp.data.ai.AIServiceFactory.clearCache()
//                        scope.launch {
//                            snackbarHostState.showSnackbar("Chat LLM provider settings saved")
//                        }
//                    },
//                    modifier = Modifier.fillMaxWidth(),
//                    enabled = chatLlmProvider == LlmProvider.OPENROUTER || chatHuggingFaceToken.isNotBlank()
//                ) {
//                    Text("Save Chat Provider Settings")
//                }

//                Spacer(modifier = Modifier.height(24.dp))

                // Customer Complaint Settings Section
                Text(
                    text = "Customer Complaint Settings",
                    style = MaterialTheme.typography.titleMedium
                )
                Divider()

                // LLM Provider Toggle
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Use Hugging Face (Serverless)",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = if (useHuggingFace) "Using Hugging Face Serverless Inference" else "Using Gemini API (Cloud)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = useHuggingFace,
                            onCheckedChange = { useHuggingFace = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Gemini API Configuration (shown when not using Hugging Face)
                if (!useHuggingFace) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Gemini API Configuration",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Required for sentiment analysis. Get your free API key from Google AI Studio.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = geminiApiKey,
                                onValueChange = { geminiApiKey = it },
                                label = { Text("Gemini API Key") },
                                placeholder = { Text("AIza...") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                supportingText = {
                                    Text("Get API key from https://aistudio.google.com/app/apikey")
                                }
                            )
                        }
                    }
                } else {
                    // Hugging Face Configuration (shown when using Hugging Face)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Hugging Face Configuration",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Connect to Hugging Face Serverless Inference API. Get your free token from Hugging Face.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = huggingFaceToken,
                                onValueChange = { huggingFaceToken = it },
                                label = { Text("Hugging Face API Token") },
                                placeholder = { Text("hf_...") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                supportingText = {
                                    Text("Get token from https://huggingface.co/settings/tokens")
                                }
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Select Model",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            // Model selection dropdown - Models supported by HuggingFace Router Chat Completions API
                            val models = listOf(
                                "deepseek-ai/DeepSeek-R1:novita" to "DeepSeek R1 Novita (Recommended)",
                                "meta-llama/Llama-3.1-8B-Instruct" to "Llama 3.1 8B Instruct",
                            )

                            models.forEach { (modelId, displayName) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                ) {
                                    androidx.compose.material3.RadioButton(
                                        selected = selectedModel == modelId,
                                        onClick = { selectedModel = modelId }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            Text(
                                text = "Note: First request may take 20-30 seconds while model loads.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Save Market Intelligence Settings Button
                Button(
                    onClick = {
                        val settings = Settings()
                        settings.putBoolean("use_hugging_face", useHuggingFace)
                        settings.putString("gemini_api_key", geminiApiKey)
                        settings.putString("hugging_face_token", huggingFaceToken)
                        settings.putString("hugging_face_model", selectedModel)
                        scope.launch {
                            snackbarHostState.showSnackbar("Complaint Submission settings saved")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = if (useHuggingFace) huggingFaceToken.isNotBlank() else geminiApiKey.isNotBlank()
                ) {
                    Text(if (useHuggingFace) "Save Hugging Face Settings" else "Save Gemini Settings")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
