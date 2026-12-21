package com.aipet.companion

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var log: LinearLayout
    private lateinit var input: EditText
    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private val voiceRequest = 701

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
        addLine("AI PET", "Chào bạn! Mình đang ở đây. Nhớ mở máy chủ AI trong Termux nhé 🐾")
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 16)
            setBackgroundColor(Color.rgb(247, 249, 255))
        }

        val title = TextView(this).apply {
            text = "🐾  AI PET"
            textSize = 26f
            setTextColor(Color.rgb(35, 48, 75))
            typeface = Typeface.DEFAULT_BOLD
        }
        page.addView(title)

        val subtitle = TextView(this).apply {
            text = "Người bạn AI đồng hành"
            textSize = 14f
            setTextColor(Color.DKGRAY)
        }
        page.addView(subtitle)

        val overlayButton = Button(this).apply {
            text = "Bật / tắt linh vật nổi"
            setOnClickListener { toggleFloatingPet() }
        }
        page.addView(overlayButton)

        val scroll = ScrollView(this)
        log = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(log)
        page.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        input = EditText(this).apply {
            hint = "Nói gì đó với mình..."
            textSize = 16f
            isSingleLine = false
            minLines = 1
            maxLines = 3
        }
        controls.addView(input, LinearLayout.LayoutParams(0, -2, 1f))

        val send = Button(this).apply {
            text = "Gửi"
            setOnClickListener { sendMessage() }
        }
        controls.addView(send)

        val mic = Button(this).apply {
            text = "🎙"
            setOnClickListener { startVoiceInput() }
        }
        controls.addView(mic)
        page.addView(controls)

        val speakHint = TextView(this).apply {
            text = "Máy chủ Termux: http://127.0.0.1:8765"
            textSize = 11f
            setTextColor(Color.GRAY)
            setPadding(0, 8, 0, 0)
        }
        page.addView(speakHint)

        setContentView(page)
    }

    private fun toggleFloatingPet() {
        if (!android.provider.Settings.canDrawOverlays(this)) {
            val intent = Intent(
                android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                android.net.Uri.parse("package:$packageName")
            )
            startActivity(intent)
            Toast.makeText(this, "Hãy bật quyền hiển thị trên ứng dụng khác cho AI PET.", Toast.LENGTH_LONG).show()
            return
        }
        val intent = Intent(this, FloatingPetService::class.java)
        if (FloatingPetService.running) stopService(intent) else startService(intent)
    }

    private fun sendMessage() {
        val message = input.text.toString().trim()
        if (message.isEmpty()) return
        input.setText("")
        addLine("Bạn", message)
        addLine("AI PET", "Đang nghĩ...")

        executor.execute {
            val reply = try {
                AIClient.chat(message)
            } catch (e: Exception) {
                PetReply("Mình chưa kết nối được Termux. Hãy kiểm tra brain.py nhé.", "sad")
            }
            runOnUiThread {
                if (log.childCount > 0) log.removeViewAt(log.childCount - 1)
                addLine("AI PET ${PetMood.face(reply.emotion)}", reply.text)
                if (ttsReady) tts.speak(reply.text, TextToSpeech.QUEUE_FLUSH, null, "aipet_reply")
            }
        }
    }

    private fun addLine(who: String, message: String) {
        val bubble = TextView(this).apply {
            text = "$who\n$message"
            textSize = 16f
            setTextColor(Color.rgb(35, 45, 65))
            setPadding(14, 12, 14, 12)
            background = GradientDrawable().apply {
                setColor(if (who.startsWith("Bạn")) Color.rgb(225, 238, 255) else Color.WHITE)
                cornerRadius = 22f
            }
        }
        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, 8, 0, 8)
        log.addView(bubble, params)
    }

    private fun startVoiceInput() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Thiết bị chưa hỗ trợ nhận diện giọng nói.", Toast.LENGTH_LONG).show()
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 702)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Hãy nói với AI PET")
        }
        startActivityForResult(intent, voiceRequest)
    }

    @Deprecated("Deprecated by Android, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == voiceRequest && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                input.setText(spoken)
                sendMessage()
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("vi", "VN")
            ttsReady = true
        }
    }

    override fun onDestroy() {
        executor.shutdown()
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
