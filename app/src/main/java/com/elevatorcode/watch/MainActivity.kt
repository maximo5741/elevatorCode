package com.elevatorcode.watch

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {
    
    private lateinit var codeTextView: TextView
    private lateinit var dateTextView: TextView
    private lateinit var codeStorage: CodeStorage
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        codeStorage = CodeStorage(this)
        
        codeTextView = findViewById(R.id.codeTextView)
        dateTextView = findViewById(R.id.dateTextView)
        
        // Set click listener
        val rootView = findViewById<View>(R.id.rootView)
        
        // Long press to open settings
        rootView.setOnLongClickListener {
            openSettings()
            true
        }
        
        updateElevatorCode()
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh code when returning from settings
        updateElevatorCode()
    }
    
    private fun updateElevatorCode() {
        val today = Calendar.getInstance()
        val todayDate = today.time
        
        // Try to get code from storage first
        val code = codeStorage.getTodayCode() ?: generateElevatorCode(today)
        
        codeTextView.text = code
        
        val dateFormat = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
        dateTextView.text = dateFormat.format(todayDate)
    }
    
    private fun openSettings() {
        val intent = Intent(this, SettingsActivity::class.java)
        startActivity(intent)
    }
    
    /**
     * Fallback: Generates a consistent elevator code based on the current date.
     * Used only if no code is stored for today.
     */
    private fun generateElevatorCode(calendar: Calendar): String {
        val year = calendar.get(Calendar.YEAR)
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        
        // Generate a 4-digit code based on date
        // Using a simple hash function to ensure consistency
        val seed = year * 1000 + dayOfYear
        var code = (seed % 10000).toString()
        
        // Ensure 4 digits with leading zeros
        while (code.length < 4) {
            code = "0$code"
        }
        
        return code
    }
}
