package com.kinetiq.staking.data.repository

import com.kinetiq.staking.data.model.*
import com.kinetiq.staking.data.remote.ContractInteractor
import com.kinetiq.staking.data.remote.Web3Provider
import com.kinetiq.staking.util.Constants
import com.kinetiq.staking.util.Result
import com.kinetiq.staking.util.toDecimal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.math.BigDecimal
import java.math.BigInteger

class StakingRepository(
    private val web3Provider: Web3Provider,
    private val contractInteractor: ContractInteractor
) {
    
    fun initializeWallet(privateKey: String) {
        web3Provider.initialize(privateKey)
    }
    
    fun getWalletAddress(): String {
        return web3Provider.getAddress()
    }
    
    suspend fun getWalletBalance(): Result<WalletBalance> = withContext(Dispatchers.IO) {
        try {
            val address = web3Provider.getAddress()
            
            val hypeBalance = web3Provider.getHypeBalance(address)
            val khypeBalance = web3Provider.getKhypeBalance(address, Constants.KHYPE_TOKEN_ADDRESS)
            
            Result.Success(
                WalletBalance(
                    hypeBalance = hypeBalance.toDecimal(),
                    khypeBalance = khypeBalance.toDecimal(),
                    address = address
                )
            )
        } catch (e: Exception) {
            Timber.e(e, "Error getting wallet balance")
            Result.Error(
                exception = e,
                message = "Failed to fetch balances: ${e.message}"
            )
        }
    }
    
    suspend fun getStakingInfo(): Result<StakingInfo> = withContext(Dispatchers.IO) {
        try {
            val minStake = contractInteractor.getMinimumStake()
            val maxStake = contractInteractor.getMaximumStake()
            val totalStaked = contractInteractor.getTotalStaked()
            
            // Get conversion rate for 1 HYPE
            val oneHype = BigInteger.TEN.pow(Constants.HYPE_DECIMALS)
            val conversionRate = contractInteractor.getConversionRate(oneHype)
            
            Result.Success(
                StakingInfo(
                    minStakeAmount = minStake.toDecimal(),
                    maxStakeAmount = maxStake.toDecimal(),
                    totalStaked = totalStaked.toDecimal(),
                    stakingCap = maxStake.toDecimal().multiply(BigDecimal.valueOf(1000)), // Example cap
                    conversionRate = conversionRate
                )
            )
        } catch (e: Exception) {
            Timber.e(e, "Error getting staking info")
            Result.Error(
                exception = e,
                message = "Failed to fetch staking info: ${e.message}"
            )
        }
    }
    
    suspend fun previewStake(hypeAmount: BigInteger): Result<StakePreview> = withContext(Dispatchers.IO) {
        try {
            val expectedKhype = contractInteractor.previewStake(hypeAmount)
            val conversionRate = contractInteractor.getConversionRate(hypeAmount)
            
            // Estimate gas
            val address = web3Provider.getAddress()
            val stakeData = contractInteractor.encodeStakeFunction()
            val estimatedGas = web3Provider.estimateGas(
                from = address,
                to = Constants.STAKING_MANAGER_ADDRESS,
                value = hypeAmount,
                data = stakeData
            )
            
            val gasPrice = web3Provider.getGasPrice()
            
            val adjustedGasPrice = gasPrice.multiply(
                BigInteger.valueOf(100 + Constants.GAS_PRICE_BUFFER_PERCENTAGE.toLong())
            ).divide(BigInteger.valueOf(100))
            
            val totalGasCost = estimatedGas.multiply(adjustedGasPrice)
            
            Result.Success(
                StakePreview(
                    hypeAmount = hypeAmount.toDecimal(),
                    expectedKhype = expectedKhype.toDecimal(),
                    conversionRate = conversionRate,
                    estimatedGas = estimatedGas,
                    gasPrice = adjustedGasPrice,
                    totalGasCost = totalGasCost.toDecimal()
                )
            )
        } catch (e: Exception) {
            Timber.e(e, "Error previewing stake")
            Result.Error(
                exception = e,
                message = "Failed to preview stake: ${e.message}"
            )
        }
    }
    
    suspend fun executeStake(
        hypeAmount: BigInteger,
        gasPrice: BigInteger,
        gasLimit: BigInteger
    ): Result<TransactionResult> = withContext(Dispatchers.IO) {
        try {
            val txHash = contractInteractor.executeStake(hypeAmount, gasPrice, gasLimit)
            
            val receipt = web3Provider.waitForTransactionReceipt(txHash)
            
            if (receipt == null) {
                return@withContext Result.Error(
                    exception = Exception("Transaction not confirmed"),
                    message = "Transaction confirmation timeout"
                )
            }
            
            val isSuccess = receipt.isStatusOK
            
            if (!isSuccess) {
                return@withContext Result.Error(
                    exception = Exception("Transaction failed"),
                    message = "Transaction reverted"
                )
            }
            
            val (hypeStaked, khypeReceived) = contractInteractor.parseStakedEvent(receipt.logs)
                ?: Pair(hypeAmount, hypeAmount) // Fallback if event parsing fails
            
            Result.Success(
                TransactionResult(
                    transactionHash = txHash,
                    blockNumber = receipt.blockNumber,
                    status = TransactionStatus.CONFIRMED,
                    hypeStaked = hypeStaked.toDecimal(),
                    khypeReceived = khypeReceived.toDecimal()
                )
            )
        } catch (e: Exception) {
            Timber.e(e, "Error executing stake")
            Result.Error(
                exception = e,
                message = "Staking failed: ${e.message}"
            )
        }
    }
    
    suspend fun checkConnection(): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val isConnected = web3Provider.isConnected()
            Result.Success(isConnected)
        } catch (e: Exception) {
            Timber.e(e, "Error checking connection")
            Result.Error(
                exception = e,
                message = "Network error: ${e.message}"
            )
        }
    }
}
