package com.elevatorcode.watch

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class CodeStorage(private val context: Context) {
    
    private val prefs: SharedPreferences = 
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    companion object {
        private const val PREFS_NAME = "elevator_codes"
        private const val KEY_CODES = "codes_json"
        private val DATE_FORMAT = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }
    
    /**
     * Store a code for a specific date
     */
    fun setCode(date: Date, code: String) {
        val codes = getAllCodes().toMutableMap()
        val dateKey = DATE_FORMAT.format(date)
        codes[dateKey] = code
        saveCodes(codes)
    }
    
    /**
     * Get code for a specific date
     */
    fun getCode(date: Date): String? {
        val codes = getAllCodes()
        val dateKey = DATE_FORMAT.format(date)
        return codes[dateKey]
    }
    
    /**
     * Get code for today
     */
    fun getTodayCode(): String? {
        return getCode(Date())
    }
    
    /**
     * Get all stored codes
     */
    fun getAllCodes(): Map<String, String> {
        val jsonString = prefs.getString(KEY_CODES, null) ?: return emptyMap()
        return try {
            val json = JSONObject(jsonString)
            val codes = mutableMapOf<String, String>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                codes[key] = json.getString(key)
            }
            codes
        } catch (e: Exception) {
            emptyMap()
        }
    }
    
    /**
     * Import codes from a map
     */
    fun importCodes(codes: Map<String, String>) {
        val existingCodes = getAllCodes().toMutableMap()
        existingCodes.putAll(codes)
        saveCodes(existingCodes)
    }
    
    /**
     * Clear all stored codes
     */
    fun clearAllCodes() {
        prefs.edit().remove(KEY_CODES).apply()
    }
    
    /**
     * Save codes to SharedPreferences
     */
    private fun saveCodes(codes: Map<String, String>) {
        val json = JSONObject()
        codes.forEach { (date, code) ->
            json.put(date, code)
        }
        prefs.edit().putString(KEY_CODES, json.toString()).apply()
    }
    
    /**
     * Parse import string in format: "yyyy-MM-dd:code" (one per line)
     */
    fun importFromString(input: String): Int {
        val codes = mutableMapOf<String, String>()
        val lines = input.lines()
        
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            
            val parts = trimmed.split(":", limit = 2)
            if (parts.size == 2) {
                val date = parts[0].trim()
                val code = parts[1].trim()
                
                // Validate date format
                if (isValidDateFormat(date)) {
                    codes[date] = code
                }
            }
        }
        
        if (codes.isNotEmpty()) {
            importCodes(codes)
        }
        
        return codes.size
    }
    
    private fun isValidDateFormat(date: String): Boolean {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            format.isLenient = false
            format.parse(date)
            true
        } catch (e: Exception) {
            false
        }
    }
}
