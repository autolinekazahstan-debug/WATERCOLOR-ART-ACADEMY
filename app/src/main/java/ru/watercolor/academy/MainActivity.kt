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
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.text.InputType
import org.json.JSONArray
import org.json.JSONObject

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
    private lateinit var triMixPreview: View
    private lateinit var triMixLabel: TextView
    private lateinit var triRatioLabel: TextView
    private lateinit var triWaterLabel: TextView
    private var triPigments = intArrayOf(0, 2, 6)
    private var triParts = intArrayOf(40, 35, 25)
    private var waterDilution = 20
    private var firstPigment = 0
    private var secondPigment = 2
    private var ratio = 50
    private val prefs by lazy { getSharedPreferences("academy_progress", MODE_PRIVATE) }
    private val galleryPrefs by lazy { getSharedPreferences("academy_gallery", MODE_PRIVATE) }
    private val labPrefs by lazy { getSharedPreferences("academy_lab", MODE_PRIVATE) }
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
        root.addView(triPigmentCard())
        root.addView(pigmentCatalogCard())
        root.addView(sectionTitle("ПРАКТИЧЕСКИЕ ПРОЕКТЫ", "Работа от натуры к авторской серии"))
        root.addView(projectsCard())
        root.addView(sectionTitle("МЕТОДИЧЕСКИЙ ПОМОЩНИК", "Подсказки преподавателя офлайн"))
        root.addView(teacherAssistantCard())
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

    private fun triPigmentCard(): View {
        val box = card()
        box.addView(text("РАСШИРЕННАЯ СМЕСЬ", 11, accent, true))
        box.addView(text("Три пигмента и разбавление водой", 17, ink, true).apply { setPadding(0, dp(4), 0, dp(6)) })
        box.addView(text("Доли задают относительное количество краски. Вода осветляет цифровую пробу; реальная акварель зависит от пигмента, бумаги и техники.", 12, muted))
        val pigments = PigmentMixer.pigments
        repeat(3) { slot ->
            box.addView(text("ПИГМЕНТ ${slot + 1}", 10, muted, true).apply { setPadding(0, dp(10), 0, 0) })
            val spinner = Spinner(this)
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, pigments.map { it.name }).apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
            spinner.adapter = adapter
            spinner.setSelection(triPigments[slot].coerceIn(pigments.indices))
            spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                    triPigments[slot] = position
                    updateTriMix()
                }
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            }
            box.addView(spinner)
            val amount = TextView(this).apply { textSize = 12f; setTextColor(muted) }
            amount.text = "Количество: ${triParts[slot]} условных частей"
            box.addView(amount)
            val bar = SeekBar(this).apply {
                max = 100
                progress = triParts[slot]
                progressTintList = android.content.res.ColorStateList.valueOf(accent)
                thumbTintList = android.content.res.ColorStateList.valueOf(accent)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) {
                        triParts[slot] = value
                        amount.text = "Количество: $value условных частей"
                        updateTriMix()
                    }
                    override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                    override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                })
            }
            box.addView(bar)
        }
        triWaterLabel = text("", 12, muted, true).apply { setPadding(0, dp(8), 0, 0) }
        box.addView(triWaterLabel)
        box.addView(SeekBar(this).apply {
            max = 100
            progress = waterDilution
            progressTintList = android.content.res.ColorStateList.valueOf(accent)
            thumbTintList = android.content.res.ColorStateList.valueOf(accent)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) {
                    waterDilution = value
                    updateTriMix()
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        })
        triRatioLabel = text("", 12, muted, true).apply { setPadding(0, dp(8), 0, 0) }
        box.addView(triRatioLabel)
        triMixPreview = View(this).apply { background = rounded(Color.WHITE, 14) }
        box.addView(triMixPreview, LinearLayout.LayoutParams(-1, dp(70)).apply { topMargin = dp(8) })
        triMixLabel = text("", 12, muted).apply { setPadding(0, dp(5), 0, dp(8)) }
        box.addView(triMixLabel)
        box.addView(Button(this).apply {
            text = "Сохранить рецепт смеси"
            setOnClickListener { saveTriRecipe() }
        })
        box.addView(savedTriRecipesView())
        updateTriMix()
        return box
    }

    private fun updateTriMix() {
        if (!::triMixPreview.isInitialized) return
        val selected = triPigments.indices.map { slot ->
            PigmentMixer.Component(PigmentMixer.pigments[triPigments[slot]].hex, triParts[slot].toFloat())
        }
        val color = try {
            PigmentMixer.mixMany(selected, waterDilution / 100f)
        } catch (_: IllegalArgumentException) {
            Color.WHITE
        }
        triMixPreview.setBackground(rounded(color, 14))
        triWaterLabel.text = "Разбавление водой: $waterDilution%"
        triRatioLabel.text = "Доли пигментов: ${triParts.joinToString(" : ")}"
        triMixLabel.text = if (triParts.all { it == 0 }) "Добавь хотя бы одну долю пигмента" else
            "Учебное приближение  •  #%06X".format(0xFFFFFF and color)
    }

    private fun saveTriRecipe() {
        if (triParts.all { it == 0 }) {
            AlertDialog.Builder(this).setMessage("Укажи количество хотя бы одного пигмента.").setPositiveButton("Понятно", null).show()
            return
        }
        val nameInput = EditText(this).apply {
            hint = "Например, приглушённый зелёный"
            setSingleLine(true)
        }
        AlertDialog.Builder(this)
            .setTitle("Название рецепта")
            .setView(nameInput)
            .setPositiveButton("Сохранить") { _, _ ->
                val name = nameInput.text.toString().trim().ifBlank { "Моя смесь" }
                val recipes = readTriRecipes()
                recipes.put(JSONObject().apply {
                    put("name", name)
                    put("pigments", JSONArray(triPigments.toList()))
                    put("parts", JSONArray(triParts.toList()))
                    put("water", waterDilution)
                })
                labPrefs.edit().putString("tri_recipes", recipes.toString()).apply()
                buildScreen()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun readTriRecipes(): JSONArray = try {
        JSONArray(labPrefs.getString("tri_recipes", "[]"))
    } catch (_: Exception) {
        JSONArray()
    }

    private fun savedTriRecipesView(): View {
        val group = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        group.addView(text("СОХРАНЁННЫЕ РЕЦЕПТЫ", 10, accent, true).apply { setPadding(0, dp(14), 0, dp(5)) })
        val recipes = readTriRecipes()
        if (recipes.length() == 0) {
            group.addView(text("Здесь появятся твои проверенные сочетания и пропорции.", 12, muted))
            return group
        }
        for (index in 0 until recipes.length()) {
            val recipe = recipes.optJSONObject(index) ?: continue
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val name = text(recipe.optString("name", "Моя смесь"), 13, ink, true)
            row.addView(name, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(Button(this).apply {
                text = "Загрузить"
                setOnClickListener {
                    val p = recipe.optJSONArray("pigments") ?: JSONArray()
                    val parts = recipe.optJSONArray("parts") ?: JSONArray()
                    if (p.length() == 3 && parts.length() == 3) {
                        for (slot in 0..2) {
                            triPigments[slot] = p.optInt(slot).coerceIn(PigmentMixer.pigments.indices)
                            triParts[slot] = parts.optInt(slot).coerceIn(0, 100)
                        }
                        waterDilution = recipe.optInt("water", 0).coerceIn(0, 100)
                        buildScreen()
                    }
                }
            })
            row.addView(Button(this).apply {
                text = "Удалить"
                setOnClickListener {
                    val updated = JSONArray()
                    for (i in 0 until recipes.length()) if (i != index) updated.put(recipes.get(i))
                    labPrefs.edit().putString("tri_recipes", updated.toString()).apply()
                    buildScreen()
                }
            })
            group.addView(row)
        }
        return group
    }

    private fun teacherAssistantCard(): View {
        val box = card()
        box.addView(text("Выбери тему, чтобы получить объяснение, последовательность упражнения и вопросы для самопроверки.", 13, muted))
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, TeacherGuide.topics.map { it.title }).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        box.addView(spinner)
        box.addView(Button(this).apply {
            text = "Получить методическую подсказку"
            setOnClickListener {
                val topic = TeacherGuide.topics[spinner.selectedItemPosition]
                val practice = topic.practice.mapIndexed { index, item -> "${index + 1}. $item" }.joinToString("\n")
                val questions = topic.reviewQuestions.joinToString("\n") { "• $it" }
                val message = "${topic.explanation}\n\nПРАКТИКА\n$practice\n\nТИПИЧНЫЕ ОШИБКИ\n${topic.commonMistakes}\n\nВОПРОСЫ ДЛЯ РЕФЛЕКСИИ\n$questions"
                AlertDialog.Builder(this@MainActivity)
                    .setTitle(topic.title)
                    .setMessage(message)
                    .setPositiveButton("Понятно", null)
                    .show()
            }
        })
        box.addView(text("Справочник работает без интернета. Он даёт методические ориентиры, но не анализирует фотографию и не заменяет обратную связь преподавателя.", 11, muted).apply {
            setPadding(0, dp(8), 0, 0)
        })
        return box
    }

    private fun projectsCard(): View {
        val group = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        group.addView(text("Шесть последовательных проектов дополняют учебные занятия. Каждый выполняется настоящими материалами на акварельной бумаге.", 13, muted))
        PracticeProjects.all.forEachIndexed { index, project ->
            val completed = prefs.getBoolean("project_$index", false)
            val item = card()
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val number = text("%02d".format(index + 1), 16, accent, true)
            row.addView(number, LinearLayout.LayoutParams(dp(38), -2))
            val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
            labels.addView(text(project.title, 15, ink, true))
            labels.addView(text(project.focus, 11, muted))
            row.addView(labels)
            row.addView(text(if (completed) "✓" else "Открыть", 12, if (completed) Color.rgb(55, 125, 92) else accent, true))
            item.addView(row)
            item.setOnClickListener { showProject(index, project) }
            group.addView(item)
        }
        val completed = PracticeProjects.all.indices.count { prefs.getBoolean("project_$it", false) }
        group.addView(text("Завершено проектов: $completed из ${PracticeProjects.all.size}", 12, muted).apply {
            setPadding(dp(4), dp(8), 0, 0)
        })
        return group
    }

    private fun showProject(index: Int, project: PracticeProject) {
        val completed = prefs.getBoolean("project_$index", false)
        val stages = project.stages.mapIndexed { step, value -> "${step + 1}. $value" }.joinToString("\n")
        val message = "ЦЕЛЬ\n${project.objective}\n\nМАТЕРИАЛЫ\n${project.materials}\n\nПОСЛЕДОВАТЕЛЬНОСТЬ\n$stages\n\nСАМОПРОВЕРКА\n${project.selfCheck}"
        AlertDialog.Builder(this)
            .setTitle(project.title)
            .setMessage(message)
            .setPositiveButton(if (completed) "Снять отметку" else "Проект выполнен") { _, _ ->
                prefs.edit().putBoolean("project_$index", !completed).apply()
                buildScreen()
            }
            .setNegativeButton("Вернуться", null)
            .show()
    }

    private fun pigmentCatalogCard(): View {
        val box = card()
        box.addView(text("СПРАВОЧНИК ПИГМЕНТОВ", 11, accent, true))
        box.addView(text("Свойства зависят от производителя и конкретного пигмента", 15, ink, true).apply {
            setPadding(0, dp(4), 0, dp(6))
        })
        box.addView(text("Характеристики ниже ориентировочные. Сверяй индекс Colour Index и маркировку на тубе, а затем проверяй краску на своей бумаге.", 12, muted))
        PigmentMixer.pigments.forEach { pigment ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(10), 0, dp(10))
            }
            val swatch = View(this).apply { background = rounded(Color.parseColor(pigment.hex), 9) }
            row.addView(swatch, LinearLayout.LayoutParams(dp(42), dp(42)).apply { marginEnd = dp(12) })
            val details = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            details.addView(text(pigment.name, 14, ink, true))
            details.addView(text(pigment.note, 11, muted))
            details.addView(text("Прозрачность: ${pigment.transparency}", 11, muted))
            details.addView(text("Грануляция: ${pigment.granulation} · Окрашивание: ${pigment.staining}", 11, muted))
            row.addView(details, LinearLayout.LayoutParams(0, -2, 1f))
            box.addView(row)
        }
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
