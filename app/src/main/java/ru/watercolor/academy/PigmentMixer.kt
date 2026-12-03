package ru.watercolor.academy

import kotlin.math.roundToInt

/**
 * Educational approximation of subtractive watercolor mixing.
 * Screen RGB is not a physical pigment model; exact results depend on real paint brands,
 * paper, concentration, granulation and lighting.
 */
object PigmentMixer {
    data class Pigment(val name: String, val hex: String, val note: String)

    val pigments = listOf(
        Pigment("Лимонная жёлтая", "#F3D34A", "Холодный жёлтый"),
        Pigment("Кадмий жёлтый", "#F5A623", "Тёплый жёлтый"),
        Pigment("Ультрамарин", "#344A9A", "Тёплый синий"),
        Pigment("Фтало-синий", "#168C9A", "Холодный синий"),
        Pigment("Ализариновый", "#9D294B", "Холодный красный"),
        Pigment("Кадмий красный", "#D94B3D", "Тёплый красный"),
        Pigment("Охра", "#B9823B", "Земляной пигмент"),
        Pigment("Сиена жжёная", "#8B4934", "Земляной пигмент")
    )

    fun mix(firstHex: String, secondHex: String, firstPart: Float): Int {
        val t = firstPart.coerceIn(0f, 1f)
        val a = android.graphics.Color.parseColor(firstHex)
        val b = android.graphics.Color.parseColor(secondHex)
        fun channel(x: Int, y: Int): Int {
            val ax = x / 255.0
            val by = y / 255.0
            // Approximate reflectance multiplication with concentration weights.
            val reflectance = (ax.coerceAtLeast(0.015).pow(t) * by.coerceAtLeast(0.015).pow(1.0 - t))
            return (reflectance * 255.0).roundToInt().coerceIn(0, 255)
        }
        return android.graphics.Color.rgb(
            channel(android.graphics.Color.red(a), android.graphics.Color.red(b)),
            channel(android.graphics.Color.green(a), android.graphics.Color.green(b)),
            channel(android.graphics.Color.blue(a), android.graphics.Color.blue(b))
        )
    }

    private fun Double.pow(power: Float): Double = kotlin.math.exp(kotlin.math.ln(this) * power)
}
