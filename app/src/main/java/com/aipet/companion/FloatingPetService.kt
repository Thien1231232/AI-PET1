package com.aipet.companion

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import android.widget.ImageView
import android.widget.Toast
import android.speech.tts.TextToSpeech
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.abs

class FloatingPetService : Service() {
    private lateinit var windowManager: WindowManager
    private var petView: ImageView? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()
    private var petTts: TextToSpeech? = null
    private var lastX = 0
    private var lastY = 0
    private var startX = 0
    private var startY = 0
    private var startTouchX = 0f
    private var startTouchY = 0f

    private val idleTask = object : Runnable {
        override fun run() {
            // Natural proactive greeting: only while the floating pet is enabled.
            executor.execute {
                try {
                    val reply = AIClient.proactive()
                    mainHandler.post {
                        petView?.text = PetMood.face(reply.emotion)
                        showThought(reply.text)
                        if (reply.text.isNotBlank()) {
                            Toast.makeText(this@FloatingPetService, reply.text, Toast.LENGTH_LONG).show()
                            petTts?.speak(reply.text, TextToSpeech.QUEUE_FLUSH, null, "aipet_proactive")
                        }
                    }
                } catch (_: Exception) {
                    // Keep the pet quiet if Termux is unavailable.
                }
            }
            mainHandler.postDelayed(this, 30 * 60 * 1000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        running = true
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        petTts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                petTts?.language = Locale("vi", "VN")
            }
        }
        val bubble = ImageView(this).apply {
            setImageResource(R.drawable.ai_pet_mascot)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(94, 117, 245))
                setStroke(3, Color.WHITE)
            }
            clipToOutline = true
            elevation = 10f
            contentDescription = "AI PET - chạm để trò chuyện"
        }
        petView = bubble
        val params = WindowManager.LayoutParams(
            68, 68,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 30
            y = 220
        }

        bubble.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    startTouchX = event.rawX
                    startTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - startTouchX).toInt()
                    params.y = startY + (event.rawY - startTouchY).toInt()
                    windowManager.updateViewLayout(view, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val moved = abs(event.rawX - startTouchX) > 10 || abs(event.rawY - startTouchY) > 10
                    if (!moved) {
                        val open = Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        startActivity(open)
                    }
                    true
                }
                else -> false
            }
        }

        windowManager.addView(bubble, params)
        mainHandler.postDelayed(idleTask, 10 * 60 * 1000L)
    }

    private fun showThought(message: String) {
        // Short spoken greeting via Android TTS is added in the chat screen;
        // bubble mood changes here, without opening another window unexpectedly.
        petView?.contentDescription = message
    }

    override fun onDestroy() {
        running = false
        mainHandler.removeCallbacks(idleTask)
        petView?.let {
            try { windowManager.removeView(it) } catch (_: Exception) {}
        }
        petView = null
        executor.shutdownNow()
        petTts?.stop()
        petTts?.shutdown()
        petTts = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        @Volatile var running: Boolean = false
            private set
    }
}
