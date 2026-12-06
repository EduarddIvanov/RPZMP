package ua.kpi.tv33.tes.data.sensor

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

class Notifier(private val context: Context) : AlarmNotifier {

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Аварійні сповіщення", NotificationManager.IMPORTANCE_HIGH)
            channel.description = "Перевищення порогових значень датчиків ТЕС"
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun notify(type: SensorType, value: Float, limit: Float) {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) return

        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Перевищення порогу: ${type.title}")
            .setContentText("Значення %.1f %s, поріг %.1f %s".format(value, type.unit, limit, type.unit))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(type.ordinal, n)
    }

    companion object {
        private const val CHANNEL_ID = "gas_alerts"
    }
}
