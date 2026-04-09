package com.android.ajit.childsafety.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.android.ajit.childsafety.data.local.AppDatabase
import com.android.ajit.childsafety.data.local.AppUsageEntity
import com.android.ajit.childsafety.data.local.dao.UsageDao
import com.android.ajit.childsafety.data.model.Category
import com.android.ajit.childsafety.data.repository.PolicyRepository
import com.android.ajit.childsafety.data.repository.UsageRepository
import com.android.ajit.childsafety.ui.screens.BlockingActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UsageTrackerService : Service() {

    private var job: Job? = null
    private lateinit var usageRepository: UsageRepository
    private lateinit var policyRepository: PolicyRepository
    private lateinit var usageDao: UsageDao
    private lateinit var usageStatsManager: UsageStatsManager
    private lateinit var prefs: SharedPreferences

    companion object {
        const val CHANNEL_ID = "UsageTrackerChannel"
        const val ALERT_CHANNEL_ID = "AlertChannel"
        const val NOTIFICATION_ID = 101
    }

    override fun onCreate() {
        super.onCreate()
        val appDatabase = AppDatabase.getDatabase(this)
        usageDao = appDatabase.usageDao()
        usageRepository = UsageRepository(usageDao)
        policyRepository = PolicyRepository(appDatabase.policyDao())
        usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        prefs = getSharedPreferences("tracking_prefs", Context.MODE_PRIVATE)
        
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Child Safety Tracker")
            .setContentText("Monitoring screen time active")
            .setSmallIcon(android.R.drawable.ic_secure)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        
        startForeground(NOTIFICATION_ID, notification)
        startTracking()
        return START_STICKY
    }

    private fun getCurrentDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun startTracking() {
        if (job?.isActive == true) return

        job = CoroutineScope(Dispatchers.IO).launch {
            while (isActive) {
                trackTopAppUsage()
                delay(2000L) // Poll every 2 seconds
            }
        }
    }

    private suspend fun trackTopAppUsage() {
        val topPackageName = getTopPackage() ?: return
        val category = Category.predefinedCategories.find { it.packageNames.contains(topPackageName) }
            ?: return

        val today = getCurrentDateString()
        
        // Setup internal DB tracking (+2 seconds per poll)
        val updatedRows = usageDao.incrementUsage(topPackageName, today, 2)
        if (updatedRows == 0) {
            usageDao.insertUsage(AppUsageEntity(topPackageName, category.id, today, 2))
        }

        // Check limits
        val policy = policyRepository.getPolicyById(category.id) ?: return
        val currentUsageMinutes = usageRepository.getTodayTotalUsageForCategory(category)

        if (currentUsageMinutes >= policy.timeLimitMinutes) {
            triggerLimitEnforcement(category.name, category.id, today)
        }
    }

    private fun triggerLimitEnforcement(categoryName: String, categoryId: String, today: String) {
        // Send Soft Notification if not sent today
        val prefKey = "notified_${categoryId}_$today"
        if (!prefs.getBoolean(prefKey, false)) {
            sendLimitNotification(categoryName)
            prefs.edit().putBoolean(prefKey, true).apply()
        }

        // Block UI
        launchBlockingActivity(categoryName)
    }

    private fun sendLimitNotification(categoryName: String) {
        val notification = NotificationCompat.Builder(this, ALERT_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Screen Time Limit Reached")
            .setContentText("You’ve used all allowed time for $categoryName apps.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(categoryName.hashCode(), notification)
    }

    private var currentTopPackage: String? = null
    private var lastQueryTime: Long = 0L

    private fun getTopPackage(): String? {
        val time = System.currentTimeMillis()
        if (lastQueryTime == 0L) {
            lastQueryTime = time - 1000 * 60 * 60
        }

        val events = usageStatsManager.queryEvents(lastQueryTime, time)
        val event = UsageEvents.Event()
        
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                currentTopPackage = event.packageName
            } else if (event.eventType == 16 || event.eventType == 26) { 
                // SCREEN_NON_INTERACTIVE or DEVICE_SHUTDOWN
                currentTopPackage = null
            }
        }
        
        lastQueryTime = time
        return currentTopPackage
    }

    private var overlayView: android.view.View? = null

    private fun launchBlockingActivity(categoryName: String) {
        // Now using WindowManager Overlay explicitly to bypass Activity limitations
        if (overlayView != null) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !android.provider.Settings.canDrawOverlays(this)) return

        val windowManager = getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager
        
        val params = android.view.WindowManager.LayoutParams(
            android.view.WindowManager.LayoutParams.MATCH_PARENT,
            android.view.WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) 
                android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY 
            else 
                @Suppress("DEPRECATION") android.view.WindowManager.LayoutParams.TYPE_PHONE,
            android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or android.view.WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            android.graphics.PixelFormat.TRANSLUCENT
        )
        
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#E6F44336")) // Red with high alpha
            gravity = android.view.Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }
        
        val title = android.widget.TextView(this).apply {
            text = "Time's Up!"
            textSize = 32f
            setTextColor(android.graphics.Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        
        val message = android.widget.TextView(this).apply {
            text = "You've reached your daily limit for $categoryName."
            textSize = 20f
            setTextColor(android.graphics.Color.WHITE)
            gravity = android.view.Gravity.CENTER
            setPadding(0, 32, 0, 32)
        }
        
        val countdownText = android.widget.TextView(this).apply {
            textSize = 18f
            setTextColor(android.graphics.Color.WHITE)
            setPadding(0, 0, 0, 64)
        }
        
        val button = android.widget.Button(this).apply {
            text = "Go to Home"
            setTextColor(android.graphics.Color.RED)
            setBackgroundColor(android.graphics.Color.WHITE)
            setOnClickListener {
                forceUserHome()
            }
        }
        
        layout.addView(title)
        layout.addView(message)
        layout.addView(countdownText)
        layout.addView(button)
        
        overlayView = layout
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                windowManager.addView(layout, params)
                for (i in 5 downTo 1) {
                    countdownText.text = "Returning to Home in $i seconds..."
                    delay(1000)
                }
                forceUserHome()
            } catch (e: Exception) {
                e.printStackTrace() // In case it gets added twice somehow
            }
        }
    }

    private fun forceUserHome() {
        overlayView?.let { 
            try {
                val windowManager = getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager
                windowManager.removeView(it) 
            } catch (e: Exception) { 
                e.printStackTrace() 
            }
            overlayView = null
        }
        val startMain = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(startMain)
    }

    override fun onDestroy() {
        super.onDestroy()
        job?.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            
            val bgChannel = NotificationChannel(
                CHANNEL_ID,
                "App Tracking Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val alertChannel = NotificationChannel(
                ALERT_CHANNEL_ID,
                "Time Limits Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            
            manager?.createNotificationChannel(bgChannel)
            manager?.createNotificationChannel(alertChannel)
        }
    }
}
