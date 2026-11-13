package xyz.mr_mati.MegaCity.launcher.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import xyz.mr_mati.MegaCity.R
import xyz.mr_mati.MegaCity.launcher.MainActivity
import java.util.Locale

object DownloadServiceListener {
    var onPauseRequested: (() -> Unit)? = null
    var onResumeRequested: (() -> Unit)? = null
    var onCancelRequested: (() -> Unit)? = null
}

class GameDataDownloadService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        when (action) {
            ACTION_PAUSE -> {
                DownloadServiceListener.onPauseRequested?.invoke()
            }
            ACTION_RESUME -> {
                DownloadServiceListener.onResumeRequested?.invoke()
            }
            ACTION_CANCEL -> {
                DownloadServiceListener.onCancelRequested?.invoke()
                stopForegroundService()
            }
            ACTION_UPDATE -> {
                val percent = intent.getIntExtra(EXTRA_PERCENT, 0)
                val downloadedMb = intent.getFloatExtra(EXTRA_DOWNLOADED_MB, 0f)
                val totalMb = intent.getFloatExtra(EXTRA_TOTAL_MB, 0f)
                val speed = intent.getStringExtra(EXTRA_SPEED) ?: ""
                val statusMsg = intent.getStringExtra(EXTRA_STATUS) ?: ""
                val isPaused = intent.getBooleanExtra(EXTRA_IS_PAUSED, false)
                val isExtracting = intent.getBooleanExtra(EXTRA_IS_EXTRACTING, false)

                val notification = buildNotification(statusMsg, percent, downloadedMb, totalMb, speed, isPaused, isExtracting)
                // Always call startForeground to fulfill Android's startForegroundService promise
                startForeground(NOTIFICATION_ID, notification)
            }
            ACTION_START -> {
                val notification = buildNotification(getString(R.string.download_preparing), 0, 0f, 0f, "", false, false)
                startForeground(NOTIFICATION_ID, notification)
            }
            ACTION_STOP -> {
                stopForegroundService()
            }
        }
        return START_NOT_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        try {
            DownloadServiceListener.onCancelRequested?.invoke()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        stopForegroundService()
    }

    override fun onDestroy() {
        stopForegroundService()
        super.onDestroy()
    }

    private fun stopForegroundService() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(
        statusMsg: String,
        percent: Int,
        downloadedMb: Float,
        totalMb: Float,
        speed: String,
        isPaused: Boolean,
        isExtracting: Boolean
    ): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val contentPendingIntent = PendingIntent.getActivity(this, 0, intent, pendingIntentFlags)

        val title = when {
            isExtracting -> getString(R.string.notification_title_extracting)
            isPaused -> getString(R.string.notification_title_paused)
            else -> getString(R.string.notification_title_downloading)
        }

        val contentText = when {
            isExtracting -> statusMsg
            isPaused -> getString(R.string.download_paused) + " ($percent%)"
            totalMb > 0f -> String.format(Locale.US, "%d%% | %.1f MB / %.1f MB %s", percent, downloadedMb, totalMb, if (speed.isNotEmpty()) "| $speed" else "")
            else -> statusMsg
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_baseline_notifications_24)
            .setContentTitle(title)
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setContentIntent(contentPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)

        if (isExtracting) {
            builder.setProgress(100, percent, percent == 0)
        } else if (!isPaused) {
            builder.setProgress(100, percent, (percent == 0) && (totalMb == 0f))
        } else {
            builder.setProgress(100, percent, false)
        }

        // Notification Action Buttons (Pause / Resume and Cancel)
        if (!isExtracting) {
            if (isPaused) {
                val resumeIntent = Intent(this, GameDataDownloadService::class.java).apply { action = ACTION_RESUME }
                val resumePendingIntent = PendingIntent.getService(this, 1, resumeIntent, pendingIntentFlags)
                builder.addAction(android.R.drawable.ic_media_play, getString(R.string.notification_action_resume), resumePendingIntent)
            } else {
                val pauseIntent = Intent(this, GameDataDownloadService::class.java).apply { action = ACTION_PAUSE }
                val pausePendingIntent = PendingIntent.getService(this, 2, pauseIntent, pendingIntentFlags)
                builder.addAction(android.R.drawable.ic_media_pause, getString(R.string.notification_action_pause), pausePendingIntent)
            }

            val cancelIntent = Intent(this, GameDataDownloadService::class.java).apply { action = ACTION_CANCEL }
            val cancelPendingIntent = PendingIntent.getService(this, 3, cancelIntent, pendingIntentFlags)
            builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, getString(R.string.notification_action_cancel), cancelPendingIntent)
        }

        return builder.build()
    }

    companion object {
        const val CHANNEL_ID = "game_data_download_channel"
        const val NOTIFICATION_ID = 2001

        const val ACTION_START = "ACTION_START"
        const val ACTION_UPDATE = "ACTION_UPDATE"
        const val ACTION_PAUSE = "ACTION_PAUSE"
        const val ACTION_RESUME = "ACTION_RESUME"
        const val ACTION_CANCEL = "ACTION_CANCEL"
        const val ACTION_STOP = "ACTION_STOP"

        const val EXTRA_PERCENT = "EXTRA_PERCENT"
        const val EXTRA_DOWNLOADED_MB = "EXTRA_DOWNLOADED_MB"
        const val EXTRA_TOTAL_MB = "EXTRA_TOTAL_MB"
        const val EXTRA_SPEED = "EXTRA_SPEED"
        const val EXTRA_STATUS = "EXTRA_STATUS"
        const val EXTRA_IS_PAUSED = "EXTRA_IS_PAUSED"
        const val EXTRA_IS_EXTRACTING = "EXTRA_IS_EXTRACTING"

        fun updateProgress(
            context: Context,
            statusMsg: String,
            percent: Int,
            downloadedMb: Float,
            totalMb: Float,
            speed: String,
            isPaused: Boolean,
            isExtracting: Boolean
        ) {
            try {
                val intent = Intent(context, GameDataDownloadService::class.java).apply {
                    action = ACTION_UPDATE
                    putExtra(EXTRA_STATUS, statusMsg)
                    putExtra(EXTRA_PERCENT, percent)
                    putExtra(EXTRA_DOWNLOADED_MB, downloadedMb)
                    putExtra(EXTRA_TOTAL_MB, totalMb)
                    putExtra(EXTRA_SPEED, speed)
                    putExtra(EXTRA_IS_PAUSED, isPaused)
                    putExtra(EXTRA_IS_EXTRACTING, isExtracting)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun stopService(context: Context) {
            try {
                val intent = Intent(context, GameDataDownloadService::class.java).apply {
                    action = ACTION_STOP
                }
                context.startService(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
