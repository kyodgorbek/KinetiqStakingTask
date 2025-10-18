package com.kinetiq.staking.util

import java.math.BigInteger

object Constants {
    const val HYPERLIQUID_CHAIN_ID = 999L
    const val HYPERLIQUID_RPC_URL = "https://api.hyperliquid.xyz/rpc"
    const val EXPLORER_BASE_URL = "https://explorer.hyperliquid.xyz"
    
    const val STAKING_MANAGER_ADDRESS = "0x393D0B87Ed38fc779FD9611144aE649BA6082109"
    const val KHYPE_TOKEN_ADDRESS = "0xfD739d4e423301CE9385c1fb8850539D657C296D"
    const val HYPE_TOKEN_ADDRESS =  "0x0000000000000000000000000000000000000000"
    
    val MIN_STAKE_AMOUNT = BigInteger.valueOf(1000000000000000000L)
    val MAX_STAKE_AMOUNT = BigInteger.valueOf(1000000).multiply(BigInteger.TEN.pow(18))
    
    const val HYPE_DECIMALS = 18
    const val KHYPE_DECIMALS = 18
    
    val DEFAULT_GAS_LIMIT = BigInteger.valueOf(300000L)
    val GAS_PRICE_BUFFER_PERCENTAGE = 10
    
    const val TX_CONFIRMATION_TIMEOUT_MS = 60000L
    const val TX_POLL_INTERVAL_MS = 2000L
    
    const val HTTP_TIMEOUT_MS = 30000L
    const val MAX_RETRIES = 3
    
    // Test Configuration (FOR TESTING ONLY - DO NOT USE IN PRODUCTION)
    const val TEST_PRIVATE_KEY = "0x0000000000000000000000000000000000000000000000000000000000000001"
    
    const val DECIMAL_PLACES = 6
}
