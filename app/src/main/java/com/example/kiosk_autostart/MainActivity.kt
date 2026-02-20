package com.example.kiosk_autostart

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import kotlin.system.exitProcess

class MainActivity : ComponentActivity() {

    private val PREFS_NAME = "KioskSettings"
    private val KEY_CRASH_COUNT = "crash_count"
    private val MAX_CRASHES = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. SET THE WATCHDOG: This only runs if the app crashes.
        // It doesn't interfere with normal app usage.
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            handleRecovery(throwable)
            // Optional: Let the system handle what's left
            defaultHandler?.uncaughtException(thread, throwable)
        }

        // 2. NORMAL APP CODE: Everything below here is your standard app logic
        setContentView(R.layout.activity_main)

        val statusText = findViewById<TextView>(R.id.statusText)
        val crashButton = findViewById<Button>(R.id.btn_crash)

        // Show the user the current status
        statusText.text = "App Running Normally"

        // Your normal button logic
        crashButton.setOnClickListener {
            // This simulates a real crash (e.g., a null pointer or logic error)
            throw RuntimeException("Intentional Crash for Testing")
        }

        // Reset the "recovery counter" if the app survives for 10 seconds
        window.decorView.postDelayed({
            resetCrashCounter()
        }, 10000)
    }

    private fun handleRecovery(throwable: Throwable) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val count = prefs.getInt(KEY_CRASH_COUNT, 0) + 1

        Log.e("WATCHDOG", "Application Crashed! Count: $count")

        if (count < MAX_CRASHES) {
            prefs.edit().putInt(KEY_CRASH_COUNT, count).apply()

            // Create an intent to relaunch the app
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)

            val pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
            )


            // Use AlarmManager to trigger the relaunch in 500ms
            val mgr = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            mgr.set(AlarmManager.RTC, System.currentTimeMillis() + 500, pendingIntent)
        } else {
            // If it crashes 3 times in a row, we stop restarting so the developer can fix it
            resetCrashCounter()
            Log.e("WATCHDOG", "Too many crashes. Manual intervention required.")
        }

        // Kill the crashed process
        android.os.Process.killProcess(android.os.Process.myPid())
        exitProcess(10)
    }

    private fun resetCrashCounter() {
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putInt(KEY_CRASH_COUNT, 0).apply()
    }
}