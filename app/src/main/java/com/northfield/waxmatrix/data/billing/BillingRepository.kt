package com.northfield.waxmatrix.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.waxmatrix.data.local.PreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

object WaxBillingProducts {
    const val PRO_MONTHLY = "waxmatrix_pro_monthly"
    const val PRO_YEARLY = "waxmatrix_pro_yearly"
    const val PRO_LIFETIME = "waxmatrix_pro_lifetime"

    val subscriptionIds = listOf(PRO_MONTHLY, PRO_YEARLY)
    val inAppIds = listOf(PRO_LIFETIME)
}

data class BillingProductOffer(
    val productId: String,
    val title: String,
    val fallbackPrice: String,
    val displayPrice: String,
    val isBestValue: Boolean,
    val isSubscription: Boolean,
    val isAvailableFromStore: Boolean,
)

data class BillingUiState(
    val isPro: Boolean = false,
    val activeProductId: String? = null,
    val debugProPreview: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val isBillingConnected: Boolean = false,
    val isPurchasing: Boolean = false,
    val offers: List<BillingProductOffer> = defaultOffers(),
    val statusMessage: String? = null,
) {
    companion object {
        fun defaultOffers(): List<BillingProductOffer> = listOf(
            BillingProductOffer(
                productId = WaxBillingProducts.PRO_MONTHLY,
                title = "Pro Monthly",
                fallbackPrice = "$3.99 / mo",
                displayPrice = "$3.99 / mo",
                isBestValue = false,
                isSubscription = true,
                isAvailableFromStore = false,
            ),
            BillingProductOffer(
                productId = WaxBillingProducts.PRO_YEARLY,
                title = "Pro Annual",
                fallbackPrice = "$24.99 / yr",
                displayPrice = "$24.99 / yr",
                isBestValue = true,
                isSubscription = true,
                isAvailableFromStore = false,
            ),
            BillingProductOffer(
                productId = WaxBillingProducts.PRO_LIFETIME,
                title = "Pro Lifetime",
                fallbackPrice = "$49.99 once",
                displayPrice = "$49.99 once",
                isBestValue = false,
                isSubscription = false,
                isAvailableFromStore = false,
            ),
        )
    }
}

interface BillingRepository {
    val state: StateFlow<BillingUiState>
    fun start()
    fun refreshPurchases()
    fun restorePurchases()
    fun launchPurchase(activity: Activity, productId: String)
    fun setDebugProPreview(enabled: Boolean)
    fun clearStatusMessage()
}

