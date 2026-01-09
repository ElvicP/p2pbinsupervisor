package com.p2pbinance.supervisor.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.p2pbinance.supervisor.R
import com.p2pbinance.supervisor.data.models.MovementType
import com.p2pbinance.supervisor.data.models.PriceMovement
import com.p2pbinance.supervisor.ui.MainActivity
import java.text.DecimalFormat

class NotificationHelper(private val context: Context) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val settingsManager = SettingsManager(context)
    private val decimalFormat = DecimalFormat("#,##0.00")

    companion object {
        private const val CHANNEL_ID = "price_alerts"
        private const val NOTIFICATION_ID = 1001
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = context.getString(R.string.notification_channel_name)
            val description = context.getString(R.string.notification_channel_description)
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                this.description = description
                enableLights(true)
                enableVibration(true)

                if (settingsManager.soundEnabled) {
                    val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    val audioAttributes = AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build()
                    setSound(soundUri, audioAttributes)
                }
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showPriceMovementAlert(movement: PriceMovement) {
        val (title, message) = formatNotificationContent(movement)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (settingsManager.soundEnabled) {
            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            builder.setSound(soundUri)
        }

        if (settingsManager.vibrationEnabled) {
            builder.setVibrate(longArrayOf(0, 500, 250, 500))
            vibrate()
        }

        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }

    private fun formatNotificationContent(movement: PriceMovement): Pair<String, String> {
        val changeStr = if (movement.changePercent >= 0) {
            "+${decimalFormat.format(movement.changePercent)}"
        } else {
            decimalFormat.format(movement.changePercent)
        }

        val priceStr = decimalFormat.format(movement.currentPrice)
        val timeStr = movement.timeDifferenceMinutes

        val title = when (movement.movementType) {
            MovementType.SUDDEN_INCREASE -> context.getString(R.string.notification_title_sudden_increase)
            MovementType.SUDDEN_DECREASE -> context.getString(R.string.notification_title_sudden_decrease)
            MovementType.SUSTAINED_INCREASE -> context.getString(R.string.notification_title_sustained_increase)
            MovementType.SUSTAINED_DECREASE -> context.getString(R.string.notification_title_sustained_decrease)
            else -> "Alerta de Precio"
        }

        val message = when (movement.movementType) {
            MovementType.SUDDEN_INCREASE, MovementType.SUDDEN_DECREASE -> {
                context.getString(R.string.notification_message_sudden, changeStr, timeStr) +
                        "\n" + context.getString(R.string.notification_price_info, priceStr)
            }
            MovementType.SUSTAINED_INCREASE -> {
                context.getString(R.string.notification_message_sustained, "subido", changeStr, timeStr) +
                        "\n" + context.getString(R.string.notification_price_info, priceStr)
            }
            MovementType.SUSTAINED_DECREASE -> {
                context.getString(R.string.notification_message_sustained, "bajado", changeStr, timeStr) +
                        "\n" + context.getString(R.string.notification_price_info, priceStr)
            }
            else -> "Movimiento de precio detectado"
        }

        return Pair(title, message)
    }

    private fun vibrate() {
        if (!settingsManager.vibrationEnabled) return

        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val vibrationEffect = VibrationEffect.createWaveform(
                longArrayOf(0, 500, 250, 500),
                intArrayOf(0, 255, 0, 255),
                -1
            )
            vibrator.vibrate(vibrationEffect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(longArrayOf(0, 500, 250, 500), -1)
        }
    }
}
