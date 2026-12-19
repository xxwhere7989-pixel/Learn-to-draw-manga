package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

enum class VoicePreset(
    val arabicLabel: String,
    val description: String,
    val rate: Float,
    val pitch: Float,
) {
    WARM("دافئ وطبيعي", "نبرة هادئة وسلسة للشرح الطويل", 0.94f, 0.96f),
    TEACHER("واضح تعليمي", "أبطأ قليلاً للتركيز على المصطلحات", 0.86f, 1.00f),
    EXPRESS("سريع للمراجعة", "مراجعة خاطفة للدروس والواجبات", 1.12f, 1.02f),
}

/**
 * Enhanced Arabic Text-to-Speech & SpeechRecognizer engine for Sensei Ren:
 * - Auto-selects the highest-quality installed Arabic voice (neural/enhanced if available)
 * - Cleans brackets, markdown, emojis, and foreign symbols so Arabic never stutters
 * - Chunks long 5-minute lesson narrations into breathing sentences with natural pauses
 */
class VoiceManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var speechRecognizer: SpeechRecognizer? = null
    private var activeVoiceName: String = "الافتراضي"
    private var pendingChunksRemaining = 0

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeUtteranceTag = MutableStateFlow<String?>(null)
    val activeUtteranceTag: StateFlow<String?> = _activeUtteranceTag.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _voiceStatusMessage = MutableStateFlow<String?>(null)
    val voiceStatusMessage: StateFlow<String?> = _voiceStatusMessage.asStateFlow()

    private val _speechRate = MutableStateFlow(VoicePreset.WARM.rate)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _speechPitch = MutableStateFlow(VoicePreset.WARM.pitch)
    val speechPitch: StateFlow<Float> = _speechPitch.asStateFlow()

    private val _voicePreset = MutableStateFlow(VoicePreset.WARM)
    val voicePreset: StateFlow<VoicePreset> = _voicePreset.asStateFlow()

    private val _selectedVoiceLabel = MutableStateFlow("جارٍ اختيار أفضل صوت عربي...")
    val selectedVoiceLabel: StateFlow<String> = _selectedVoiceLabel.asStateFlow()

    init {
        initTts()
    }

    private fun initTts() {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    selectBestArabicVoice(engine)
                    engine.setSpeechRate(_speechRate.value)
                    engine.setPitch(_speechPitch.value)
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                        }

                        override fun onDone(utteranceId: String?) {
                            if (utteranceId?.startsWith("silence_") == true) return
                            if (pendingChunksRemaining > 1) {
                                pendingChunksRemaining -= 1
                            } else {
                                pendingChunksRemaining = 0
                                _isSpeaking.value = false
                                _activeUtteranceTag.value = null
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            pendingChunksRemaining = 0
                            _isSpeaking.value = false
                            _activeUtteranceTag.value = null
                        }
                    })
                    ttsReady = true
                }
            }
        }
    }

    private fun selectBestArabicVoice(engine: TextToSpeech) {
        val preferredLocales = listOf(
            Locale("ar", "SA"),
            Locale("ar", "EG"),
            Locale("ar", "AE"),
            Locale("ar"),
        )
        var langSet = false
        for (loc in preferredLocales) {
            val res = engine.setLanguage(loc)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                langSet = true
                break
            }
        }
        if (!langSet) {
            engine.setLanguage(Locale.getDefault())
            activeVoiceName = "صوت الجهاز الافتراضي"
            _selectedVoiceLabel.value = activeVoiceName
            return
        }

        // Score installed Arabic voices to pick smoothest neural / enhanced local voice
        val arabicVoices = runCatching {
            engine.voices.orEmpty().filter { v ->
                v.locale.language.equals("ar", ignoreCase = true) &&
                    !v.features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
            }
        }.getOrDefault(emptyList())

        val bestVoice = arabicVoices.maxByOrNull { voice -> scoreVoice(voice) }
        if (bestVoice != null) {
            runCatching { engine.voice = bestVoice }
            activeVoiceName = if (bestVoice.quality >= Voice.QUALITY_HIGH) {
                "صوت عربي عالي الجودة (${bestVoice.locale.country.ifBlank { "AR" }})"
            } else {
                "صوت عربي متاح (${bestVoice.locale.country.ifBlank { "AR" }})"
            }
        } else {
            activeVoiceName = "صوت عربي افتراضي"
        }
        _selectedVoiceLabel.value = activeVoiceName
    }

    private fun scoreVoice(voice: Voice): Int {
        var score = 0
        if (voice.quality >= Voice.QUALITY_VERY_HIGH) score += 60
        else if (voice.quality >= Voice.QUALITY_HIGH) score += 40
        else if (voice.quality >= Voice.QUALITY_NORMAL) score += 20

        val name = voice.name.lowercase(Locale.US)
        if (name.contains("neural") || name.contains("wavenet") || name.contains("enhanced") || name.contains("studio")) {
            score += 45
        }
        if (!voice.isNetworkConnectionRequired) {
            score += 18 // Reliable smooth playback without buffering pauses
        }
        if (voice.locale.country.equals("SA", ignoreCase = true)) score += 10
        else if (voice.locale.country.equals("EG", ignoreCase = true)) score += 8
        else if (voice.locale.country.equals("AE", ignoreCase = true)) score += 6
        return score
    }

    fun applyPreset(preset: VoicePreset) {
        _voicePreset.value = preset
        _speechRate.value = preset.rate
        _speechPitch.value = preset.pitch
        tts?.setSpeechRate(preset.rate)
        tts?.setPitch(preset.pitch)
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.65f, 1.45f)
        _speechRate.value = clamped
        tts?.setSpeechRate(clamped)
    }

    fun setSpeechPitch(pitch: Float) {
        val clamped = pitch.coerceIn(0.75f, 1.25f)
        _speechPitch.value = clamped
        tts?.setPitch(clamped)
    }

    /** Cleans Arabic narration text and removes characters that sound robotic in TTS. */
    private fun sanitizeForNaturalSpeech(raw: String): String {
        return raw
            .replace("【رد تعليمي تجريبي】", "")
            .replace(Regex("\\[.*?]"), " ")
            .replace(Regex("[•▪►▶✓✔✗✘★☆🔥🎨💡⚡🎯📐]"), "، ")
            .replace(Regex("[\\u3040-\\u30ff\\u4e00-\\u9fff]+"), " ") // Strip raw kanji/kana so Arabic TTS flows smoothly
            .replace("G-Pen", "جي بين")
            .replace("Maru-Pen", "مارو بين")
            .replace("Kabura-Pen", "كابورا بين")
            .replace("Kakeami", "كاكيامي")
            .replace("Shuchu-sen", "شوتشو سين")
            .replace("Fukidashi", "فوكيداشي")
            .replace("Aori", "أوري")
            .replace("Fukan", "فوكان")
            .replace("Beta", "بيتا")
            .replace("B4", "بي أربعة")
            .replace("XP", "نقطة خبرة")
            .replace("3/4", "ثلاثة أرباع")
            .replace("S-Curve", "إس كيرف")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    /** Splits long narration into gentle breathing sentences for smooth uninterrupted playback. */
    private fun splitIntoNaturalChunks(cleanText: String): List<String> {
        val parts = cleanText
            .split(Regex("(?<=[.!?؟؛:])\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (parts.isEmpty()) return listOf(cleanText)
        val merged = mutableListOf<String>()
        var buffer = StringBuilder()
        parts.forEach { sentence ->
            if (buffer.isNotEmpty() && buffer.length + sentence.length > 260) {
                merged.add(buffer.toString().trim())
                buffer = StringBuilder()
            }
            if (buffer.isNotEmpty()) buffer.append(" ")
            buffer.append(sentence)
        }
        if (buffer.isNotEmpty()) merged.add(buffer.toString().trim())
        return merged
    }

    fun speak(text: String, tag: String = "default") {
        val clean = sanitizeForNaturalSpeech(text)
        if (clean.isEmpty()) return

        if (_isSpeaking.value && _activeUtteranceTag.value == tag) {
            stopSpeaking()
            return
        }

        val engine = tts
        if (!ttsReady || engine == null) {
            _voiceStatusMessage.value = "الصوت غير جاهز بعد على هذا الجهاز. تحقّق من تثبيت محرّك تحويل النص لكلام."
            return
        }

        stopSpeaking()
        _voiceStatusMessage.value = null
        _activeUtteranceTag.value = tag
        _isSpeaking.value = true
        engine.setSpeechRate(_speechRate.value)
        engine.setPitch(_speechPitch.value)

        val chunks = splitIntoNaturalChunks(clean)
        pendingChunksRemaining = chunks.size
        chunks.forEachIndexed { index, chunk ->
            val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val utteranceId = "${tag}_${index}_${UUID.randomUUID()}"
            engine.speak(chunk, mode, null, utteranceId)
            if (index < chunks.lastIndex) {
                engine.playSilentUtterance(210L, TextToSpeech.QUEUE_ADD, "silence_${UUID.randomUUID()}")
            }
        }
    }

    fun stopSpeaking() {
        pendingChunksRemaining = 0
        runCatching { tts?.stop() }
        _isSpeaking.value = false
        _activeUtteranceTag.value = null
    }

    fun clearStatusMessage() {
        _voiceStatusMessage.value = null
    }

    fun startListening(onResult: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _voiceStatusMessage.value = "التعرّف الصوتي غير متوفر على هذا الجهاز. يمكنك الكتابة مباشرة للسينسي."
            return
        }
        stopSpeaking()
        stopListening()

        runCatching {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _isListening.value = true
                        _voiceStatusMessage.value = "تحدّث الآن... السينسي يستمع إليك"
                    }

                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        _isListening.value = false
                    }

                    override fun onError(error: Int) {
                        _isListening.value = false
                        _voiceStatusMessage.value = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH -> "لم ألتقط كلاماً واضحاً، جرّب مجدداً."
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "انتهى وقت الاستماع، اضغط الميكروفون للمحاولة."
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "يرجى منح إذن الميكروفون للتفاعل الصوتي."
                            else -> "تعذّر استخدام الميكروفون حالياً. يمكنك الكتابة مباشرة."
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        _isListening.value = false
                        _voiceStatusMessage.value = null
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val best = matches?.firstOrNull()?.trim()
                        if (!best.isNullOrEmpty()) {
                            onResult(best)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            }
            speechRecognizer?.startListening(intent)
        }.onFailure {
            _isListening.value = false
            _voiceStatusMessage.value = "تعذّر تشغيل الميكروفون على هذا الجهاز."
        }
    }

    fun stopListening() {
        runCatching {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
        _isListening.value = false
    }

    fun release() {
        stopListening()
        stopSpeaking()
        runCatching { tts?.shutdown() }
        tts = null
        ttsReady = false
    }
}
