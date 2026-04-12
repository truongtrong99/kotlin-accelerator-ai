package com.creative.aiquiz.feature.paywall.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.domain.manage.subscription.SubscriptionManager
import com.creative.aiquiz.domain.usecase.subscription.PurchaseInput
import com.creative.aiquiz.domain.usecase.subscription.PurchasePackageUseCase
import com.creative.aiquiz.domain.usecase.subscription.RestorePurchasesUseCase
import com.revenuecat.purchases.Package
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class PaywallViewModel(
    private val subscriptionManager: SubscriptionManager,
    private val purchasePackageUseCase: PurchasePackageUseCase,
    private val restorePurchasesUseCase: RestorePurchasesUseCase
) : ViewModel() {

    private val _localState = MutableStateFlow(LocalState())

    val uiState: StateFlow<PaywallUiState> = combine(
        subscriptionManager.isPremium,
        subscriptionManager.offerings,
        _localState
    ) { isPremium, offerings, local ->
        PaywallUiState(
            isLoading = offerings == null,
            isPurchasing = local.isPurchasing,
            isPremium = isPremium,
            offerings = offerings,
            errorMessage = local.errorMessage,
            selectedTier = local.selectedTier
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PaywallUiState())

    private val _navEvent = MutableSharedFlow<PaywallNavEvent>()
    val navEvent: SharedFlow<PaywallNavEvent> = _navEvent.asSharedFlow()

    fun selectTier(tier: SubscriptionTier) {
        _localState.update { it.copy(selectedTier = tier) }
    }

    fun purchase(activity: Activity, pkg: Package) {
        viewModelScope.launch {
            _localState.update { it.copy(isPurchasing = true, errorMessage = null) }
            try {
                val isPremium = purchasePackageUseCase(PurchaseInput(activity, pkg))
                if (isPremium) {
                    subscriptionManager.refresh()
                    _navEvent.emit(PaywallNavEvent.PurchaseSuccess)
                }
            } catch (e: Exception) {
                Timber.w(e, "Purchase failed")
                _localState.update { it.copy(errorMessage = e.message) }
            } finally {
                _localState.update { it.copy(isPurchasing = false) }
            }
        }
    }

    fun restorePurchases() {
        viewModelScope.launch {
            _localState.update { it.copy(isPurchasing = true, errorMessage = null) }
            try {
                val isPremium = restorePurchasesUseCase(Unit)
                if (isPremium) {
                    subscriptionManager.refresh()
                    _navEvent.emit(PaywallNavEvent.PurchaseSuccess)
                }
            } catch (e: Exception) {
                Timber.w(e, "Restore failed")
                _localState.update { it.copy(errorMessage = e.message) }
            } finally {
                _localState.update { it.copy(isPurchasing = false) }
            }
        }
    }

    private data class LocalState(
        val isPurchasing: Boolean = false,
        val errorMessage: String? = null,
        val selectedTier: SubscriptionTier = SubscriptionTier.YEARLY
    )
}

sealed interface PaywallNavEvent {
    data object PurchaseSuccess : PaywallNavEvent
    data object Dismissed : PaywallNavEvent
}
