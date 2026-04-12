package com.creative.aiquiz.feature.paywall.screen

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.creative.aiquiz.feature.paywall.viewmodel.PaywallNavEvent
import com.creative.aiquiz.feature.paywall.viewmodel.PaywallViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun PaywallRoute(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    viewModel: PaywallViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity

    LaunchedEffect(Unit) {
        viewModel.navEvent.collect { event ->
            when (event) {
                PaywallNavEvent.PurchaseSuccess -> onNavigateBack()
                PaywallNavEvent.Dismissed -> onNavigateBack()
            }
        }
    }

    val onTierSelected = remember { viewModel::selectTier }
    val onSubscribeClick = remember {
        {
            val offerings = uiState.offerings
            val pkg = when (uiState.selectedTier) {
                com.creative.aiquiz.feature.paywall.viewmodel.SubscriptionTier.YEARLY ->
                    offerings?.current?.annual
                com.creative.aiquiz.feature.paywall.viewmodel.SubscriptionTier.MONTHLY ->
                    offerings?.current?.monthly
            }
            if (pkg != null && activity != null) {
                viewModel.purchase(activity, pkg)
            }
        }
    }
    val onRestoreClick = remember { { viewModel.restorePurchases() } }

    PaywallScreen(
        modifier = modifier,
        uiState = uiState,
        onTierSelected = onTierSelected,
        onSubscribeClick = onSubscribeClick,
        onRestoreClick = onRestoreClick,
        onDismiss = onNavigateBack
    )
}
