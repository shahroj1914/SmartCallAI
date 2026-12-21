package com.example.smartcallai

import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var history: TextView

    private val prefs by lazy {
        getSharedPreferences("SmartCallAI", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 45, 28, 28)
        }

        val title = TextView(this).apply {
            text = "Smart Call AI"
            textSize = 30f
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            textSize = 17f
            setPadding(0, 25, 0, 20)
        }

        val enable = Button(this).apply {
            text = "Enable Call Screening"
            setOnClickListener { requestRole() }
        }

        val refresh = Button(this).apply {
            text = "Refresh Call History"
            setOnClickListener { loadHistory() }
        }

        history = TextView(this).apply {
            textSize = 15f
            setPadding(0, 20, 0, 20)
        }

        val language = TextView(this).apply {
            text = "Language: Hindi + English"
            textSize = 16f
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(enable)
        layout.addView(language)
        layout.addView(refresh)
        layout.addView(history)

        setContentView(
            ScrollView(this).apply { addView(layout) }
        )

        updateStatus()
        loadHistory()
    }

    private fun requestRole() {
        val manager = getSystemService(
            Context.ROLE_SERVICE
        ) as RoleManager

        if (manager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            startActivityForResult(
                manager.createRequestRoleIntent(
                    RoleManager.ROLE_CALL_SCREENING
                ),
                100
            )
        } else {
            status.text = "Call screening is unavailable on this device."
        }
    }

    private fun updateStatus() {
        val manager = getSystemService(
            Context.ROLE_SERVICE
        ) as RoleManager

        status.text = if (
            manager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
        ) {
            "Screening: Enabled"
        } else {
            "Screening: Not enabled"
        }
    }

    private fun loadHistory() {
        val data = prefs.getString("history", "") ?: ""

        history.text = if (data.isBlank()) {
            "No screened calls yet."
        } else {
            data.lines().joinToString("\n\n") { entry ->
                val parts = entry.split("|")
                "${parts.getOrNull(0) ?: "Unknown"}\n" +
                "${parts.getOrNull(2) ?: "Screened"}"
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) {
            updateStatus()
            loadHistory()
        }
    }
}
