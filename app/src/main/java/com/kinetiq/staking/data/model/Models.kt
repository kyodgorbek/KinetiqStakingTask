package com.kinetiq.staking.data.model

import java.math.BigDecimal
import java.math.BigInteger

data class WalletBalance(
    val hypeBalance: BigDecimal,
    val khypeBalance: BigDecimal,
    val address: String
)

data class StakingInfo(
    val minStakeAmount: BigDecimal,
    val maxStakeAmount: BigDecimal,
    val totalStaked: BigDecimal,
    val stakingCap: BigDecimal,
    val conversionRate: BigDecimal // HYPE to kHYPE rate
)

data class StakePreview(
    val hypeAmount: BigDecimal,
    val expectedKhype: BigDecimal,
    val conversionRate: BigDecimal,
    val estimatedGas: BigInteger,
    val gasPrice: BigInteger,
    val totalGasCost: BigDecimal
)

data class TransactionResult(
    val transactionHash: String,
    val blockNumber: BigInteger?,
    val status: TransactionStatus,
    val hypeStaked: BigDecimal,
    val khypeReceived: BigDecimal
)

enum class TransactionStatus {
    PENDING,
    CONFIRMED,
    FAILED
}

data class RpcRequest(
    val jsonrpc: String = "2.0",
    val method: String,
    val params: List<Any>,
    val id: Int = 1
)

data class RpcResponse<T>(
    val jsonrpc: String,
    val id: Int,
    val result: T?,
    val error: RpcError?
)

data class RpcError(
    val code: Int,
    val message: String,
    val data: String?
)
