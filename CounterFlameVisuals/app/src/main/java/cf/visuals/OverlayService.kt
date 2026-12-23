package cf.visuals

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private var panel: View? = null
    private lateinit var params: WindowManager.LayoutParams

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val v = TextView(this).apply {
            text = "CF"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(20, 125, 220))
            setPadding(18, 14, 18, 14)
        }
        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 24; y = 220 }
        v.setOnTouchListener(object : View.OnTouchListener {
            var sx = 0
            var sy = 0
            var dx = 0f
            var dy = 0f
            var dragged = false
            override fun onTouch(view: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        sx = params.x; sy = params.y
                        dx = event.rawX; dy = event.rawY
                        dragged = false
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val mx = (event.rawX - dx).toInt()
                        val my = (event.rawY - dy).toInt()
                        if (kotlin.math.abs(mx) + kotlin.math.abs(my) > 8) dragged = true
                        params.x = sx + mx; params.y = sy + my
                        wm.updateViewLayout(view, params)
                        return true
                    }
                    MotionEvent.ACTION_UP -> { if (!dragged) togglePanel(); return true }
                }
                return true
            }
        })
        bubble = v
        wm.addView(v, params)
    }

    private fun togglePanel() {
        panel?.let { wm.removeView(it); panel = null; return }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 18, 22, 18)
            setBackgroundColor(Color.rgb(18, 25, 39))
            addView(TextView(context).apply {
                text = "COUNTER FLAME VISUALS"
                textSize = 16f
                setTextColor(Color.rgb(40, 170, 255))
            })
            addView(TextView(context).apply {
                text = "Плавающее меню работает. Игровые модули добавим отдельно."
                textSize = 13f
                setTextColor(Color.WHITE)
                setPadding(0, 12, 0, 12)
            })
            addView(TextView(context).apply {
                text = "Закрыть меню"
                setTextColor(Color.WHITE)
                setOnClickListener { togglePanel() }
            })
            addView(TextView(context).apply {
                text = "Остановить оверлей"
                setTextColor(Color.rgb(255, 130, 130))
                setPadding(0, 14, 0, 0)
                setOnClickListener { stopSelf() }
            })
        }
        panel = box
        val p = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = params.x; y = params.y + 70 }
        wm.addView(box, p)
    }

    override fun onDestroy() {
        panel?.let { wm.removeView(it) }
        bubble?.let { wm.removeView(it) }
        panel = null; bubble = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
