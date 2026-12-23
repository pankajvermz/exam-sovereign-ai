package com.examsov.ultimate

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.Locale

/** Native Android TextToSpeech wrapper with chunked playback so pause/resume/next/previous work. */
class Speaker(ctx: Context) {
    val ready = MutableStateFlow(false)
    val state = MutableStateFlow("idle") // idle | playing | paused
    val message = MutableStateFlow("")
    val index = MutableStateFlow(0)
    val total = MutableStateFlow(0)
    val rate = MutableStateFlow(1f)

    private var chunks: List<String> = emptyList()
    private var hindi = false
    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(ctx.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(id: String?) {
                        id?.removePrefix("c")?.toIntOrNull()?.let { index.value = it }
                    }
                    override fun onDone(id: String?) {
                        val i = id?.removePrefix("c")?.toIntOrNull() ?: return
                        if (i >= chunks.size - 1 && state.value == "playing") {
                            state.value = "idle"
                            index.value = 0
                        }
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(id: String?) {
                        message.value = "Speech error. Check the Android text-to-speech engine."
                        state.value = "idle"
                    }
                })
                ready.value = true
            } else {
                message.value = "No text-to-speech engine available on this device. Install one (e.g. Google Speech Services) from the Play Store."
            }
        }
    }

    fun hasDevanagari(s: String) = s.any { it in '\u0900'..'\u097F' }

    /** lang: "auto", "en" or "hi" */
    fun load(text: String, lang: String = "auto") {
        stop()
        hindi = when (lang) { "hi" -> true; "en" -> false; else -> hasDevanagari(text) }
        chunks = split(text)
        total.value = chunks.size
        index.value = 0
        message.value = if (chunks.isEmpty()) "Nothing to read." else ""
    }

    private fun split(text: String): List<String> {
        val parts = text.split(Regex("(?<=[.!?\u0964])\\s+|\\n+")).map { it.trim() }.filter { it.isNotEmpty() }
        val out = mutableListOf<String>()
        val cur = StringBuilder()
        for (p in parts) {
            if (cur.length + p.length > 400 && cur.isNotEmpty()) { out.add(cur.toString()); cur.clear() }
            if (p.length > 400) { p.chunked(400).forEach { out.add(it) } } else { if (cur.isNotEmpty()) cur.append(' '); cur.append(p) }
        }
        if (cur.isNotEmpty()) out.add(cur.toString())
        return out
    }

    private fun applyLanguage(): Boolean {
        val t = tts ?: return false
        val loc = if (hindi) Locale("hi", "IN") else Locale("en", "IN")
        val r = t.setLanguage(loc)
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            message.value = (if (hindi) "Hindi" else "English (India)") +
                " voice is not installed. Install it in Android Settings > System > Languages & input > Text-to-speech output > Install voice data."
            return false
        }
        t.setSpeechRate(rate.value)
        message.value = ""
        return true
    }

    fun play() {
        if (!ready.value || chunks.isEmpty()) return
        if (!applyLanguage()) return
        speakFrom(index.value.coerceIn(0, chunks.size - 1))
    }

    private fun speakFrom(i: Int) {
        val t = tts ?: return
        t.stop()
        state.value = "playing"
        index.value = i
        for (k in i until chunks.size) t.speak(chunks[k], TextToSpeech.QUEUE_ADD, null, "c$k")
    }

    fun pause() { if (state.value == "playing") { tts?.stop(); state.value = "paused" } }
    fun resume() { if (state.value == "paused") play() }
    fun stop() { tts?.stop(); state.value = "idle"; index.value = 0 }
    fun replay() { index.value = 0; play() }
    fun next() { if (chunks.isEmpty()) return; val i = (index.value + 1).coerceAtMost(chunks.size - 1); index.value = i; if (state.value == "playing") speakFrom(i) }
    fun previous() { if (chunks.isEmpty()) return; val i = (index.value - 1).coerceAtLeast(0); index.value = i; if (state.value == "playing") speakFrom(i) }

    fun setRate(r: Float) {
        rate.value = r
        tts?.setSpeechRate(r)
        if (state.value == "playing") speakFrom(index.value)
    }

    fun shutdown() { tts?.stop(); tts?.shutdown(); tts = null }
}
