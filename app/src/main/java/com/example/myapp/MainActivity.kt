package com.example.myapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.net.URLEncoder
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var status: TextView
    private lateinit var result: TextView
    private lateinit var tts: TextToSpeech

    private var ttsReady = false
    private var language = "en-IN"

    companion object {
        private const val AUDIO_PERMISSION = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        createUI()
    }private fun createUI() {
    val layout = LinearLayout(this)
    layout.orientation = LinearLayout.VERTICAL
    layout.setPadding(32, 48, 32, 32)

    val title = TextView(this)
    title.text = "JARVIS VOICE ASSISTANT"
    title.textSize = 24f

    status = TextView(this)
    status.text = "Ready"

    result = TextView(this)
    result.text = "Your command will appear here"val speakButton = Button(this)
    speakButton.text = "Speak"
    speakButton.setOnClickListener { startVoiceInput() }

    val languageButton = Button(this)
    languageButton.text = "Hindi / English"
    languageButton.setOnClickListener {
        language = if (language == "en-IN") "hi-IN" else "en-IN"
    }

    layout.addView(title)
    layout.addView(status)
    layout.addView(result)
    layout.addView(speakButton)
    layout.addView(languageButton)
    setContentView(layout)
    }override fun onInit(code: Int) {
    ttsReady = code == TextToSpeech.SUCCESS
    if (ttsReady) {
        tts.language = Locale.forLanguageTag(language)
    }
}

private fun speak(message: String) {
    if (ttsReady) {
        tts.language = Locale.forLanguageTag(language)
        tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis")
    }
}private fun startVoiceInput() {
    if (ContextCompat.checkSelfPermission(
            this, Manifest.permission.RECORD_AUDIO
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.RECORD_AUDIO),
            AUDIO_PERMISSION
        )
        return
    }

    if (!SpeechRecognizer.isRecognitionAvailable(this)) {
        status.text = "Speech recognition unavailable"
        return
    }val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
    intent.putExtra(
        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
    )
    intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
    intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)

    try {
        startActivityForResult(intent, 2001)
        status.text = "Listening..."
    } catch (e: Exception) {
        status.text = "Voice error"
    }
}@Deprecated("Deprecated in Android API")
override fun onActivityResult(
    requestCode: Int,
    resultCode: Int,
    data: Intent?
) {
    super.onActivityResult(requestCode, resultCode, data)

    if (requestCode == 2001 && resultCode == RESULT_OK) {
        val words = data?.getStringArrayListExtra(
            RecognizerIntent.EXTRA_RESULTS
        )
        val command = words?.firstOrNull().orEmpty()
        result.text = command
        handleCommand(command)
    }
}private fun handleCommand(raw: String) {
    val command = raw.lowercase(Locale.ROOT).trim()

    when {
        command.contains("youtube") ||
        command.contains("यूट्यूब") -> {
            val query = command
                .replace("youtube", "")
                .replace("यूट्यूब", "")
                .replace("search", "")
                .replace("खोजो", "")
                .replace("पर", "")
                .trim()

            if (query.isBlank()) {
                openUrl("https://www.youtube.com")
            } else {
                val encoded = URLEncoder.encode(query, "UTF-8")
                openUrl("https://www.youtube.com/results?search_query=$encoded")
            }
        }command.contains("google") ||
        command.contains("गूगल") ||
        command.startsWith("search ") ||
        command.startsWith("खोजो ") -> {
            val query = command
                .replace("google", "")
                .replace("गूगल", "")
                .replace("search", "")
                .replace("खोजो", "")
                .trim()

            val encoded = URLEncoder.encode(query, "UTF-8")
            openUrl("https://www.google.com/search?q=$encoded")
        }

        command.contains("chrome") ->
            openApp("com.android.chrome", "Chrome")

        command.contains("settings") ||
        command.contains("सेटिंग") ->
            openApp("com.android.settings", "Settings")else -> {
            status.text = "Command not recognized"
            speak("Sorry, I did not understand")
        }
    }
}

private fun openApp(packageName: String, name: String) {
    val launchIntent = packageManager.getLaunchIntentForPackage(packageName)

    if (launchIntent != null) {
        startActivity(launchIntent)
        status.text = "Opening $name"
    } else {
        status.text = "$name is not installed"
        speak("$name is not installed")
    }
}private fun openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        status.text = "Opening..."
    } catch (e: Exception) {
        status.text = "Could not open link"
    }
}

override fun onRequestPermissionsResult(
    requestCode: Int,
    permissions: Array<out String>,
    grantResults: IntArray
) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults)

    if (requestCode == AUDIO_PERMISSION &&
        grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
    ) {
        startVoiceInput()
    }
}

override fun onDestroy() {
    if (::tts.isInitialized) {
        tts.stop()
        tts.shutdown()
    }
    super.onDestroy()
}
}
