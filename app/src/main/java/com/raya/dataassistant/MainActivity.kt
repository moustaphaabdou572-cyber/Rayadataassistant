package com.raya.dataassistant

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private lateinit var numberView: TextView
    private lateinit var statusView: TextView
    private lateinit var codeView: TextView
    private lateinit var networkGroup: RadioGroup
    private var detectedNumber: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        handleIncomingShare(intent)
        refreshDetectedNumber()
        updateCode()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingShare(intent)
    }

    override fun onResume() {
        super.onResume()
        refreshDetectedNumber()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 28)
            setBackgroundColor(0xFFF6F8F6.toInt())
        }
        fun heading(text: String, size: Float = 18f) = TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(0xFF17231C.toInt())
            setPadding(0, 12, 0, 8)
        }

        root.addView(heading("Raya Data Assistant", 26f))
        root.addView(heading("Detect a WhatsApp number and prepare a data-purchase USSD code."))
        root.addView(heading("1. Detected phone number"))
        numberView = heading("No number detected", 22f)
        root.addView(numberView)
        statusView = heading("Automatic detection requires notification access.", 14f)
        root.addView(statusView)

        root.addView(Button(this).apply {
            text = "Enable WhatsApp notification access"
            setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        }, matchWidth())
        root.addView(Button(this).apply {
            text = "Refresh detected number"
            setOnClickListener { refreshDetectedNumber() }
        }, matchWidth())

        root.addView(heading("2. Choose mobile network"))
        networkGroup = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        networkGroup.addView(RadioButton(this).apply { id = 1001; text = "Airtel Niger"; isChecked = true })
        networkGroup.addView(RadioButton(this).apply { id = 1002; text = "Moov Niger" })
        networkGroup.setOnCheckedChangeListener { _, _ -> updateCode() }
        root.addView(networkGroup)

        root.addView(heading("3. Generated USSD code"))
        codeView = heading("", 20f)
        root.addView(codeView)
        root.addView(heading(
            "Airtel code supplied: *612*4*2# (no number field). " +
            "Moov code supplied: *888*1*2*2*NUMBER*2*2*1*1#.",
            14f
        ))
        root.addView(Button(this).apply {
            text = "Review and open dialer"
            setOnClickListener { confirmAndDial() }
        }, matchWidth())

        root.addView(heading("Manual WhatsApp sharing"))
        root.addView(heading(
            "In WhatsApp, share a message containing the phone number, then choose " +
            "Raya Data Assistant from Android's Share menu.",
            14f
        ))
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun handleIncomingShare(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND || intent.type != "text/plain") return
        val shared = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        val number = NumberParser.findNumber(shared)
        if (number == null) {
            Toast.makeText(this, "No valid Niger phone number found.", Toast.LENGTH_LONG).show()
            return
        }
        detectedNumber = number
        getSharedPreferences("raya", MODE_PRIVATE).edit().putString("last_number", number).apply()
        if (::numberView.isInitialized) numberView.text = number
        if (::codeView.isInitialized) updateCode()
        Toast.makeText(this, "Number received: $number", Toast.LENGTH_LONG).show()
    }

    private fun refreshDetectedNumber() {
        val prefs = getSharedPreferences("raya", MODE_PRIVATE)
        detectedNumber = prefs.getString("last_number", null)
        if (::numberView.isInitialized) numberView.text = detectedNumber ?: "No number detected"
        if (::statusView.isInitialized) {
            val enabled = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
                ?.contains(packageName) == true
            statusView.text = if (enabled) "Automatic notification access: enabled"
                else "Automatic notification access: not enabled"
        }
        if (::codeView.isInitialized) updateCode()
    }

    private fun updateCode(): String {
        val networkId = if (::networkGroup.isInitialized) networkGroup.checkedRadioButtonId else 1001
        val code = if (networkId == 1002) {
            detectedNumber?.let { "*888*1*2*2*$it*2*2*1*1#" }
                ?: "*888*1*2*2*NUMBER*2*2*1*1#"
        } else "*612*4*2#"
        if (::codeView.isInitialized) codeView.text = code
        return code
    }

    private fun confirmAndDial() {
        val isMoov = networkGroup.checkedRadioButtonId == 1002
        if (isMoov && detectedNumber.isNullOrBlank()) {
            Toast.makeText(this, "Detect or share a phone number first for Moov.", Toast.LENGTH_LONG).show()
            return
        }
        val code = updateCode()
        AlertDialog.Builder(this)
            .setTitle("Confirm USSD")
            .setMessage("Open the dialer with:\n\n$code\n\nNothing is sent until you press the call button.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Open dialer") { _, _ ->
                try {
                    startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + code.replace("#", "%23"))))
                } catch (e: Exception) {
                    Toast.makeText(this, "Could not open dialer: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
            .show()
    }
}
