package org.example.mykmpapp

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import ai.koog.prompt.executor.clients.openrouter.OpenRouterLLMClient
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.google.firebase.auth.FirebaseAuth
import com.russhwolf.settings.Settings
import kotlinx.coroutines.launch
import org.example.mykmpapp.data.ai.AIConfig
import org.example.mykmpapp.data.database.DatabaseDriverFactory
import org.example.mykmpapp.data.database.DatabaseManager
import org.example.mykmpapp.data.repository.LlmPreferencesRepository
import org.example.mykmpapp.data.repository.auth.AuthRepositoryImpl
import org.example.mykmpapp.data.services.DataCleanupServiceImpl
import org.example.mykmpapp.data.services.FileCleanupUtil
import org.example.mykmpapp.di.AppContainer
import org.example.mykmpapp.di.MarketIntelligenceContainer
import org.example.mykmpapp.lifecycle.AppLifecycleObserver
import org.example.mykmpapp.viewmodel.ChatViewModel

lateinit var androidPlatform: AndroidPlatform
lateinit var databaseManager: DatabaseManager

class MainActivity : ComponentActivity() {
    // Debug flag - set to true to run OpenRouter model diagnostics
    private val ENABLE_MODEL_DIAGNOSTICS = false

    companion object {
        private const val TAG = "MainActivity"
        private const val PREFS_NAME = "app_state"
        private const val KEY_LAST_SESSION_GUEST = "last_session_guest"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
//        installSplashScreen().setKeepOnScreenCondition {
//           ChatViewModel.isLoading.value
//        }

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Initialize the Android platform with file picker support
        androidPlatform = AndroidPlatform(this)
        androidPlatform.registerFilePicker(this)

        // Initialize the database
        databaseManager = DatabaseManager(DatabaseDriverFactory(this))

        // Initialize Firebase Auth and AuthRepository
        val firebaseAuth = FirebaseAuth.getInstance()
        val webClientId = getString(R.string.default_web_client_id)
        val authRepository = AuthRepositoryImpl(
            auth = firebaseAuth,
            activity = this,
            webClientId = webClientId
        )

        // Initialize dependency injection container
        AppContainer.initialize(databaseManager, authRepository)

        // Initialize DataCleanupService
        val dataCleanupService = DataCleanupServiceImpl(
            authRepository = authRepository,
            databaseManager = databaseManager,
            llmPreferencesRepository = LlmPreferencesRepository(),
            fileCleanupUtil = FileCleanupUtil(this)
        )
        AppContainer.initializeCleanupService(dataCleanupService)

        // Perform orphaned session cleanup check
        lifecycleScope.launch {
            checkAndCleanOrphanedSession(firebaseAuth, dataCleanupService)
        }

        // Register lifecycle observer for process-level events
        val lifecycleObserver = AppLifecycleObserver(
            dataCleanupService = dataCleanupService,
            coroutineScope = lifecycleScope
        )
        ProcessLifecycleOwner.get().lifecycle.addObserver(lifecycleObserver)

        // Initialize database with default data
        lifecycleScope.launch {
            databaseManager.initialize()
        }

        // Run OpenRouter model diagnostics if enabled
        if (ENABLE_MODEL_DIAGNOSTICS) {
            lifecycleScope.launch {
                listAvailableModels()
            }
        }

        // Initialize API keys from BuildConfig
        setDeepseekApiKey(BuildConfig.DEEPSEEK_API_KEY)

        // Initialize Gmail SMTP credentials
        AIConfig.GMAIL_SMTP_USERNAME = BuildConfig.GMAIL_SMTP_USERNAME
        AIConfig.GMAIL_SMTP_APP_PASSWORD = BuildConfig.GMAIL_SMTP_APP_PASSWORD

        // Initialize Market Intelligence if API key is configured
        val settings = Settings()
        val apiKey = settings.getStringOrNull("gemini_api_key")

        if (!apiKey.isNullOrBlank()) {
            // Get userId from settings or use default
            val userId = settings.getStringOrNull("current_user_id") ?: "default"

            MarketIntelligenceContainer.initialize(
                context = this,
                geminiApiKey = apiKey,
                userId = userId
            )
        }

        setContent {
            App()
        }
    }

    /**
     * Diagnostic utility to list all available OpenRouter models.
     * This helps identify which model IDs are actually supported.
     */
    private suspend fun listAvailableModels() {
        try {
            Log.d("ModelDiagnostics", "Fetching available OpenRouter models...")

            val client = OpenRouterLLMClient(apiKey = AIConfig.DEEPSEEK_API_KEY)
            val modelIds: List<String> = client.models()

            Log.d("ModelDiagnostics", "=== Available OpenRouter Models (${modelIds.size} total) ===")
            modelIds.forEach { modelId ->
                Log.d("ModelDiagnostics", "Model: $modelId")
            }
            Log.d("ModelDiagnostics", "=== End of Model List ===")

            // Also check if our current models are in the list
            val ourModels = listOf(
                AIConfig.LLAMA_3_2_MODEL,
                AIConfig.DEEPSEEK_DEFAULT_MODEL,
                AIConfig.GEMMA_3_MODEL
            )

            Log.d("ModelDiagnostics", "=== Checking Our Model IDs ===")
            ourModels.forEach { ourModel ->
                val exists = modelIds.contains(ourModel)
                Log.d("ModelDiagnostics", "$ourModel: ${if (exists) "✅ SUPPORTED" else "❌ NOT FOUND"}")
            }

        } catch (e: Exception) {
            Log.e("ModelDiagnostics", "Error fetching models: ${e.message}", e)
        }
    }

    /**
     * Checks for orphaned guest sessions from previous app runs that were killed without cleanup.
     * If the last session was a guest session and the current user is still anonymous,
     * performs cleanup.
     */
    private suspend fun checkAndCleanOrphanedSession(
        firebaseAuth: FirebaseAuth,
        dataCleanupService: DataCleanupServiceImpl
    ) {
        try {
            val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val lastSessionWasGuest = prefs.getBoolean(KEY_LAST_SESSION_GUEST, false)
            val currentUser = firebaseAuth.currentUser

            if (lastSessionWasGuest && currentUser?.isAnonymous == true) {
                Log.i(TAG, "Detected orphaned guest session - performing cleanup")
                dataCleanupService.clearGuestUserData()
            }

            // Update flag for current session
            val isCurrentlyGuest = currentUser?.isAnonymous ?: false
            prefs.edit()
                .putBoolean(KEY_LAST_SESSION_GUEST, isCurrentlyGuest)
                .apply()

            Log.d(TAG, "Session tracking updated: isGuest=$isCurrentlyGuest")
        } catch (e: Exception) {
            Log.e(TAG, "Error checking orphaned session", e)
        }
    }

    override fun onStop() {
        super.onStop()
        // Update session tracking flag when app stops
        try {
            val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val currentUser = FirebaseAuth.getInstance().currentUser
            val isCurrentlyGuest = currentUser?.isAnonymous ?: false

            prefs.edit()
                .putBoolean(KEY_LAST_SESSION_GUEST, isCurrentlyGuest)
                .apply()

            Log.d(TAG, "Session tracking saved on stop: isGuest=$isCurrentlyGuest")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving session tracking", e)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::databaseManager.isInitialized) {
            databaseManager.close()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}