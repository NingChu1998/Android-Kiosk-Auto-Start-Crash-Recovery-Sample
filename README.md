# Kiosk Auto-Start & Crash Recovery Sample

This sample application demonstrates how to implement a **Self-Healing/Watchdog** mechanism for Android Kiosk devices. It ensures the application automatically restarts after a crash and monitors crash frequency to prevent infinite reboot loops.

## 🚀 Features

* **Uncaught Exception Handling**: Captures runtime crashes before the app closes.
* **Auto-Recovery**: Automatically relaunches the app using `AlarmManager` after a 500ms delay.
* **Crash Counter**: Limits auto-restarts (Max: 3) to prevent boot loops if a critical bug exists.
* **Self-Reset**: Automatically resets the crash counter if the app runs stably for 10 seconds.

---

## 📖 Implementation Details

### Watchdog Logic
The app uses `Thread.setDefaultUncaughtExceptionHandler` to intercept crashes. When a crash occurs:
1.  It increments a counter in `SharedPreferences`.
2.  If the count is below **3**, it schedules a `PendingIntent` via `AlarmManager`.
3.  It kills the current process to allow a clean restart.

### Testing the Recovery
1.  Launch the app.
2.  Click the **"Crash Me"** button to simulate a `RuntimeException`.
3.  Observe the app automatically relaunching after 0.5 seconds.

---

## 📝 Permissions
Ensure your `AndroidManifest.xml` includes necessary permissions for the AlarmManager and UI overlay (if applicable).

```xml
<uses-permission android:name="android.permission.RECEPTION_COMPLETED" />
<uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />