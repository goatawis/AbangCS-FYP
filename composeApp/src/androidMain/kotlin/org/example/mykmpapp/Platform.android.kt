package org.example.mykmpapp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.example.mykmpapp.data.model.Attachment
import java.io.File
import java.util.Locale

class AndroidPlatform(private val context: Context) : Platform {
    private var filePickerLauncher: ActivityResultLauncher<Array<String>>? = null
    private var filePickerResult: CompletableDeferred<Uri?>? = null
    private var textToSpeech: TextToSpeech? = null

    fun registerFilePicker(activity: ComponentActivity) {
        filePickerLauncher = activity.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            filePickerResult?.complete(uri)
        }
    }

    override suspend fun pickFile(): Attachment? = withContext(Dispatchers.Main) {
        val result = CompletableDeferred<Uri?>()
        filePickerResult = result

        try {
            filePickerLauncher?.launch(arrayOf("*/*"))
            val uri = result.await()

            if (uri != null) {
                // Get file information
                val contentResolver = context.contentResolver
                val cursor = contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val fileName = it.getString(it.getColumnIndexOrThrow(android.provider.OpenableColumns.DISPLAY_NAME))
                        val fileSize = it.getLong(it.getColumnIndexOrThrow(android.provider.OpenableColumns.SIZE))
                        val mimeType = contentResolver.getType(uri) ?: "application/octet-stream"
                        
                        // Copy file to app's internal storage if needed
                        val file = copyFileToInternalStorage(uri, fileName)
                        
                        return@withContext Attachment(
                            fileName = fileName,
                            fileSize = fileSize,
                            mimeType = mimeType,
                            filePath = file.absolutePath
                        )
                    }
                }
            }
            return@withContext null
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext null
        } finally {
            filePickerResult = null
        }
    }

    private fun copyFileToInternalStorage(uri: Uri, displayName: String): File {
        val inputStream = context.contentResolver.openInputStream(uri)
        val outputFile = File(context.filesDir, displayName)
        inputStream?.use { input ->
            outputFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return outputFile
    }

    override fun copyToClipboard(text: String) {
        val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = ClipData.newPlainText("Chat Message", text)
        clipboardManager.setPrimaryClip(clipData)
    }

    override fun speakText(text: String) {
        if (textToSpeech == null) {
            textToSpeech = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    textToSpeech?.language = Locale.getDefault()
                    textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
                }
            }
        } else {
            textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun getPlatformName(): String = "Android ${Build.VERSION.SDK_INT}"
}

// Actual implementation for Android
actual fun getPlatform(): Platform = androidPlatform