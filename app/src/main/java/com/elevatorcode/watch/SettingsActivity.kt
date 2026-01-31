package com.elevatorcode.watch

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.*

class SettingsActivity : Activity() {
    
    private lateinit var codeStorage: CodeStorage
    private lateinit var scrollView: ScrollView
    private lateinit var urlEditText: EditText
    private lateinit var fetchButton: Button
    private lateinit var importEditText: EditText
    private lateinit var importButton: Button
    private lateinit var clearButton: Button
    private lateinit var statusTextView: TextView
    private val mainHandler = Handler(Looper.getMainLooper())
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        
        codeStorage = CodeStorage(this)
        
        scrollView = findViewById(R.id.settingsScrollView)
        urlEditText = findViewById(R.id.urlEditText)
        fetchButton = findViewById(R.id.fetchButton)
        importEditText = findViewById(R.id.importEditText)
        importButton = findViewById(R.id.importButton)
        clearButton = findViewById(R.id.clearButton)
        statusTextView = findViewById(R.id.statusTextView)
        
        // Enable crown scrolling
        setupCrownScrolling()
        
        setupListeners()
        updateStatus()
    }
    
    private fun setupCrownScrolling() {
        // Make ScrollView focusable for crown input
        scrollView.isFocusable = true
        scrollView.isFocusableInTouchMode = true
        scrollView.requestFocus()
        
        // Handle crown rotation events - Wear OS sends rotary events via generic motion
        scrollView.setOnGenericMotionListener { v, event ->
            if (event.action == android.view.MotionEvent.ACTION_SCROLL) {
                val scrollY = -event.getAxisValue(android.view.MotionEvent.AXIS_VSCROLL) * 20
                val currentScrollY = scrollView.scrollY
                val maxScrollY = scrollView.getChildAt(0)?.height?.minus(scrollView.height) ?: 0
                val newScrollY = (currentScrollY + scrollY.toInt()).coerceIn(0, maxScrollY)
                scrollView.smoothScrollTo(0, newScrollY)
                true
            } else {
                false
            }
        }
    }
    
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // Handle crown button presses
        return when (keyCode) {
            KeyEvent.KEYCODE_STEM_1,
            KeyEvent.KEYCODE_STEM_2,
            KeyEvent.KEYCODE_STEM_3,
            KeyEvent.KEYCODE_STEM_PRIMARY -> {
                // Let crown scrolling handle it
                super.onKeyDown(keyCode, event)
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }
    
    private fun setupListeners() {
        fetchButton.setOnClickListener {
            fetchCodesFromUrl()
        }
        
        importButton.setOnClickListener {
            importCodes()
        }
        
        clearButton.setOnClickListener {
            clearAllCodes()
        }
        
        // Example format hint
        val example = """
            Example format:
            2024-01-15:1234
            2024-01-16:5678
            2024-01-17:9012
        """.trimIndent()
        
        importEditText.hint = example
    }
    
    private fun fetchCodesFromUrl() {
        val url = urlEditText.text.toString().trim()
        
        if (url.isEmpty()) {
            Toast.makeText(this, "Please enter a URL", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Validate URL format
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            Toast.makeText(this, "URL must start with http:// or https://", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Disable button during fetch
        fetchButton.isEnabled = false
        fetchButton.text = "Fetching..."
        statusTextView.text = "Fetching codes from URL..."
        
        NetworkCodeFetcher.fetchAsync(
            url = url,
            onSuccess = { codes ->
                mainHandler.post {
                    if (codes.isNotEmpty()) {
                        codeStorage.importCodes(codes)
                        Toast.makeText(this, "Fetched and imported ${codes.size} codes successfully", Toast.LENGTH_SHORT).show()
                        updateStatus()
                    } else {
                        Toast.makeText(this, "No codes found in JSON response", Toast.LENGTH_SHORT).show()
                    }
                    fetchButton.isEnabled = true
                    fetchButton.text = "Fetch"
                }
            },
            onError = { error ->
                mainHandler.post {
                    var errorMessage = error
                    
                    // Provide helpful hints for common connection errors
                    if (error.contains("Connection reset", ignoreCase = true)) {
                        errorMessage += "\n\nTroubleshooting:\n"
                        errorMessage += "• Make sure watch and server are on same Wi-Fi\n"
                        errorMessage += "• Use your computer's IP, not localhost\n"
                        errorMessage += "• Check server firewall settings\n"
                        errorMessage += "• Verify server is accessible from network"
                    } else if (error.contains("Failed to connect", ignoreCase = true) || 
                               error.contains("Connection refused", ignoreCase = true)) {
                        errorMessage += "\n\nTip: "
                        if (url.contains("localhost", ignoreCase = true) || 
                            url.contains("127.0.0.1", ignoreCase = true)) {
                            errorMessage += "On watch, use: http://YOUR_COMPUTER_IP:PORT/path\n"
                            errorMessage += "Find IP: Mac/Linux: ifconfig, Windows: ipconfig"
                        } else {
                            errorMessage += "Check if server is running and reachable"
                        }
                    } else if (error.contains("Cannot resolve hostname", ignoreCase = true)) {
                        errorMessage += "\n\nTip: Check your URL format and network connection"
                    }
                    
                    // Show full error in status, shorter in toast
                    val toastMessage = if (error.length > 100) {
                        error.substring(0, 100) + "..."
                    } else {
                        error
                    }
                    
                    Toast.makeText(this, toastMessage, Toast.LENGTH_LONG).show()
                    statusTextView.text = "Error:\n$errorMessage"
                    fetchButton.isEnabled = true
                    fetchButton.text = "Fetch"
                }
            }
        )
    }
    
    private fun importCodes() {
        val input = importEditText.text.toString().trim()
        
        if (input.isEmpty()) {
            Toast.makeText(this, "Please enter codes to import", Toast.LENGTH_SHORT).show()
            return
        }
        
        try {
            val count = codeStorage.importFromString(input)
            if (count > 0) {
                Toast.makeText(this, "Imported $count codes successfully", Toast.LENGTH_SHORT).show()
                importEditText.text.clear()
                updateStatus()
            } else {
                Toast.makeText(this, "No valid codes found. Format: yyyy-MM-dd:code", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error importing codes: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun clearAllCodes() {
        codeStorage.clearAllCodes()
        Toast.makeText(this, "All codes cleared", Toast.LENGTH_SHORT).show()
        updateStatus()
    }
    
    private fun updateStatus() {
        val allCodes = codeStorage.getAllCodes()
        val todayCode = codeStorage.getTodayCode()
        
        val status = StringBuilder()
        status.append("Total stored codes: ${allCodes.size}\n\n")
        
        if (todayCode != null) {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val today = dateFormat.format(Date())
            status.append("Today's code ($today): $todayCode\n\n")
        } else {
            status.append("No code set for today\n\n")
        }
        
        if (allCodes.isNotEmpty()) {
            status.append("Stored codes:\n")
            val sortedDates = allCodes.keys.sorted()
            sortedDates.take(10).forEach { date ->
                status.append("$date: ${allCodes[date]}\n")
            }
            if (sortedDates.size > 10) {
                status.append("... and ${sortedDates.size - 10} more")
            }
        }
        
        statusTextView.text = status.toString()
    }
}
