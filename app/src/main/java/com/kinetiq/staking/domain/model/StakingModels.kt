package com.kinetiq.staking.domain.model

import java.math.BigDecimal


data class StakingState(
    val walletAddress: String = "",
    val hypeBalance: BigDecimal = BigDecimal.ZERO,
    val khypeBalance: BigDecimal = BigDecimal.ZERO,
    val stakeAmount: String = "",
    val expectedKhype: BigDecimal = BigDecimal.ZERO,
    val conversionRate: BigDecimal = BigDecimal.ZERO,
    val minStake: BigDecimal = BigDecimal.ZERO,
    val maxStake: BigDecimal = BigDecimal.ZERO,
    val isLoading: Boolean = false,
    val error: String? = null,
    val transactionHash: String? = null,
    val validationError: ValidationError? = null
)


sealed class ValidationError(val message: String) {
    object Empty : ValidationError("Please enter an amount")
    object Invalid : ValidationError("Invalid amount format")
    object BelowMinimum : ValidationError("Amount below minimum stake")
    object AboveMaximum : ValidationError("Amount exceeds maximum stake")
    object InsufficientBalance : ValidationError("Insufficient HYPE balance")
    object ExceedsStakingCap : ValidationError("Amount exceeds staking capacity")
}


sealed class StakingEvent {
    data class AmountChanged(val amount: String) : StakingEvent()
    object StakeClicked : StakingEvent()
    object PreviewClicked : StakingEvent()
    object DismissError : StakingEvent()
    object RefreshBalances : StakingEvent()
}


sealed class StakingEffect {
    data class ShowError(val message: String) : StakingEffect()
    data class ShowSuccess(val message: String, val txHash: String) : StakingEffect()
    data class NavigateToExplorer(val txHash: String) : StakingEffect()
}
