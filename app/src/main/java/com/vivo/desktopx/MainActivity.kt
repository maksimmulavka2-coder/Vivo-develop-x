package com.vivo.desktopx

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(15, 23, 35)
    private val card = Color.rgb(27, 39, 55)
    private val accent = Color.rgb(117, 215, 231)
    private val white = Color.rgb(239, 246, 252)
    private val muted = Color.rgb(160, 178, 195)
    private lateinit var root: LinearLayout
    private lateinit var clock: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = Color.rgb(10, 16, 26)
        window.decorView.systemUiVisibility = 0
        buildHome()
    }

    private fun shape(color: Int, radius: Float = 22f): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = radius }

    private fun text(value: String, size: Float, color: Int = white, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun pad(view: View, l: Int = 16, t: Int = 12, r: Int = 16, b: Int = 12) {
        view.setPadding(dp(l), dp(t), dp(r), dp(b))
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun buildHome() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            pad(this, 16, 10, 16, 10)
        }
        val top = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }
        top.addView(text("VIVO  /  ", 13f, accent, true))
        top.addView(text("DESKTOP X", 13f, white, true))
        val spacer = View(this)
        top.addView(spacer, LinearLayout.LayoutParams(0, 1, 1f))
        top.addView(text("●  4G+   ▰", 12f, muted))
        root.addView(top, LinearLayout.LayoutParams(-1, dp(38)))

        val scroll = ScrollView(this).apply { clipToPadding = false }
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(31, 76, 94), Color.rgb(37, 48, 83), Color.rgb(35, 39, 58))
            ).also { it.cornerRadius = dp(26).toFloat() }
            pad(this, 20, 20, 20, 20)
        }
        hero.addView(text("ТВОЁ ПРОСТРАНСТВО", 11f, accent, true))
        clock = text("", 42f, white, true)
        hero.addView(clock)
        hero.addView(text(SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(Date()).replaceFirstChar { it.uppercase() }, 14f, muted))
        val heroActions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val quick = actionButton("Быстрые настройки") { showQuickPanel() }
        val apps = actionButton("Все приложения") { showAppDrawer() }
        heroActions.addView(quick, LinearLayout.LayoutParams(0, dp(44), 1f).apply { marginEnd = dp(8) })
        heroActions.addView(apps, LinearLayout.LayoutParams(0, dp(44), 1f))
        hero.addView(Space(this), LinearLayout.LayoutParams(1, dp(12)))
        hero.addView(heroActions)
        page.addView(hero, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(22) })

        page.addView(text("БЫСТРЫЙ ДОСТУП", 12f, muted, true), LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        val grid = GridLayout(this).apply { columnCount = 2 }
        val shortcuts = listOf(
            Triple("📁", "Файлы", Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*")),
            Triple("⚙", "Настройки Android", Intent(android.provider.Settings.ACTION_SETTINGS)),
            Triple("🌐", "Браузер", Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com"))),
            Triple("📷", "Камера", Intent("android.media.action.IMAGE_CAPTURE"))
        )
        shortcuts.forEach { item ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = shape(card, 18f)
                pad(this, 14, 15, 10, 15)
                isClickable = true
                isFocusable = true
                setOnClickListener { launchIntent(item.third) }
            }
            tile.addView(text(item.first, 25f))
            val label = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; pad(this, 10, 0, 0, 0) }
            label.addView(text(item.second, 14f, white, true))
            label.addView(text("Открыть", 11f, muted))
            tile.addView(label)
            val lp = GridLayout.LayoutParams().apply {
                width = 0; height = dp(78); columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(0, 0, dp(8), dp(8))
            }
            grid.addView(tile, lp)
        }
        page.addView(grid)
        page.addView(text("НЕДАВНО ИСПОЛЬЗОВАННЫЕ", 12f, muted, true), LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(12); bottomMargin = dp(10)
        })
        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(card, 18f); pad(this, 15, 14, 15, 14)
        }
        info.addView(text("Vivo Desktop X · Preview 0.1", 14f, white, true))
        info.addView(text("Портретный desktop-интерфейс для телефона. Нажми «Все приложения», чтобы открыть установленные приложения.", 12f, muted))
        page.addView(info)
        scroll.addView(page)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = shape(Color.rgb(23, 33, 48), 24f)
            pad(this, 8, 8, 8, 8)
        }
        listOf("⌂" to "Домой", "▦" to "Приложения", "⚙" to "Настройки").forEachIndexed { index, pair ->
            val button = TextView(this).apply {
                text = pair.first + "\n" + pair.second
                gravity = Gravity.CENTER
                textSize = 11f
                setTextColor(if (index == 0) accent else white)
                setOnClickListener {
                    when (index) {
                        0 -> buildHome()
                        1 -> showAppDrawer()
                        else -> launchIntent(Intent(android.provider.Settings.ACTION_SETTINGS))
                    }
                }
            }
            dock.addView(button, LinearLayout.LayoutParams(0, dp(52), 1f))
        }
        root.addView(dock, LinearLayout.LayoutParams(-1, dp(62)).apply { topMargin = dp(10) })
        setContentView(root)
        updateClock()
        clock.postDelayed(object : Runnable {
            override fun run() {
                if (!isFinishing) { updateClock(); clock.postDelayed(this, 30_000) }
            }
        }, 30_000)
    }

    private fun updateClock() {
        if (::clock.isInitialized) clock.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    private fun actionButton(label: String, action: () -> Unit) = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = 12f
        setTextColor(Color.rgb(12, 31, 43))
        typeface = Typeface.DEFAULT_BOLD
        background = shape(accent, 14f)
        setOnClickListener { action() }
    }

    private fun launchIntent(intent: Intent) {
        try { startActivity(intent) } catch (_: Exception) { Toast.makeText(this, "Не удалось открыть приложение", Toast.LENGTH_SHORT).show() }
    }

    private fun showQuickPanel() {
        val items = arrayOf("Настройки Android", "Wi-Fi и сеть", "Bluetooth", "Экран и яркость", "Звук")
        AlertDialog.Builder(this).setTitle("Быстрые настройки").setItems(items) { _, which ->
            val intent = when (which) {
                1 -> Intent(android.provider.Settings.ACTION_WIFI_SETTINGS)
                2 -> Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)
                3 -> Intent(android.provider.Settings.ACTION_DISPLAY_SETTINGS)
                4 -> Intent(android.provider.Settings.ACTION_SOUND_SETTINGS)
                else -> Intent(android.provider.Settings.ACTION_SETTINGS)
            }
            launchIntent(intent)
        }.setNegativeButton("Закрыть", null).show()
    }

    private fun showAppDrawer() {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(intent, 0).sortedBy { it.loadLabel(pm).toString().lowercase() }
        val names = apps.map { it.loadLabel(pm).toString() }.toTypedArray()
        AlertDialog.Builder(this).setTitle("Все приложения").setItems(names) { _, which ->
            val info = apps[which]
            val launch = pm.getLaunchIntentForPackage(info.activityInfo.packageName)
            if (launch != null) launchIntent(launch)
        }.setNegativeButton("Закрыть", null).show()
    }
}
