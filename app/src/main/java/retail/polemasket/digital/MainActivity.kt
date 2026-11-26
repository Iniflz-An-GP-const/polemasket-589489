package retail.polemasket.digital

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import retail.polemasket.digital.push.POLEMVisitRequestWorker
import retail.polemasket.digital.ui.composable.approot.AppRoot
import retail.polemasket.digital.ui.theme.Primary
import retail.polemasket.digital.ui.theme.RLADLAppTheme
import retail.polemasket.digital.ui.viewmodel.POLEMInstallViewModel

class MainActivity : ComponentActivity() {

    // One instance per Activity: shared by push handling, the splash and the app root.
    private val polemInstallViewModel: POLEMInstallViewModel by viewModel()

    private val polemNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { polemInstallViewModel.onNotificationPermissionResolved() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Primary.toArgb(), Color.Black.toArgb())
        )
        polemRequestNotificationPermission()
        if (savedInstanceState == null) polemHandlePushIntent(intent)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                polemInstallViewModel.browserUrl.collect { url ->
                    if (url != null) {
                        polemOpenInBrowser(url)
                        polemInstallViewModel.onBrowserUrlConsumed()
                    }
                }
            }
        }
        setContent {
            RLADLAppTheme {
                AppRoot(installViewModel = polemInstallViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        polemHandlePushIntent(intent)
    }

    private fun polemOpenInBrowser(url: String) {
        try {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            val chooserIntent = Intent.createChooser(browserIntent, getString(R.string.push_open_link_with)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(chooserIntent)
        } catch (e: Exception) {
            // No browser installed: nothing to do.
        }
    }

    // Tap on a push: our service sets ARG_FROM_NOTIFICATION and puts the link into data / KEY_LINK_URL;
    // a notification shown by the system (app in background) delivers the FCM data keys as extras.
    private fun polemHandlePushIntent(currentIntent: Intent?) {
        currentIntent ?: return
        val fromService = currentIntent.getBooleanExtra("ARG_FROM_NOTIFICATION", false)
        val fromSystem = currentIntent.hasExtra("google.message_id")
        if (!fromService && !fromSystem) return
        currentIntent.removeExtra("ARG_FROM_NOTIFICATION")
        currentIntent.removeExtra("google.message_id")

        val pushId = currentIntent.getStringExtra("KEY_PUSH_ID")
            ?: currentIntent.getStringExtra("recordId")
            ?: "unknown_id"
        val linkUrl = currentIntent.getStringExtra("KEY_LINK_URL")
            ?: currentIntent.getStringExtra("target_url")
            ?: currentIntent.getStringExtra("linkUrl")
        val uri = currentIntent.data ?: linkUrl?.takeIf { it.isNotEmpty() }?.let(Uri::parse)

        if (uri != null) {
            polemScheduleClickTracking(pushId, linkUrl ?: uri.toString())
            currentIntent.data = null
            polemOpenInBrowser(uri.toString())
        } else {
            polemScheduleClickTracking(pushId, null)
        }
    }

    // Reports the tap in the background without blocking the Activity.
    private fun polemScheduleClickTracking(pushId: String, linkUrl: String?) {
        val request = OneTimeWorkRequestBuilder<POLEMVisitRequestWorker>()
            .setInputData(
                workDataOf(
                    POLEMVisitRequestWorker.KEY_PUSH_ID to pushId,
                    POLEMVisitRequestWorker.KEY_LINK_URL to linkUrl,
                )
            )
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(applicationContext).enqueue(request)
    }

    // Android 13+: POST_NOTIFICATIONS must be requested at runtime, otherwise notifications are not shown.
    private fun polemRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            polemNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            // Android 12 and below, or already granted: nothing to ask.
            polemInstallViewModel.onNotificationPermissionResolved()
        }
    }
}
