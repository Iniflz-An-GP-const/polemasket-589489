package retail.polemasket.digital

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import retail.polemasket.digital.data.repository.POLEMInstallRepository
import retail.polemasket.digital.di.dataModule
import retail.polemasket.digital.di.dispatcherModule
import retail.polemasket.digital.di.viewModule
import com.google.firebase.messaging.FirebaseMessaging
import org.koin.android.ext.android.getKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext.startKoin

class RLADLApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Channel for pushes shown by the system while the app is in background.
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(
                getString(R.string.firebase_notification_channel_id),
                "Important notification",
                NotificationManager.IMPORTANCE_HIGH,
            )
        )

        val appModules = dataModule + viewModule + dispatcherModule

        startKoin {
            androidLogger()
            androidContext(this@RLADLApplication)
            modules(appModules)
        }

        initFcm(getKoin().get<POLEMInstallRepository>())
    }

    // Any Firebase failure must resolve to an empty token, otherwise the install waits for the timeout.
    private fun initFcm(repository: POLEMInstallRepository) {
        try {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                val token = try {
                    task.result.orEmpty()
                } catch (e: Exception) {
                    ""
                }
                repository.onRequestFcmToken(token)
            }
        } catch (e: Exception) {
            repository.onRequestFcmToken("")
        }
    }
}
