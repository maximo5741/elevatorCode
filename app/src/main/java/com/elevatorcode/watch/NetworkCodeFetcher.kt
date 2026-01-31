package com.elevatorcode.watch

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class NetworkCodeFetcher {
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()
    
    /**
     * Fetches codes from a JSON URL
     * Expected JSON format:
     * {
     *   "codes": {
     *     "2024-01-15": "1234",
     *     "2024-01-16": "5678"
     *   }
     * }
     * OR
     * {
     *   "2024-01-15": "1234",
     *   "2024-01-16": "5678"
     * }
     */
    fun fetchCodesFromUrl(url: String): Result<Map<String, String>> {
        return try {
            val request = Request.Builder()
                .url(url)
                .get()
                .build()
            
            val response = client.newCall(request).execute()
            
            if (!response.isSuccessful) {
                return Result.failure(IOException("HTTP error: ${response.code} ${response.message}"))
            }
            
            val body = response.body?.string()
            if (body == null) {
                return Result.failure(IOException("Empty response body"))
            }
            
            val codes = parseJsonResponse(body)
            Result.success(codes)
            
        } catch (e: java.net.SocketTimeoutException) {
            Result.failure(IOException("Connection timeout. Check your network connection and try again.", e))
        } catch (e: java.net.ConnectException) {
            Result.failure(IOException("Failed to connect. Make sure the server is running and reachable.", e))
        } catch (e: java.net.UnknownHostException) {
            Result.failure(IOException("Cannot resolve hostname. Check the URL and your network connection.", e))
        } catch (e: java.net.SocketException) {
            val message = if (e.message?.contains("Connection reset") == true || 
                             e.message?.contains("reset") == true) {
                "Connection reset by server. This usually means:\n" +
                "1. Server may have closed the connection\n" +
                "2. Firewall blocking the connection\n" +
                "3. Watch may not be on the same network\n" +
                "4. Try using your computer's IP instead of localhost"
            } else {
                "Network error: ${e.message}"
            }
            Result.failure(IOException(message, e))
        } catch (e: Exception) {
            Result.failure(IOException("Error: ${e.message ?: "Unknown error"}", e))
        }
    }
    
    /**
     * Parses JSON response to extract date-code mappings
     * Supports two formats:
     * 1. { "codes": { "date": "code" } }
     * 2. { "date": "code" }
     */
    private fun parseJsonResponse(jsonString: String): Map<String, String> {
        val codes = mutableMapOf<String, String>()
        
        try {
            val json = JSONObject(jsonString)
            
            // Check if codes are nested under "codes" key
            if (json.has("codes")) {
                val codesObj = json.getJSONObject("codes")
                val keys = codesObj.keys()
                while (keys.hasNext()) {
                    val date = keys.next()
                    codes[date] = codesObj.getString(date)
                }
            } else {
                // Assume root level keys are dates
                val keys = json.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val value = json.get(key)
                    // Only add if value is a string (the code)
                    if (value is String) {
                        codes[key] = value
                    }
                }
            }
        } catch (e: Exception) {
            throw IOException("Failed to parse JSON: ${e.message}", e)
        }
        
        return codes
    }
    
    companion object {
        /**
         * Fetches codes asynchronously using a callback
         */
        fun fetchAsync(
            url: String,
            onSuccess: (Map<String, String>) -> Unit,
            onError: (String) -> Unit
        ) {
            Thread {
                val fetcher = NetworkCodeFetcher()
                val result = fetcher.fetchCodesFromUrl(url)
                
                if (result.isSuccess) {
                    onSuccess(result.getOrThrow())
                } else {
                    val exception = result.exceptionOrNull()
                    onError(exception?.message ?: "Unknown error")
                }
            }.start()
        }
    }
}
