package io.cian.menu

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    private fun dp(n: Int) = (n * resources.displayMetrics.density + .5f).toInt()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(40), dp(24), dp(40))
            setBackgroundColor(Color.rgb(20,22,28))
        }
        fun text(value: String, size: Float) = TextView(this).apply {
            this.text = value; textSize = size; setTextColor(Color.WHITE)
            setPadding(0, dp(8), 0, dp(12))
        }
        root.addView(text("Custom Menu", 30f))
        root.addView(text("v0.1 • Accessibility shortcut proof of concept", 15f))
        status = text("", 17f)
        root.addView(status)
        root.addView(text("Enable Custom Menu in Android Accessibility settings, then assign it to the accessibility button. Turn off the stock menu's shortcut when you're ready to switch.", 16f))
        fun addButton(label: String, action: () -> Unit) {
            root.addView(Button(this).apply { text = label; isAllCaps = false; setOnClickListener { action() } },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(60)))
        }
        addButton("Open accessibility settings") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        addButton("Test menu") {
            val service = MenuService.active
            if (service == null) Toast.makeText(this, "Enable Custom Menu first", Toast.LENGTH_SHORT).show()
            else service.toggleMenu()
        }
        root.addView(text("No internet permission. No screen-content access. All actions are initiated by you.", 14f))
        setContentView(root)
    }
    override fun onResume() {
        super.onResume()
        status.text = if (MenuService.active == null) "Service: not connected" else "Service: connected"
    }
}
