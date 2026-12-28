package com.northfield.baitlog.data.billing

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppTier {
    FREE,
    PRO,
}

object ProProductIds {
    const val MONTHLY = "baitlog_pro_monthly"
    const val YEARLY = "baitlog_pro_yearly"
    const val LIFETIME = "baitlog_pro_lifetime"

    val subscriptionIds = listOf(MONTHLY, YEARLY)
    val oneTimeIds = listOf(LIFETIME)
}

data class BillingOffer(
    val productId: String,
    val formattedPrice: String,
    val isBestValue: Boolean,
    val isSubscription: Boolean,
    val productDetails: ProductDetails? = null,
)

data class BillingUiState(
    val isConnected: Boolean = false,
    val hasPlayProEntitlement: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val offers: List<BillingOffer> = defaultFallbackOffers(),
    val statusMessage: String? = null,
) {
    companion object {
        fun defaultFallbackOffers(): List<BillingOffer> = listOf(
            BillingOffer(
                productId = ProProductIds.MONTHLY,
                formattedPrice = "$5.99",
                isBestValue = false,
                isSubscription = true,
            ),
            BillingOffer(
                productId = ProProductIds.YEARLY,
                formattedPrice = "$39.99",
                isBestValue = true,
                isSubscription = true,
            ),
            BillingOffer(
                productId = ProProductIds.LIFETIME,
                formattedPrice = "$69.99",
                isBestValue = false,
                isSubscription = false,
            ),
        )
    }
}

class PlayBillingRepository(
    context: Context,
) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enableAutoServiceReconnection()
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun connectAndRefresh() {
        if (billingClient.isReady) {
            queryCatalog()
            refreshPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        val ready = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                        _state.update { it.copy(isConnected = ready) }
                        if (ready) {
                            queryCatalog()
                            refreshPurchases()
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isConnected = false) }
                    }
                },
            )
        }
    }

    fun refreshPurchases() {
        if (!billingClient.isReady) return
        val activePurchased = mutableSetOf<String>()
        var sawPending = false

        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsPurchases ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                processPurchaseList(subsPurchases, activePurchased) { pending ->
                    if (pending) sawPending = true
                }
            }
            val inAppParams = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
            billingClient.queryPurchasesAsync(inAppParams) { inAppResult, inAppPurchases ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    processPurchaseList(inAppPurchases, activePurchased) { pending ->
                        if (pending) sawPending = true
                    }
                }
                _state.update {
                    it.copy(
                        hasPlayProEntitlement = activePurchased.isNotEmpty(),
                        hasPendingPurchase = sawPending,
                    )
                }
            }
        }
    }

    fun launchPurchase(
        activity: Activity,
        productId: String,
    ) {
        if (!billingClient.isReady) {
            _state.update {
                it.copy(statusMessage = "Google Play Billing unavailable offline. Use Test Pro Preview in Settings.")
            }
            connectAndRefresh()
            return
        }
        val offer = _state.value.offers.firstOrNull { it.productId == productId }
        val details = offer?.productDetails
        if (details == null) {
            _state.update {
                it.copy(statusMessage = "Play Store offer not loaded yet. Tap Restore Purchases or check network.")
            }
            queryCatalog()
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (offer.isSubscription) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.update {
                    it.copy(statusMessage = "Subscription offer unavailable right now. Tap Restore Purchases.")
                }
                queryCatalog()
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    val active = mutableSetOf<String>()
                    var pending = false
                    processPurchaseList(purchases, active) { isPend ->
                        if (isPend) pending = true
                    }
                    _state.update {
                        it.copy(
                            hasPlayProEntitlement = active.isNotEmpty() || it.hasPlayProEntitlement,
                            hasPendingPurchase = pending,
                            statusMessage = when {
                                active.isNotEmpty() -> "BaitLog Pro unlocked."
                                pending -> "Purchase pending verification. Pro unlocks once payment settles."
                                else -> it.statusMessage
                            },
                        )
                    }
                }
            }

            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled.") }
            }

            else -> {
                _state.update {
                    it.copy(statusMessage = "Play Billing status (${billingResult.responseCode}): ${billingResult.debugMessage}")
                }
            }
        }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    private fun queryCatalog() {
        val subsProducts = ProProductIds.subscriptionIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(subsProducts)
            .build()

        val loadedDetails = mutableMapOf<String, ProductDetails>()
        billingClient.queryProductDetailsAsync(subsParams) { result, productDetailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                productDetailsResult.productDetailsList.forEach { details ->
                    loadedDetails[details.productId] = details
                }
            }
            val inAppProducts = ProProductIds.oneTimeIds.map { id ->
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(id)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            }
            val inAppParams = QueryProductDetailsParams.newBuilder()
                .setProductList(inAppProducts)
                .build()

            billingClient.queryProductDetailsAsync(inAppParams) { inAppRes, inAppDetailsResult ->
                if (inAppRes.responseCode == BillingClient.BillingResponseCode.OK) {
                    inAppDetailsResult.productDetailsList.forEach { details ->
                        loadedDetails[details.productId] = details
                    }
                }
                if (loadedDetails.isNotEmpty()) {
                    _state.update { current ->
                        current.copy(
                            offers = current.offers.map { offer ->
                                val pd = loadedDetails[offer.productId]
                                if (pd == null) {
                                    offer
                                } else {
                                    val price = if (offer.isSubscription) {
                                        pd.subscriptionOfferDetails
                                            ?.firstOrNull()
                                            ?.pricingPhases
                                            ?.pricingPhaseList
                                            ?.firstOrNull()
                                            ?.formattedPrice
                                            ?: offer.formattedPrice
                                    } else {
                                        pd.oneTimePurchaseOfferDetails?.formattedPrice
                                            ?: offer.formattedPrice
                                    }
                                    offer.copy(formattedPrice = price, productDetails = pd)
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    private fun processPurchaseList(
        purchases: List<Purchase>,
        activeOut: MutableSet<String>,
        onPending: (Boolean) -> Unit,
    ) {
        purchases.forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> handlePurchasedItem(purchase, activeOut)
                Purchase.PurchaseState.PENDING -> onPending(true)
                else -> Unit
            }
        }
    }

    private fun handlePurchasedItem(
        purchase: Purchase,
        activeOut: MutableSet<String>,
    ) {
        val validProducts = setOf(
            ProProductIds.MONTHLY,
            ProProductIds.YEARLY,
            ProProductIds.LIFETIME,
        )
        if (purchase.products.none { it in validProducts }) return
        activeOut.addAll(purchase.products)
        if (!purchase.isAcknowledged) {
            val ackParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.acknowledgePurchase(ackParams) { ackResult ->
                if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    _state.update {
                        it.copy(
                            statusMessage = "Purchase acknowledgment delayed (${ackResult.responseCode}). " +
                                "Tap Restore Purchases if Pro does not stay unlocked.",
                        )
                    }
                }
            }
        }
    }

    fun close() {
        runCatching { billingClient.endConnection() }
    }
}
