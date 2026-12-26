package com.example.myapp

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) {
            tts.language = Locale.US
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(30, 60, 30, 30)

        status = TextView(this)
        status.text = "JARVIS Ready"
        status.textSize = 24f
        layout.addView(status)val button = Button(this)
        button.text = "TALK TO JARVIS"
        button.setOnClickListener { listen() }
        layout.addView(button)

        setContentView(layout)
    }

    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")

        try {
            startActivityForResult(intent, 100)
        } catch (e: Exception) {
            status.text = "Speech recognition unavailable"
        }
    }override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val command = data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()

            status.text = command
            handleCommand(command.lowercase(Locale.ROOT))
        }
    }

    private fun handleCommand(command: String) {
        when {
            command.contains("youtube") -> openApp(
                "com.google.android.youtube", "Opening YouTube"
            )
            command.contains("chrome") -> openApp(
                "com.android.chrome", "Opening Chrome"
            )
            command.contains("settings") -> {
                startActivity(
                    Intent(android.provider.Settings.ACTION_SETTINGS)
                )
                speak("Opening settings")
            }
            else -> speak("Sorry, I don't understand that command")
        }
    }override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val command = data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()

            status.text = command
            handleCommand(command.lowercase(Locale.ROOT))
        }
    }

    private fun handleCommand(command: String) {
        when {
            command.contains("youtube") -> openApp(
                "com.google.android.youtube", "Opening YouTube"
            )
            command.contains("chrome") -> openApp(
                "com.android.chrome", "Opening Chrome"
            )
            command.contains("settings") -> {
                startActivity(
                    Intent(android.provider.Settings.ACTION_SETTINGS)
                )
                speak("Opening settings")
            }
            else -> speak("Sorry, I don't understand that command")
        }
    }private fun openApp(packageName: String, message: String) {
        val launchIntent =
            packageManager.getLaunchIntentForPackage(packageName)

        if (launchIntent != null) {
            startActivity(launchIntent)
            speak(message)
        } else {
            speak("App not found")
        }
    }

    private fun speak(message: String) {
        tts.speak(
            message,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "jarvis"
        )
    }

    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}
