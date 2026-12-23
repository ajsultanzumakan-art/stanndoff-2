package cf.visuals

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(32), dp(24), dp(24))
            setBackgroundColor(Color.rgb(10, 15, 26))
        }
        root.addView(label("COUNTER FLAME\nVISUALS", 26f, Color.rgb(30, 167, 255)))
        val version = packageManager.getPackageInfo(packageName, 0).versionName ?: "unknown"
        root.addView(label("SYSTEM FOUNDATION • $version", 12f, Color.LTGRAY))
        root.addView(label("СИСТЕМА / SYSTEM", 14f, Color.rgb(0, 220, 190)))
        root.addView(row("Android", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"))
        root.addView(row("Совместимость", "Android 8.0–16"))
        root.addView(row("Поверх других окон",
            if (Settings.canDrawOverlays(this)) "Разрешено" else "Не разрешено"))
        if (!Settings.canDrawOverlays(this)) {
            root.addView(Button(this).apply {
                text = "Разрешить отображение поверх окон"
                setOnClickListener {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")))
                }
            })
        } else {
            root.addView(Button(this).apply {
                text = "Запустить плавающее меню"
                setOnClickListener {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(Intent(this@MainActivity, OverlayService::class.java))
                    } else {
                        startService(Intent(this@MainActivity, OverlayService::class.java))
                    }
                }
            })
            root.addView(Button(this).apply {
                text = "Остановить плавающее меню"
                setOnClickListener { stopService(Intent(this@MainActivity, OverlayService::class.java)) }
            })
        }
        root.addView(label(
            "Плавающая панель — отдельный интерфейс поверх экрана. Она не читает память игры и не меняет её файлы.",
            13f, Color.rgb(175, 187, 205)))
        setContentView(root)
    }

    private fun label(value: String, size: Float, color: Int) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER
        setPadding(dp(4), dp(10), dp(4), dp(10))
    }

    private fun row(name: String, value: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(8), 0, dp(8))
        addView(label(name, 12f, Color.GRAY))
        addView(label(value, 16f, Color.WHITE))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
