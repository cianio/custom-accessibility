package io.cian.menu

import android.accessibilityservice.AccessibilityButtonController
import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MenuService : AccessibilityService() {
    companion object { var active: MenuService? = null; private set }
    private var overlay: View? = null
    private var callback: AccessibilityButtonController.AccessibilityButtonCallback? = null
    private val handler = Handler(Looper.getMainLooper())
    private val wm get() = getSystemService(WINDOW_SERVICE) as WindowManager
    private fun dp(n: Int) = (n * resources.displayMetrics.density + .5f).toInt()

    override fun onServiceConnected() {
        super.onServiceConnected()
        active = this
        callback?.let { accessibilityButtonController.unregisterAccessibilityButtonCallback(it) }
        callback = object : AccessibilityButtonController.AccessibilityButtonCallback() {
            override fun onClicked(controller: AccessibilityButtonController) { toggleMenu() }
        }.also { accessibilityButtonController.registerAccessibilityButtonCallback(it, handler) }
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) { /* No events requested or processed. */ }
    override fun onInterrupt() { closeMenu() }
    override fun onUnbind(intent: Intent?): Boolean { cleanup(); return super.onUnbind(intent) }
    override fun onDestroy() { cleanup(); super.onDestroy() }
    private fun cleanup() {
        callback?.let { accessibilityButtonController.unregisterAccessibilityButtonCallback(it) }
        callback = null
        handler.removeCallbacksAndMessages(null)
        closeMenu()
        if (active === this) active = null
    }
    fun toggleMenu() { if (overlay != null) closeMenu() else openMenu() }
    private fun closeMenu() {
        val old = overlay ?: return
        overlay = null
        runCatching { wm.removeViewImmediate(old) }
    }
    private fun bg(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private data class Tile(val name: String, val icon: String, val action: () -> Unit)
    private fun global(action: Int) {
        closeMenu()
        // Allow the overlay to be removed before system navigation or a screenshot.
        handler.postDelayed({
            if (active === this && !performGlobalAction(action)) {
                Toast.makeText(this, "Action unavailable on this device", Toast.LENGTH_SHORT).show()
            }
        }, 200)
    }
    private fun volume(direction: Int) {
        closeMenu()
        val audio = getSystemService(AUDIO_SERVICE) as AudioManager
        runCatching { audio.adjustVolume(direction, AudioManager.FLAG_SHOW_UI) }
            .onFailure { Toast.makeText(this, "Volume control unavailable", Toast.LENGTH_SHORT).show() }
    }
    private fun openMenu() {
        val tiles = listOf(
            Tile("Back", "‹") { global(GLOBAL_ACTION_BACK) },
            Tile("Home", "⌂") { global(GLOBAL_ACTION_HOME) },
            Tile("Recents", "▢") { global(GLOBAL_ACTION_RECENTS) },
            Tile("Notifications", "≡") { global(GLOBAL_ACTION_NOTIFICATIONS) },
            Tile("Quick settings", "⚙") { global(GLOBAL_ACTION_QUICK_SETTINGS) },
            Tile("Screenshot", "▣") { global(GLOBAL_ACTION_TAKE_SCREENSHOT) },
            Tile("Volume −", "−") { volume(AudioManager.ADJUST_LOWER) },
            Tile("Volume +", "+") { volume(AudioManager.ADJUST_RAISE) },
            Tile("Lock screen", "◉") { global(GLOBAL_ACTION_LOCK_SCREEN) }
        )
        val root = FrameLayout(this).apply {
            setBackgroundColor(0x66000000)
            isFocusableInTouchMode = true
            setOnClickListener { closeMenu() }
            setOnKeyListener { _, code, event ->
                if (code == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) { closeMenu(); true } else false
            }
        }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bg(Color.rgb(25,28,36), 24)
            setPadding(dp(12), dp(8), dp(12), dp(12))
            isClickable = true
        }
        val title = TextView(this).apply {
            text = "Custom Menu     ×"; textSize = 19f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); setPadding(0, dp(10), 0, dp(12))
            contentDescription = "Close custom menu"; setOnClickListener { closeMenu() }
        }
        panel.addView(title, LinearLayout.LayoutParams(-1, -2))
        for (line in tiles.chunked(3)) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (tile in line) {
                val button = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                    background = bg(Color.rgb(46,52,67), 15)
                    isClickable = true; isFocusable = true; contentDescription = tile.name
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
                    setOnClickListener { tile.action() }
                }
                button.addView(TextView(this).apply {
                    text = tile.icon; textSize = 27f; gravity = Gravity.CENTER
                    setTextColor(Color.rgb(190,207,255)); typeface = Typeface.DEFAULT_BOLD
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                })
                button.addView(TextView(this).apply {
                    text = tile.name; textSize = 13f; gravity = Gravity.CENTER
                    setTextColor(Color.WHITE); importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                })
                row.addView(button, LinearLayout.LayoutParams(0, dp(84), 1f).apply {
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                })
            }
            panel.addView(row, LinearLayout.LayoutParams(-1, -2))
        }
        root.addView(panel, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply {
            setMargins(dp(10), 0, dp(10), dp(12))
        })
        val params = WindowManager.LayoutParams(-1, -1, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT)
        try {
            wm.addView(root, params)
            overlay = root
            root.requestFocus()
        } catch (e: Exception) {
            Toast.makeText(this, "Could not open menu", Toast.LENGTH_SHORT).show()
        }
    }
}
