package io.qualune.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import io.qualune.abr.model.SubscriptionTier
import io.qualune.abr.model.UserPolicy
import io.qualune.android.Qualune
import io.qualune.android.QualunePlayer
import io.qualune.api.QualuneConfig
import io.qualune.dashboard.DashboardStateHolder
import io.qualune.dashboard.QualuneDebugDashboard
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@UnstableApi
class MainActivity : ComponentActivity() {

    private var qualunePlayer: QualunePlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val dashboardHolder = DashboardStateHolder()
        DrmDemo.runIn(lifecycleScope)

        val player = Qualune.create(
            context = this,
            config = QualuneConfig(
                userPolicy = UserPolicy(subscriptionTier = SubscriptionTier.PREMIUM),
                enableDebugDashboard = true,
                drmLicenseProvider = io.qualune.android.drm.MockDrmLicenseProvider(),
            ),
        )
        qualunePlayer = player

        player.observeTelemetry()
            .onEach(dashboardHolder::onTelemetryEvent)
            .launchIn(lifecycleScope)

        player.play(getString(R.string.stream_url))

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            factory = { context ->
                                PlayerView(context).apply {
                                    this.player = player.getNativePlayer()
                                    useController = true
                                }
                            },
                        )
                        QualuneDebugDashboard(state = dashboardHolder.state)
                    }
                }
            }
        }
    }

    override fun onStop() {
        qualunePlayer?.pause()
        super.onStop()
    }

    override fun onDestroy() {
        qualunePlayer?.release()
        qualunePlayer = null
        super.onDestroy()
    }
}
