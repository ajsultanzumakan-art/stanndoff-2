package cf.visuals

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button

/** Foundation-only build: no game hooks, overlay engine, or monitoring yet. */
class MainActivity : Activity() {
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::root.isInitialized) render()
    }

    private fun render() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(32), dp(24), dp(24))
            setBackgroundColor(Color.rgb(10, 15, 26))
        }
        root.addView(label("COUNTER FLAME\nVISUALS", 26f, Color.rgb(30, 167, 255)))
        root.addView(label("SYSTEM FOUNDATION • 0.2.0", 12f, Color.LTGRAY))
        root.addView(gap(26))
        root.addView(label("СИСТЕМА / SYSTEM", 14f, Color.rgb(0, 220, 190)))
        root.addView(row("Android", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"))
        root.addView(row("Совместимость", "Android 8.0–16"))
        root.addView(row("Архитектура", "Модульная основа"))
        root.addView(row("Фоновые процессы", "Не используются"))
        root.addView(row("Игровые функции", "Пока отключены"))
        root.addView(gap(20))
        root.addView(label("РАЗРЕШЕНИЯ / PERMISSIONS", 14f, Color.rgb(0, 220, 190)))
        root.addView(row("Поверх других окон",
            if (Settings.canDrawOverlays(this)) "Разрешено" else "Не запрошено"))
        if (!Settings.canDrawOverlays(this)) {
            root.addView(Button(this).apply {
                text = "Открыть настройки разрешения"
                setOnClickListener {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")))
                    }
                }
            })
        }
        root.addView(gap(18))
        root.addView(label(
            "Сейчас проверяется только системная основа. Прицел, HUD и мониторинг будут добавлены после проверки.",
            13f, Color.rgb(175, 187, 205)))
        setContentView(root)
    }

    private fun label(value: String, size: Float, color: Int) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER
        setPadding(dp(4), dp(5), dp(4), dp(5))
    }

    private fun row(name: String, value: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(9), 0, dp(9))
        addView(label(name, 12f, Color.GRAY))
        addView(label(value, 16f, Color.WHITE))
    }

    private fun gap(height: Int) = TextView(this).apply { this.height = dp(height) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
