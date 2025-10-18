package com.kinetiq.staking.presentation.stake

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kinetiq.staking.domain.model.StakingEffect
import com.kinetiq.staking.domain.model.StakingEvent
import com.kinetiq.staking.domain.model.StakingState
import com.kinetiq.staking.domain.usecase.*
import com.kinetiq.staking.util.Result
import com.kinetiq.staking.util.formatForDisplay
import com.kinetiq.staking.util.toBigDecimalOrNull
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import java.math.BigDecimal

class StakingViewModel(
    private val getWalletBalance: GetWalletBalanceUseCase,
    private val getStakingInfo: GetStakingInfoUseCase,
    private val validateStakeAmount: ValidateStakeAmountUseCase,
    private val previewStake: PreviewStakeUseCase,
    private val executeStake: ExecuteStakeUseCase,
    private val checkNetworkConnection: CheckNetworkConnectionUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(StakingState())
    val state: StateFlow<StakingState> = _state.asStateFlow()
    
    private val _effect = Channel<StakingEffect>()
    val effect: Flow<StakingEffect> = _effect.receiveAsFlow()
    
    private var cachedStakingInfo: com.kinetiq.staking.data.model.StakingInfo? = null
    private var cachedWalletBalance: com.kinetiq.staking.data.model.WalletBalance? = null
    
    init {
        loadInitialData()
    }

    fun handleEvent(event: StakingEvent) {
        when (event) {
            is StakingEvent.AmountChanged -> onAmountChanged(event.amount)
            is StakingEvent.StakeClicked -> onStakeClicked()
            is StakingEvent.PreviewClicked -> onPreviewClicked()
            is StakingEvent.DismissError -> onDismissError()
            is StakingEvent.RefreshBalances -> loadInitialData()
        }
    }
    
    private fun loadInitialData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            
            when (val connectionResult = checkNetworkConnection()) {
                is Result.Success -> {
                    if (!connectionResult.data) {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = "Not connected to Hyperliquid network"
                            )
                        }
                        return@launch
                    }
                }
                is Result.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = connectionResult.message ?: "Network error"
                        )
                    }
                    return@launch
                }
                else -> {}
            }
            
            when (val balanceResult = getWalletBalance()) {
                is Result.Success -> {
                    cachedWalletBalance = balanceResult.data
                    _state.update {
                        it.copy(
                            walletAddress = balanceResult.data.address,
                            hypeBalance = balanceResult.data.hypeBalance,
                            khypeBalance = balanceResult.data.khypeBalance
                        )
                    }
                }
                is Result.Error -> {
                    Timber.e("Error loading balance: ${balanceResult.message}")
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = balanceResult.message ?: "Failed to load balance"
                        )
                    }
                    return@launch
                }
                else -> {}
            }
            
            when (val infoResult = getStakingInfo()) {
                is Result.Success -> {
                    cachedStakingInfo = infoResult.data
                    _state.update {
                        it.copy(
                            minStake = infoResult.data.minStakeAmount,
                            maxStake = infoResult.data.maxStakeAmount,
                            conversionRate = infoResult.data.conversionRate,
                            isLoading = false
                        )
                    }
                }
                is Result.Error -> {
                    Timber.e("Error loading staking info: ${infoResult.message}")
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = infoResult.message ?: "Failed to load staking info"
                        )
                    }
                }
                else -> {}
            }
        }
    }

    private fun onAmountChanged(amount: String) {
        viewModelScope.launch {
            _state.update { it.copy(stakeAmount = amount, validationError = null) }
            
            // Validate amount
            val validationError = validateStakeAmount(
                amount,
                cachedStakingInfo,
                cachedWalletBalance
            )
            
            // Calculate expected kHYPE
            val amountDecimal = amount.toBigDecimalOrNull()
            val expectedKhype = if (amountDecimal != null && amountDecimal > BigDecimal.ZERO) {
                amountDecimal.multiply(_state.value.conversionRate)
            } else {
                BigDecimal.ZERO
            }
            
            _state.update {
                it.copy(
                    validationError = validationError,
                    expectedKhype = expectedKhype
                )
            }
        }
    }

    private fun onPreviewClicked() {
        viewModelScope.launch {
            val amount = _state.value.stakeAmount.toBigDecimalOrNull() ?: return@launch
            
            _state.update { it.copy(isLoading = true, error = null) }
            
            when (val result = previewStake(amount)) {
                is Result.Success -> {
                    _state.update {
                        it.copy(
                            expectedKhype = result.data.expectedKhype,
                            isLoading = false
                        )
                    }
                    
                    val message = buildString {
                        append("Stake Preview:\n")
                        append("HYPE: ${result.data.hypeAmount.formatForDisplay()}\n")
                        append("Expected kHYPE: ${result.data.expectedKhype.formatForDisplay()}\n")
                        append("Rate: ${result.data.conversionRate.formatForDisplay()}\n")
                        append("Estimated Gas: ${result.data.totalGasCost.formatForDisplay(4)} HYPE")
                    }
                    
                    _effect.send(StakingEffect.ShowSuccess(message, ""))
                }
                is Result.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = result.message ?: "Failed to preview stake"
                        )
                    }
                }
                else -> {}
            }
        }
    }

    private fun onStakeClicked() {
        viewModelScope.launch {
            val amount = _state.value.stakeAmount.toBigDecimalOrNull()
            
            if (amount == null || amount <= BigDecimal.ZERO) {
                _effect.send(StakingEffect.ShowError("Invalid amount"))
                return@launch
            }
            
            val validationError = validateStakeAmount(
                _state.value.stakeAmount,
                cachedStakingInfo,
                cachedWalletBalance
            )
            
            if (validationError != null) {
                _state.update { it.copy(validationError = validationError) }
                _effect.send(StakingEffect.ShowError(validationError.message))
                return@launch
            }
            
            _state.update { it.copy(isLoading = true, error = null) }
            
            val preview = when (val previewResult = previewStake(amount)) {
                is Result.Success -> previewResult.data
                is Result.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Failed to estimate gas"
                        )
                    }
                    return@launch
                }
                else -> return@launch
            }
            
            when (val result = executeStake(
                amount = amount,
                gasPrice = preview.gasPrice,
                gasLimit = preview.estimatedGas
            )) {
                is Result.Success -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            transactionHash = result.data.transactionHash,
                            stakeAmount = "" // Clear input
                        )
                    }
                    
                    val message = buildString {
                        append("Stake successful!\n")
                        append("Staked: ${result.data.hypeStaked.formatForDisplay()} HYPE\n")
                        append("Received: ${result.data.khypeReceived.formatForDisplay()} kHYPE")
                    }
                    
                    _effect.send(
                        StakingEffect.ShowSuccess(
                            message,
                            result.data.transactionHash
                        )
                    )
                    
                    loadInitialData()
                }
                is Result.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = result.message ?: "Staking failed"
                        )
                    }
                    _effect.send(
                        StakingEffect.ShowError(
                            result.message ?: "Staking failed"
                        )
                    )
                }
                else -> {}
            }
        }
    }

    private fun onDismissError() {
        _state.update { it.copy(error = null, validationError = null) }
    }
}
