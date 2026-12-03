package ru.watercolor.academy

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val paper = Color.rgb(247, 242, 235)
    private val ink = Color.rgb(55, 48, 48)
    private val muted = Color.rgb(125, 112, 108)
    private val accent = Color.rgb(139, 91, 112)
    private lateinit var root: LinearLayout
    private lateinit var mixPreview: View
    private lateinit var mixLabel: TextView
    private lateinit var ratioLabel: TextView
    private lateinit var firstName: TextView
    private lateinit var secondName: TextView
    private var firstPigment = 0
    private var secondPigment = 2
    private var ratio = 50
    private val prefs by lazy { getSharedPreferences("academy_progress", MODE_PRIVATE) }

    private data class Lesson(val title: String, val subtitle: String, val duration: String, val body: String, val task: String)

    private val lessons = listOf(
        Lesson("Знакомство с акварелью", "Бумага, краски, кисти и вода", "20 мин",
            "Акварель строится на прозрачных слоях. Белизна бумаги создаёт самые светлые места, поэтому белые участки часто оставляют незакрашенными. Подготовь бумагу, две ёмкости с водой, салфетку и кисти.",
            "На отдельном листе сделай 5 мазков разной ширины и 5 пятен с разным количеством воды. Подпиши, что получилось."),
        Lesson("Цветовой круг", "Основные, составные и дополнительные цвета", "25 мин",
            "Начни с трёх основных цветов: жёлтого, красного и синего. Из пар получаются оранжевый, зелёный и фиолетовый. У разных пигментов характер отличается, поэтому один и тот же рецепт может давать разные результаты.",
            "Нарисуй цветовой круг на бумаге и заполни сектора реальными смесями из своего набора."),
        Lesson("Контроль воды", "Сухая, влажная и залитая кисть", "30 мин",
            "Количество воды меняет край мазка, прозрачность и растекание. Сначала научись замечать блеск поверхности бумаги: лужа, равномерный влажный блеск и почти сухая поверхность ведут себя по-разному.",
            "Сделай три одинаковых мазка: почти сухой кистью, влажной и сильно наполненной водой. Сравни края и насыщенность."),
        Lesson("Ровная заливка и градиент", "От насыщенного цвета к светлому", "35 мин",
            "Для ровной заливки держи влажный край и работай достаточно быстро, не возвращаясь многократно на подсыхающий участок. Для градиента постепенно добавляй чистую воду.",
            "Выполни две полосы: ровную заливку и плавный переход от тёмного к светлому."),
        Lesson("Мокрым по мокрому", "Мягкие переходы и атмосферные пятна", "35 мин",
            "Сначала равномерно увлажни бумагу чистой водой. Добавляй цвет, пока поверхность блестит, но на ней нет луж. Пигмент будет мягко расползаться. На степень растекания влияют бумага, вода и пигмент.",
            "Нарисуй мягкое небо с двумя облаками, используя не более трёх цветов."),
        Lesson("Мокрым по сухому", "Чёткие края и форма", "35 мин",
            "Наноси влажный мазок на сухую бумагу. Край будет заметнее и управляемее. Эта техника подходит для деталей, лепестков, стеблей и переднего плана.",
            "Нарисуй пять листьев разной формы, оставляя между ними чистые просветы."),
        Lesson("Прозрачные слои", "Лессировка без грязи", "40 мин",
            "Накладывай новый прозрачный слой только после полного высыхания предыдущего. Так можно углублять тон, строить тени и менять оттенок без плотного непрозрачного слоя.",
            "Напиши три перекрывающихся цветных прямоугольника, каждый раз дожидаясь высыхания."),
        Lesson("Первый ботанический этюд", "Листья, стебли и простая композиция", "45 мин",
            "Сначала изучи силуэт растения и направление роста. Лёгкий набросок делай без нажима. Начни с крупных светлых пятен, затем добавь средние тона и несколько акцентов.",
            "Напиши веточку с тремя листьями с натуры. Сфотографируй результат для личной галереи.")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = paper
        window.navigationBarColor = paper
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        buildScreen()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply { setBackgroundColor(paper); isFillViewport = true }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(30))
        }
        scroll.addView(root)
        setContentView(scroll)

        root.addView(text("WATERCOLOR  /  ART ACADEMY", 11, accent, true))
        root.addView(text("Твоя мастерская\nакварели", 31, ink, true).apply { setPadding(0, dp(8), 0, dp(5)) })
        root.addView(text("Профессиональное обучение. От первого мазка до собственной серии работ.", 15, muted))
        root.addView(space(18))
        root.addView(heroCard())
        root.addView(sectionTitle("ТВОЯ ПРОГРАММА", "Первые шаги"))
        root.addView(text("Уроки выстроены последовательно. Читай объяснение, выполняй упражнение настоящими красками и отмечай завершённое.", 14, muted))
        lessons.forEachIndexed { index, lesson -> root.addView(lessonCard(index, lesson)) }
        root.addView(sectionTitle("ЦВЕТОВАЯ ЛАБОРАТОРИЯ", "Исследуй смешивание"))
        root.addView(text("Выбери два пигмента и меняй пропорцию. Экранная смесь учебная и приблизительная: окончательный оттенок проверяй на бумаге своими красками.", 13, muted))
        root.addView(mixerCard())
        root.addView(sectionTitle("ПРАКТИКА", "Как заниматься эффективно"))
        root.addView(infoCard("01  Наблюдай", "Смотри на предмет, а не на условный символ. Замечай силуэт, свет, тень и отношения цветов."))
        root.addView(infoCard("02  Делай пробы", "Перед картиной проверяй оттенок, влажность кисти и поведение пигмента на обрезке той же бумаги."))
        root.addView(infoCard("03  Веди дневник", "Фотографируй этюды при дневном свете и записывай краски, бумагу и приёмы. Так виден реальный прогресс."))
        root.addView(space(12))
        root.addView(text("Версия 0.1.0  •  Учебная основа работает офлайн", 12, muted).apply { gravity = Gravity.CENTER })
    }

    private fun heroCard(): View {
        val box = card()
        box.addView(text("ПЛАН НА 12 НЕДЕЛЬ", 11, Color.WHITE, true))
        box.addView(text("От основ к самостоятельной работе", 21, Color.WHITE, true).apply { setPadding(0, dp(8), 0, dp(8)) })
        val done = lessons.indices.count { prefs.getBoolean("lesson_$it", false) }
        box.addView(text("Выполнено первых уроков: $done из ${lessons.size}", 13, Color.rgb(250, 235, 239)))
        val bar = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = lessons.size
            progress = done
            progressTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.argb(65, 255, 255, 255))
        }
        box.addView(bar, LinearLayout.LayoutParams(-1, dp(7)).apply { topMargin = dp(12) })
        box.background = rounded(accent, 22)
        return box
    }

    private fun lessonCard(index: Int, lesson: Lesson): View {
        val done = prefs.getBoolean("lesson_$index", false)
        val box = card()
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val number = text("%02d".format(index + 1), 17, accent, true)
        row.addView(number, LinearLayout.LayoutParams(dp(42), -2))
        val titles = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        titles.addView(text(lesson.title, 16, ink, true))
        titles.addView(text(lesson.subtitle, 12, muted))
        row.addView(titles)
        row.addView(text(if (done) "✓" else lesson.duration, 12, if (done) Color.rgb(55, 125, 92) else muted, true))
        box.addView(row)
        box.setOnClickListener { showLesson(index, lesson) }
        return box
    }

    private fun showLesson(index: Int, lesson: Lesson) {
        val completed = prefs.getBoolean("lesson_$index", false)
        AlertDialog.Builder(this)
            .setTitle(lesson.title)
            .setMessage("${lesson.body}\n\nПРАКТИЧЕСКОЕ ЗАДАНИЕ\n${lesson.task}\n\nПосле выполнения отметь урок как завершённый. Не торопись: в акварели важны наблюдение и контроль воды.")
            .setPositiveButton(if (completed) "Отметить заново" else "Урок выполнен") { _, _ ->
                prefs.edit().putBoolean("lesson_$index", !completed).apply()
                buildScreen()
            }
            .setNegativeButton("Вернуться", null)
            .show()
    }

    private fun mixerCard(): View {
        val box = card()
        firstName = text("", 13, ink, true)
        secondName = text("", 13, ink, true)
        box.addView(text("ПЕРВЫЙ ПИГМЕНТ", 10, muted, true))
        box.addView(firstName)
        box.addView(pigmentChoices(true))
        box.addView(space(8))
        box.addView(text("ВТОРОЙ ПИГМЕНТ", 10, muted, true))
        box.addView(secondName)
        box.addView(pigmentChoices(false))
        ratioLabel = text("", 12, muted, true)
        box.addView(ratioLabel)
        val seek = SeekBar(this).apply {
            max = 100
            progress = ratio
            progressTintList = android.content.res.ColorStateList.valueOf(accent)
            thumbTintList = android.content.res.ColorStateList.valueOf(accent)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) { ratio = value; updateMix() }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        box.addView(seek)
        mixPreview = View(this).apply { background = rounded(Color.GRAY, 14) }
        box.addView(mixPreview, LinearLayout.LayoutParams(-1, dp(74)).apply { topMargin = dp(8) })
        mixLabel = text("", 12, muted)
        box.addView(mixLabel)
        updateMix()
        return box
    }

    private fun pigmentChoices(first: Boolean): View {
        val wrap = android.widget.HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(7), 0, dp(7)) }
        PigmentMixer.pigments.forEachIndexed { index, pigment ->
            val swatch = TextView(this).apply {
                text = "   "
                background = rounded(Color.parseColor(pigment.hex), 10)
                contentDescription = pigment.name
                setPadding(dp(12), dp(9), dp(12), dp(9))
                setOnClickListener {
                    if (first) firstPigment = index else secondPigment = index
                    updateMix()
                }
            }
            row.addView(swatch, LinearLayout.LayoutParams(dp(48), dp(36)).apply { marginEnd = dp(8) })
        }
        wrap.addView(row)
        return wrap
    }

    private fun updateMix() {
        if (!::mixPreview.isInitialized) return
        val a = PigmentMixer.pigments[firstPigment]
        val b = PigmentMixer.pigments[secondPigment]
        val color = PigmentMixer.mix(a.hex, b.hex, ratio / 100f)
        mixPreview.setBackground(rounded(color, 14))
        firstName.text = "${a.name} · ${a.note}"
        secondName.text = "${b.name} · ${b.note}"
        ratioLabel.text = "Пропорция: ${ratio}% первого / ${100 - ratio}% второго"
        mixLabel.text = "Приближённый экранный цвет  •  #%06X".format(0xFFFFFF and color)
    }

    private fun infoCard(title: String, body: String): View {
        val box = card()
        box.addView(text(title, 16, ink, true))
        box.addView(text(body, 13, muted).apply { setPadding(0, dp(5), 0, 0) })
        return box
    }

    private fun sectionTitle(kicker: String, title: String): View {
        val group = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(22), 0, dp(8)) }
        group.addView(text(kicker, 10, accent, true))
        group.addView(text(title, 22, ink, true))
        return group
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(15), dp(16), dp(15))
        background = rounded(Color.WHITE, 18)
        elevation = dp(1).toFloat()
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(9) }
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        includeFontPadding = true
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(height)) }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
