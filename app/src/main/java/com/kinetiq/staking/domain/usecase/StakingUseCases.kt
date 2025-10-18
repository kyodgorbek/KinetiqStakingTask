package com.kinetiq.staking.domain.usecase

import com.kinetiq.staking.data.model.StakePreview
import com.kinetiq.staking.data.model.StakingInfo
import com.kinetiq.staking.data.model.TransactionResult
import com.kinetiq.staking.data.model.WalletBalance
import com.kinetiq.staking.data.repository.StakingRepository
import com.kinetiq.staking.domain.model.ValidationError
import com.kinetiq.staking.util.Result
import com.kinetiq.staking.util.toBigDecimalOrNull
import com.kinetiq.staking.util.toWei
import java.math.BigDecimal
import java.math.BigInteger


class GetWalletBalanceUseCase(
    private val repository: StakingRepository
) {
    suspend operator fun invoke(): Result<WalletBalance> {
        return repository.getWalletBalance()
    }
}


class GetStakingInfoUseCase(
    private val repository: StakingRepository
) {
    suspend operator fun invoke(): Result<StakingInfo> {
        return repository.getStakingInfo()
    }
}

class ValidateStakeAmountUseCase(
    private val repository: StakingRepository
) {
    suspend operator fun invoke(
        amountString: String,
        stakingInfo: StakingInfo?,
        walletBalance: WalletBalance?
    ): ValidationError? {
        if (amountString.isEmpty()) {
            return ValidationError.Empty
        }
        
        val amount = amountString.toBigDecimalOrNull()
            ?: return ValidationError.Invalid
        
        if (amount <= BigDecimal.ZERO) {
            return ValidationError.Invalid
        }
        
        if (stakingInfo != null && amount < stakingInfo.minStakeAmount) {
            return ValidationError.BelowMinimum
        }
        
        if (stakingInfo != null && amount > stakingInfo.maxStakeAmount) {
            return ValidationError.AboveMaximum
        }
        
        if (walletBalance != null && amount > walletBalance.hypeBalance) {
            return ValidationError.InsufficientBalance
        }
        
        if (stakingInfo != null) {
            val newTotal = stakingInfo.totalStaked + amount
            if (newTotal > stakingInfo.stakingCap) {
                return ValidationError.ExceedsStakingCap
            }
        }
        
        return null
    }
}

class PreviewStakeUseCase(
    private val repository: StakingRepository
) {
    suspend operator fun invoke(amount: BigDecimal): Result<StakePreview> {
        val amountWei = amount.toWei()
        return repository.previewStake(amountWei)
    }
}

class ExecuteStakeUseCase(
    private val repository: StakingRepository
) {
    suspend operator fun invoke(
        amount: BigDecimal,
        gasPrice: BigInteger,
        gasLimit: BigInteger
    ): Result<TransactionResult> {
        val amountWei = amount.toWei()
        return repository.executeStake(amountWei, gasPrice, gasLimit)
    }
}

class CheckNetworkConnectionUseCase(
    private val repository: StakingRepository
) {
    suspend operator fun invoke(): Result<Boolean> {
        return repository.checkConnection()
    }
}
