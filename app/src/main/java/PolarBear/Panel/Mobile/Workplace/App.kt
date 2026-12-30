package PolarBear.Panel.Mobile.Workplace

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import PolarBear.Panel.Mobile.Workplace.net.Repository

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Appearance.apply(this)
        createNotificationChannel()
        if (Prefs.getDashboardUrl(this) == null) {
            Prefs.setDashboardUrl(this, Prefs.DEFAULT_URL)
        }
        Repository.setBaseUrl(Prefs.getDashboardUrl(this))
        Repository.start()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                PolarBearFirebaseMessagingService.CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.notif_channel_desc)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}
