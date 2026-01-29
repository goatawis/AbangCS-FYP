package org.example.mykmpapp.data.ai

/**
 * Configuration class for AI API integration.
 * 
 * This class contains the necessary configuration parameters for connecting
 * to various AI APIs including Google Gemini and DeepSeek via OpenRouter.
 * 
 * Note: In a production environment, the API keys should be stored securely
 * using platform-specific secure storage mechanisms.
 */
object AIConfig {
    /**
     * The base URL for the Google Gemini API.
     */
    const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta"
    
    /**
     * The base URL for the OpenRouter API (used for DeepSeek models).
     */
    const val OPENROUTER_BASE_URL = "https://openrouter.ai/api/v1"
    
    /**
     * The Google Gemini model to use for chat completions.
     */
    const val GEMINI_DEFAULT_MODEL = "models/gemini-2.0-flash"
    
    /**
     * The DeepSeek model to use for chat completions via OpenRouter.
     */
    const val DEEPSEEK_DEFAULT_MODEL = "deepseek/deepseek-r1-0528:free"

    /**
     * The Gemma 3 model to use for chat completions via OpenRouter.
     * Using the 12B variant which is confirmed to be supported by OpenRouter.
     */
    const val GEMMA_3_MODEL = "google/gemma-3-12b-it:free"

    /**
     * The Llama 3.2 model to use for chat completions via OpenRouter.
     */
    const val LLAMA_3_2_MODEL = "meta-llama/llama-3.2-3b-instruct:free"

    /**
     * The Gemini 2.5 Flash Lite model to use for chat completions via OpenRouter.
     * This model supports both chat completion and tool calling.
     */
    const val GEMINI_2_5_FLASH_LITE_MODEL = "google/gemini-2.5-flash-lite"

    /**
     * The API keys for authenticating with the respective APIs.
     *
     * IMPORTANT: These are initialized from secure sources:
     * - Android: BuildConfig (loaded from local.properties, excluded from version control)
     * - iOS: Could use Keychain Services
     * - Desktop: Could use secure credential storage
     *
     * These values are set during application initialization in platform-specific code
     * (e.g., MainActivity for Android).
     */
    var GEMINI_API_KEY = ""
    var DEEPSEEK_API_KEY = ""

    /**
     * Gmail SMTP credentials for email notifications.
     * Set from BuildConfig in MainActivity.
     */
    var GMAIL_SMTP_USERNAME = ""
    var GMAIL_SMTP_APP_PASSWORD = ""

    /**
     * Default timeout for API requests in milliseconds.
     */
    const val DEFAULT_TIMEOUT = 30000L

    /**
     * Default content type for API requests.
     */
    const val CONTENT_TYPE = "application/json"

}