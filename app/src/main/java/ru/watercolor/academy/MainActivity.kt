package ru.watercolor.academy

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.text.InputType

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
    private val galleryPrefs by lazy { getSharedPreferences("academy_gallery", MODE_PRIVATE) }
    private val requestArtwork = 2026

    private val lessons = AcademyCurriculum.lessons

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
        root.addView(sectionTitle("ТВОЯ ПРОГРАММА", "12 недель академической практики"))
        root.addView(text("Уроки выстроены последовательно. Читай объяснение, выполняй упражнение настоящими красками и отмечай завершённое.", 14, muted))
        lessons.forEachIndexed { index, lesson -> root.addView(lessonCard(index, lesson)) }
        root.addView(sectionTitle("ЦВЕТОВАЯ ЛАБОРАТОРИЯ", "Исследуй смешивание"))
        root.addView(text("Выбери два пигмента и меняй пропорцию. Экранная смесь учебная и приблизительная: окончательный оттенок проверяй на бумаге своими красками.", 13, muted))
        root.addView(mixerCard())
        root.addView(sectionTitle("ПРАКТИКА", "Как заниматься эффективно"))
        root.addView(infoCard("01  Наблюдай", "Смотри на предмет, а не на условный символ. Замечай силуэт, свет, тень и отношения цветов."))
        root.addView(infoCard("02  Делай пробы", "Перед картиной проверяй оттенок, влажность кисти и поведение пигмента на обрезке той же бумаги."))
        root.addView(infoCard("03  Веди дневник", "Фотографируй этюды при дневном свете и записывай краски, бумагу и приёмы. Так виден реальный прогресс."))
        root.addView(sectionTitle("ТВОИ РАБОТЫ", "Галерея и дневник художника"))
        root.addView(galleryCard())
        root.addView(journalCard())
        root.addView(space(12))
        root.addView(text("Версия 0.1.0  •  Учебная основа работает офлайн", 12, muted).apply { gravity = Gravity.CENTER })
    }

    private fun heroCard(): View {
        val box = card()
        box.addView(text("ПЛАН НА 12 НЕДЕЛЬ", 11, Color.WHITE, true))
        box.addView(text("От основ к самостоятельной работе", 21, Color.WHITE, true).apply { setPadding(0, dp(8), 0, dp(8)) })
        val done = lessons.indices.count { prefs.getBoolean("lesson_$it", false) }
        box.addView(text("Выполнено занятий: $done из ${lessons.size}", 13, Color.rgb(250, 235, 239)))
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

    private fun lessonCard(index: Int, lesson: AcademyLesson): View {
        val done = prefs.getBoolean("lesson_$index", false)
        val box = card()
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val number = text("%02d".format(index + 1), 17, accent, true)
        row.addView(number, LinearLayout.LayoutParams(dp(42), -2))
        val titles = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        titles.addView(text(lesson.title, 16, ink, true))
        titles.addView(text("Неделя ${lesson.week} · ${lesson.subtitle}", 12, muted))
        row.addView(titles)
        row.addView(text(if (done) "✓" else lesson.duration, 12, if (done) Color.rgb(55, 125, 92) else muted, true))
        box.addView(row)
        box.setOnClickListener { showLesson(index, lesson) }
        return box
    }

    private fun showLesson(index: Int, lesson: AcademyLesson) {
        val completed = prefs.getBoolean("lesson_$index", false)
        AlertDialog.Builder(this)
            .setTitle(lesson.title)
            .setMessage("${lesson.body}\n\nПРАКТИЧЕСКОЕ ЗАДАНИЕ\n${lesson.task}\n\nКРИТЕРИИ САМОПРОВЕРКИ\n${lesson.selfCheck}\n\nПосле выполнения отметь урок как завершённый. Не торопись: в акварели важны наблюдение и контроль воды.")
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

    private fun galleryCard(): View {
        val box = card()
        box.addView(text("Локальная галерея этюдов", 16, ink, true))
        box.addView(text("Фотографии остаются на устройстве. Для добавления выбери снимок своей работы.", 13, muted).apply { setPadding(0, dp(5), 0, dp(8)) })
        val add = Button(this).apply {
            text = "Добавить фотографию работы"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "image/*"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                }
                startActivityForResult(intent, requestArtwork)
            }
        }
        box.addView(add)
        val images = galleryPrefs.getStringSet("artworks", emptySet())?.toList().orEmpty()
        if (images.isEmpty()) {
            box.addView(text("Пока нет сохранённых работ. Добавь первый этюд после практики.", 12, muted))
        } else {
            val strip = android.widget.HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            images.forEach { raw ->
                val preview = ImageView(this).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    try { setImageURI(Uri.parse(raw)) } catch (_: Exception) { setBackgroundColor(Color.LTGRAY) }
                    setOnClickListener {
                        val large = ImageView(this@MainActivity).apply {
                            setImageURI(Uri.parse(raw))
                            adjustViewBounds = true
                            scaleType = ImageView.ScaleType.FIT_CENTER
                        }
                        AlertDialog.Builder(this@MainActivity)
                            .setView(large)
                            .setPositiveButton("Закрыть", null)
                            .setNegativeButton("Удалить из галереи") { _, _ ->
                                val updated = images.toMutableSet().apply { remove(raw) }
                                galleryPrefs.edit().putStringSet("artworks", updated).apply()
                                buildScreen()
                            }
                            .show()
                    }
                }
                row.addView(preview, LinearLayout.LayoutParams(dp(116), dp(142)).apply { marginEnd = dp(9) })
            }
            strip.addView(row)
            box.addView(strip)
            box.addView(text("Сохранено работ: ${images.size}", 12, muted).apply { setPadding(0, dp(7), 0, 0) })
        }
        return box
    }

    private fun journalCard(): View {
        val box = card()
        box.addView(text("Заметки и рефлексия", 16, ink, true))
        val note = galleryPrefs.getString("journal_note", "").orEmpty()
        box.addView(text(if (note.isBlank()) "Записывай наблюдения: какие пигменты использовала, сколько было воды, что удалось и что стоит повторить." else note, 13, muted).apply { setPadding(0, dp(6), 0, dp(8)) })
        box.addView(Button(this).apply {
            text = "Записать заметку"
            setOnClickListener {
                val editor = EditText(this@MainActivity).apply {
                    inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                    minLines = 4
                    setText(galleryPrefs.getString("journal_note", "").orEmpty())
                    hint = "Материалы, наблюдения, ошибки и следующий шаг…"
                }
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Дневник художника")
                    .setView(editor)
                    .setPositiveButton("Сохранить") { _, _ ->
                        galleryPrefs.edit().putString("journal_note", editor.text.toString().trim()).apply()
                        buildScreen()
                    }
                    .setNegativeButton("Отмена", null)
                    .show()
            }
        })
        return box
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != requestArtwork || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (_: SecurityException) {
            // Некоторые провайдеры не поддерживают постоянный доступ; URI всё равно сохраняется.
        }
        val saved = galleryPrefs.getStringSet("artworks", emptySet())?.toMutableSet() ?: mutableSetOf()
        saved.add(uri.toString())
        galleryPrefs.edit().putStringSet("artworks", saved).apply()
        buildScreen()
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
