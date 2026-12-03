package ru.watercolor.academy

import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.roundToInt

/**
 * Educational approximation of subtractive watercolor mixing.
 * Screen RGB is not a physical pigment model; exact results depend on real paint brands,
 * paper, concentration, granulation and lighting.
 */
object PigmentMixer {
    data class Pigment(
        val name: String,
        val hex: String,
        val note: String,
        val transparency: String,
        val granulation: String,
        val staining: String
    )

    val pigments = listOf(
        Pigment("Лимонная жёлтая", "#F3D34A", "Холодный жёлтый", "Обычно полупрозрачная", "Обычно слабая", "От низкой до средней"),
        Pigment("Кадмий жёлтый", "#F5A623", "Тёплый жёлтый", "Обычно укрывистая", "Обычно слабая", "Средняя"),
        Pigment("Ультрамарин", "#344A9A", "Тёплый синий", "Прозрачный или полупрозрачный", "Выраженная", "Средняя"),
        Pigment("Фтало-синий", "#168C9A", "Холодный синий", "Прозрачный", "Обычно слабая", "Высокая"),
        Pigment("Ализариновый", "#9D294B", "Холодный красный", "Прозрачный", "Обычно слабая", "Высокая"),
        Pigment("Кадмий красный", "#D94B3D", "Тёплый красный", "Обычно укрывистый", "Обычно слабая", "Средняя"),
        Pigment("Охра", "#B9823B", "Земляной пигмент", "Полупрозрачная или полуукрывистая", "Слабая или средняя", "Низкая или средняя"),
        Pigment("Сиена жжёная", "#8B4934", "Земляной пигмент", "Полупрозрачная", "Слабая или средняя", "Средняя")
    )

    /** Returns an opaque Android-compatible ARGB color without depending on Android APIs. */
    fun mix(firstHex: String, secondHex: String, firstPart: Float): Int {
        val t = firstPart.coerceIn(0f, 1f)
        val first = parseHex(firstHex)
        val second = parseHex(secondHex)

        fun channel(a: Int, b: Int): Int {
            if (t == 1f) return a
            if (t == 0f) return b
            val reflectanceA = (a / 255.0).coerceAtLeast(0.015)
            val reflectanceB = (b / 255.0).coerceAtLeast(0.015)
            val mixed = exp(ln(reflectanceA) * t + ln(reflectanceB) * (1.0 - t))
            return (mixed * 255.0).roundToInt().coerceIn(0, 255)
        }

        val red = channel((first shr 16) and 0xFF, (second shr 16) and 0xFF)
        val green = channel((first shr 8) and 0xFF, (second shr 8) and 0xFF)
        val blue = channel(first and 0xFF, second and 0xFF)
        return (0xFF shl 24) or (red shl 16) or (green shl 8) or blue
    }

    data class Component(val hex: String, val parts: Float)

    /**
     * Multi-pigment educational approximation. Parts are relative pigment amounts.
     * Water dilution moves the estimated reflectance toward white; this is not a
     * calibrated physical watercolor simulation.
     */
    fun mixMany(components: List<Component>, dilution: Float = 0f): Int {
        require(components.isNotEmpty()) { "At least one pigment is required" }
        require(components.all { it.parts.isFinite() && it.parts >= 0f }) {
            "Pigment parts must be finite and non-negative"
        }
        val total = components.sumOf { it.parts.toDouble() }
        require(total > 0.0 && total.isFinite()) { "Total pigment parts must be greater than zero" }
        require(dilution.isFinite()) { "Dilution must be finite" }
        val water = dilution.coerceIn(0f, 1f).toDouble()
        val parsed = components.map { parseHex(it.hex) to it.parts.toDouble() }.filter { it.second > 0.0 }

        fun channel(shift: Int): Int {
            val reflectance = parsed.sumOf { (color, weight) ->
                val value = (((color shr shift) and 0xFF) / 255.0).coerceAtLeast(0.015)
                ln(value) * (weight / total)
            }.let { exp(it) }
            val diluted = reflectance + (1.0 - reflectance) * water
            return (diluted * 255.0).roundToInt().coerceIn(0, 255)
        }

        return (0xFF shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
    }

    private fun parseHex(value: String): Int {
        val normalized = value.removePrefix("#")
        require(normalized.length == 6 && normalized.all { it.digitToIntOrNull(16) != null }) {
            "Pigment color must be a six-digit hex value"
        }
        return normalized.toLong(16).toInt()
    }
}