class PlayBillingRepository(
    private val context: Context,
    private val preferencesStore: PreferencesStore,
) : BillingRepository, PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(BillingUiState())
    override val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private var billingClient: BillingClient? = null
    private var isConnecting = false

    @Volatile
    private var userModifiedDebugPreview = false

    override fun start() {
        scope.launch {
            val prefs = preferencesStore.snapshot()
            _state.update { current ->
                val effectiveDebug = if (userModifiedDebugPreview) current.debugProPreview else prefs.debugProPreview
                current.copy(
                    debugProPreview = effectiveDebug,
                    activeProductId = prefs.activeBillingProductId,
                    isPro = effectiveDebug || prefs.activeBillingProductId != null,
                )
            }
        }
        ensureClientConnected {
            queryAllProducts()
            queryActivePurchases(userInitiatedRestore = false)
        }
    }

    override fun refreshPurchases() {
        if (billingClient?.isReady == true) {
            queryActivePurchases(userInitiatedRestore = false)
        } else {
            ensureClientConnected {
                queryAllProducts()
                queryActivePurchases(userInitiatedRestore = false)
            }
        }
    }

    override fun restorePurchases() {
        _state.update { it.copy(statusMessage = "Checking Google Play purchases…") }
        ensureClientConnected {
            queryAllProducts()
            queryActivePurchases(userInitiatedRestore = true)
        }
    }

    override fun launchPurchase(activity: Activity, productId: String) {
        val details = productDetailsMap[productId]
        val client = billingClient
        if (client == null || !client.isReady || details == null) {
            _state.update {
                it.copy(
                    statusMessage = "Google Play Billing unavailable offline or in test mode. " +
                        "Use Debug Pro Preview below to test Pro features.",
                )
            }
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        _state.update { it.copy(isPurchasing = true, statusMessage = null) }
        val result = client.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(
                    isPurchasing = false,
                    statusMessage = "Play Billing could not start (${result.debugMessage.ifBlank { "code ${result.responseCode}" }}).",
                )
            }
        }
    }

    override fun setDebugProPreview(enabled: Boolean) {
        userModifiedDebugPreview = true
        _state.update { current ->
            current.copy(
                debugProPreview = enabled,
                isPro = enabled || current.activeProductId != null,
                statusMessage = if (enabled) {
                    "Debug/Test Pro Preview enabled locally."
                } else {
                    "Debug/Test Pro Preview turned off."
                },
            )
        }
        scope.launch {
            preferencesStore.setDebugProPreview(enabled)
        }
    }

    override fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        _state.update { it.copy(isPurchasing = false) }
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> processPurchases(purchases.orEmpty(), userInitiatedRestore = false)
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled.") }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                queryActivePurchases(userInitiatedRestore = true)
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = "Purchase status (${billingResult.responseCode}): ${billingResult.debugMessage}")
                }
            }
        }
    }

    private fun ensureClientConnected(onReady: () -> Unit) {
        val existing = billingClient
        if (existing != null && existing.isReady) {
            onReady()
            return
        }
        if (isConnecting) return

        val client = existing ?: BillingClient.newBuilder(context.applicationContext)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build(),
            )
            .build()
            .also { billingClient = it }

        isConnecting = true
        runCatching {
            client.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        isConnecting = false
                        val ok = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                        _state.update { it.copy(isBillingConnected = ok) }
                        if (ok) {
                            onReady()
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        isConnecting = false
                        _state.update { it.copy(isBillingConnected = false) }
                    }
                },
            )
        }.onFailure {
            isConnecting = false
            _state.update { it.copy(isBillingConnected = false) }
        }
    }

    private fun queryAllProducts() {
        val client = billingClient ?: return
        if (!client.isReady) return

        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                WaxBillingProducts.subscriptionIds.map { id ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(id)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                },
            )
            .build()

        client.queryProductDetailsAsync(subsParams) { billingResult, queryResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                cacheAndUpdateOffers(queryResult.productDetailsList)
            }
        }

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                WaxBillingProducts.inAppIds.map { id ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(id)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                },
            )
            .build()

        client.queryProductDetailsAsync(inAppParams) { billingResult, queryResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                cacheAndUpdateOffers(queryResult.productDetailsList)
            }
        }
    }

    private fun cacheAndUpdateOffers(detailsList: List<ProductDetails>) {
        detailsList.forEach { productDetailsMap[it.productId] = it }
        _state.update { current ->
            val updatedOffers = current.offers.map { offer ->
                val details = productDetailsMap[offer.productId] ?: return@map offer
                val livePrice = if (offer.isSubscription) {
                    details.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                } else {
                    details.oneTimePurchaseOfferDetails?.formattedPrice
                }
                offer.copy(
                    displayPrice = livePrice ?: offer.fallbackPrice,
                    isAvailableFromStore = true,
                )
            }
            current.copy(offers = updatedOffers)
        }
    }

    private fun queryActivePurchases(userInitiatedRestore: Boolean) {
        val client = billingClient ?: return
        if (!client.isReady) return

        val collected = mutableListOf<Purchase>()
        val subsQuery = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inAppQuery = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        client.queryPurchasesAsync(subsQuery) { subsResult, subsPurchases ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                collected += subsPurchases
            }
            client.queryPurchasesAsync(inAppQuery) { inAppResult, inAppPurchases ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    collected += inAppPurchases
                }
                processPurchases(collected, userInitiatedRestore)
            }
        }
    }

    private fun processPurchases(purchases: List<Purchase>, userInitiatedRestore: Boolean) {
        val knownIds = (WaxBillingProducts.subscriptionIds + WaxBillingProducts.inAppIds).toSet()
        val matching = purchases.filter { p -> p.products.any { it in knownIds } }
        val hasPending = matching.any { it.purchaseState == Purchase.PurchaseState.PENDING }
        val purchased = matching.firstOrNull { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val activeId = purchased?.products?.firstOrNull { it in knownIds }

        if (purchased != null && !purchased.isAcknowledged) {
            val ackParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchased.purchaseToken)
                .build()
            billingClient?.acknowledgePurchase(ackParams) { _ -> }
        }

        scope.launch {
            preferencesStore.setActiveBillingProductId(activeId)
            _state.update { current ->
                val message = when {
                    activeId != null && userInitiatedRestore -> "Pro access restored from Google Play."
                    hasPending -> "Purchase is pending Play confirmation. Pro unlocks once settled."
                    userInitiatedRestore -> "No active WaxMatrix Pro purchase found for this account."
                    else -> current.statusMessage
                }
                current.copy(
                    activeProductId = activeId,
                    isPendingPurchase = hasPending,
                    isPro = current.debugProPreview || activeId != null,
                    statusMessage = message,
                )
            }
        }
    }
}
