package com.drivemate.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class VoiceConfig(
    val languageTag: String, val preferFemale: Boolean, val voiceName: String,
    val rate: Float, val pitch: Float
)

data class VoiceInfo(val name: String, val locale: String, val offline: Boolean, val looksFemale: Boolean)

/**
 * Creates a fresh TextToSpeech instance for each job and always shuts it down afterwards.
 * Nothing is held between greetings, so there is nothing to leak and nothing stale after sleep/wake.
 */
class TtsManager(private val context: Context) {
    private val focus = AudioFocusManager(context)

    private suspend fun create(timeoutMs: Long): TextToSpeech? = withTimeoutOrNull(timeoutMs) {
        suspendCancellableCoroutine<TextToSpeech?> { cont ->
            var engine: TextToSpeech? = null
            engine = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    if (cont.isActive) cont.resume(engine) else engine?.shutdown()
                } else {
                    engine?.shutdown()
                    if (cont.isActive) cont.resume(null)
                }
            }
            cont.invokeOnCancellation { engine?.shutdown() }
        }
    }

    suspend fun listVoices(languageTag: String): List<VoiceInfo> = withContext(Dispatchers.Main) {
        val tts = create(8000) ?: return@withContext emptyList()
        try {
            val lang = Locale.forLanguageTag(languageTag).language
            (tts.voices ?: emptySet()).filter { it.locale.language == lang }
                .map { VoiceInfo(it.name, it.locale.toLanguageTag(), !it.isNetworkConnectionRequired, looksFemale(it.name) >= 2) }
                .sortedWith(compareByDescending<VoiceInfo> { it.offline }.thenByDescending { it.looksFemale }.thenBy { it.name })
        } finally { tts.shutdown() }
    }

    suspend fun speak(text: String, cfg: VoiceConfig): SpeakResult = withContext(Dispatchers.Main) {
        val tts = create(10_000) ?: return@withContext SpeakResult(false, "TTS engine failed to initialise (or timed out)")
        var focusStatus = "n/a"
        try {
            // --- language (with fallback when data is missing) ---
            var note = ""
            var locale = Locale.forLanguageTag(cfg.languageTag)
            if (tts.isLanguageAvailable(locale) < TextToSpeech.LANG_AVAILABLE) {
                note = "No ${cfg.languageTag} voice data installed - used English. "
                locale = Locale.US
                if (tts.isLanguageAvailable(locale) < TextToSpeech.LANG_AVAILABLE)
                    return@withContext SpeakResult(false, "No usable TTS language data installed")
            }
            tts.language = locale

            // --- voice ---
            pickVoice(tts, locale, cfg)?.let { tts.voice = it }
            tts.setSpeechRate(cfg.rate.coerceIn(0.3f, 3f))
            tts.setPitch(cfg.pitch.coerceIn(0.3f, 2f))
            tts.setAudioAttributes(focus.attributes)

            // --- speak ---
            focusStatus = focus.request()
            val done = CompletableDeferred<Boolean>()
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) { done.complete(true) }
                @Deprecated("Deprecated in Java") override fun onError(utteranceId: String?) { done.complete(false) }
                override fun onError(utteranceId: String?, errorCode: Int) { done.complete(false) }
                override fun onStop(utteranceId: String?, interrupted: Boolean) { done.complete(false) }
            })
            val rc = tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "drivemate")
            if (rc != TextToSpeech.SUCCESS) return@withContext SpeakResult(false, "${note}speak() rejected", focusStatus)
            val ok = withTimeoutOrNull(60_000) { done.await() } ?: false
            SpeakResult(ok, if (ok) "${note}Spoken OK (${tts.voice?.name ?: "default voice"})" else "${note}Playback failed or timed out", focusStatus)
        } catch (e: Exception) {
            SpeakResult(false, "TTS error: ${e.javaClass.simpleName}: ${e.message}", focusStatus)
        } finally {
            focus.abandon()
            tts.shutdown()
        }
    }

    private fun pickVoice(tts: TextToSpeech, locale: Locale, cfg: VoiceConfig): Voice? {
        val all = (tts.voices ?: return null).filter { it.locale.language == locale.language }
        if (all.isEmpty()) return null
        if (cfg.voiceName.isNotBlank()) all.firstOrNull { it.name == cfg.voiceName }?.let { return it }
        return all.maxByOrNull {
            (if (!it.isNetworkConnectionRequired) 10 else 0) +        // must work offline
                (if (cfg.preferFemale) looksFemale(it.name) else 0) +
                (if (it.locale == locale) 1 else 0)
        }
    }

    companion object {
        /**
         * Android exposes no gender API. Best-effort name heuristic only; the Voice settings screen
         * lets the user pick any voice manually. Returns a score (>=2 means "probably female").
         */
        fun looksFemale(name: String): Int {
            val n = name.lowercase()
            return when {
                "female" in n -> 3
                Regex("""(^|[-_])male($|[-_])""").containsMatchIn(n) -> -3
                else -> 0
            }
        }
    }
}
