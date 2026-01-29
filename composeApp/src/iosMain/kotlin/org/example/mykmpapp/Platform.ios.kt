package org.example.mykmpapp

import kotlinx.coroutines.CompletableDeferred
import org.example.mykmpapp.data.model.Attachment
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance
import platform.UIKit.UIDevice
import platform.UIKit.UIPasteboard

class IOSPlatform : Platform {
    private val speechSynthesizer = AVSpeechSynthesizer()

    override suspend fun pickFile(): Attachment? {
        // TODO: Implement file picking for iOS
        // This would require using UIKit APIs for file picking
        return null
    }

    override fun copyToClipboard(text: String) {
        UIPasteboard.generalPasteboard.string = text
    }

    override fun speakText(text: String) {
        val utterance = AVSpeechUtterance.speechUtteranceWithString(text)
        speechSynthesizer.speakUtterance(utterance)
    }

    override fun getPlatformName(): String =
        UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

// Actual implementation for iOS
actual fun getPlatform(): Platform = IOSPlatform()