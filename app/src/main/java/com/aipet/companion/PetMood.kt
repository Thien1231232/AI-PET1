package com.aipet.companion

object PetMood {
    fun face(emotion: String): String = when (emotion.lowercase()) {
        "happy" -> "😊"
        "curious" -> "🤔"
        "sad" -> "🥺"
        "sleepy" -> "😴"
        "talking" -> "💬"
        else -> "🐾"
    }
}
