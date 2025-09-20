package org.futo.voiceinput

import android.util.Log
import com.microsoft.cognitiveservices.speech.SpeechConfig
import com.microsoft.cognitiveservices.speech.SpeechRecognizer
import com.microsoft.cognitiveservices.speech.ResultReason
import com.microsoft.cognitiveservices.speech.audio.AudioConfig
import com.microsoft.cognitiveservices.speech.audio.AudioInputStream
import com.microsoft.cognitiveservices.speech.audio.PushAudioInputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.nio.ByteBuffer

class AzureRecognizer(
    private val subscriptionKey: String,
    private val serviceRegion: String,
    private val onResult: (String) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var pushStream: PushAudioInputStream? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    fun start() {
        coroutineScope.launch {
            try {
                pushStream = PushAudioInputStream.create()
                val audioConfig = AudioConfig.fromStreamInput(pushStream)
                val speechConfig = SpeechConfig.fromSubscription(subscriptionKey, serviceRegion)

                speechRecognizer = SpeechRecognizer(speechConfig, audioConfig)

                speechRecognizer?.recognized?.addEventListener { _, e ->
                    if (e.result.reason == ResultReason.RecognizedSpeech) {
                        onResult(e.result.text)
                    }
                }

                speechRecognizer?.startContinuousRecognitionAsync()?.get()
            } catch (ex: Exception) {
                Log.e("AzureRecognizer", "Failed to initialize SpeechRecognizer: ${ex.message}")
            }
        }
    }

    fun stop() {
        coroutineScope.launch {
            speechRecognizer?.stopContinuousRecognitionAsync()?.get()
            speechRecognizer?.close()
            speechRecognizer = null
            pushStream?.close()
            pushStream = null
        }
    }

    fun write(data: ByteArray) {
        pushStream?.write(data)
    }
}
