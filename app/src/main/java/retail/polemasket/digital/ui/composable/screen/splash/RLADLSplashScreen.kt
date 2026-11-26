package retail.polemasket.digital.ui.composable.screen.splash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import retail.polemasket.digital.ui.composable.screen.splash.SplashContent
import retail.polemasket.digital.data.model.POLEMUrlState
import retail.polemasket.digital.ui.viewmodel.POLEMInstallViewModel
import retail.polemasket.digital.ui.viewmodel.SplashViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun RLADLSplashScreen(
    modifier: Modifier = Modifier,
    installViewModel: POLEMInstallViewModel,
    viewModel: SplashViewModel = koinViewModel(),
    onNavigateToHomeScreen: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
) {
    val onboardedState by viewModel.onboardedState.collectAsStateWithLifecycle()

    val urlState by installViewModel.urlState.collectAsStateWithLifecycle()

    var isAnimationFinished by remember { mutableStateOf(false) }

    LaunchedEffect(isAnimationFinished, onboardedState, urlState) {
        // The server has not answered yet while it is NoUrl: keep the splash on screen.
        if (urlState is POLEMUrlState.NoUrl) return@LaunchedEffect
        val isOnboarded = onboardedState
        if (isAnimationFinished && isOnboarded != null) {
            if (isOnboarded) onNavigateToHomeScreen() else onNavigateToOnboarding()
        }
    }

    SplashContent(
        modifier = modifier,
        onAnimationFinished = { isAnimationFinished = true },
    )
}
