package com.kinetiq.staking.data.remote

import com.kinetiq.staking.util.Constants
import org.web3j.crypto.Credentials
import org.web3j.protocol.Web3j
import org.web3j.protocol.core.DefaultBlockParameterName
import org.web3j.protocol.core.methods.response.EthSendTransaction
import org.web3j.protocol.core.methods.response.TransactionReceipt
import org.web3j.protocol.http.HttpService
import org.web3j.tx.RawTransactionManager
import org.web3j.tx.gas.DefaultGasProvider
import timber.log.Timber
import java.math.BigInteger

class Web3Provider(
    private val rpcUrl: String = Constants.HYPERLIQUID_RPC_URL
) {
    private val web3j: Web3j = Web3j.build(HttpService("https://mainnet.infura.io/v3/a6efaba178ae413da834724ead3d6ec4"))
    private lateinit var credentials: Credentials
    private lateinit var transactionManager: RawTransactionManager
    
    fun initialize(privateKey: String) {
        credentials = Credentials.create(privateKey)
        transactionManager = RawTransactionManager(
            web3j,
            credentials,
            Constants.HYPERLIQUID_CHAIN_ID
        )
        Timber.d("Web3Provider initialized with address: ${credentials.address}")
    }

    fun getAddress(): String = credentials.address
    
    suspend fun getHypeBalance(address: String): BigInteger {
        return try {
            val balance = web3j.ethGetBalance(address, DefaultBlockParameterName.LATEST)
                .sendAsync()
                .get()
            balance.balance ?: BigInteger.ZERO
        } catch (e: Exception) {
            Timber.e(e, "Error getting HYPE balance")
            throw e
        }
    }
    
    suspend fun getKhypeBalance(address: String, khypeAddress: String): BigInteger {
        return try {
            // ERC-20 balanceOf function signature: 0x70a08231
            val functionSignature = "0x70a08231"
            val paddedAddress = address.removePrefix("0x").padStart(64, '0')
            val data = functionSignature + paddedAddress
            
            val ethCall = web3j.ethCall(
                org.web3j.protocol.core.methods.request.Transaction.createEthCallTransaction(
                    address,
                    khypeAddress,
                    data
                ),
                DefaultBlockParameterName.LATEST
            ).sendAsync().get()
            
            val result = ethCall.value
            if (result == null || result == "0x") {
                BigInteger.ZERO
            } else {
                BigInteger(result.removePrefix("0x"), 16)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting kHYPE balance")
            BigInteger.ZERO
        }
    }
    
    suspend fun getGasPrice(): BigInteger {
        return try {
            val gasPrice = web3j.ethGasPrice().sendAsync().get()
            gasPrice.gasPrice
        } catch (e: Exception) {
            Timber.e(e, "Error getting gas price")
            DefaultGasProvider.GAS_PRICE
        }
    }
    
    suspend fun estimateGas(
        from: String,
        to: String,
        value: BigInteger,
        data: String = ""
    ): BigInteger {
        return try {

            val transaction = if (data.isEmpty()) {
                org.web3j.protocol.core.methods.request.Transaction.createEtherTransaction(from, null, null, null, to, value)
            } else {
                org.web3j.protocol.core.methods.request.Transaction.createFunctionCallTransaction(from, null, null, null, to, value, data)
            }

            val gasEstimate = web3j.ethEstimateGas(transaction).sendAsync().get()
            gasEstimate.amountUsed ?: Constants.DEFAULT_GAS_LIMIT
        } catch (e: Exception) {
            Timber.e(e, "Error estimating gas")
            Constants.DEFAULT_GAS_LIMIT
        }
    }
    
    suspend fun sendTransaction(
        to: String,
        value: BigInteger,
        gasPrice: BigInteger,
        gasLimit: BigInteger,
        data: String = ""
    ): String {
        return try {
            val nonce = getNonce(credentials.address)
            
            val rawTransaction = org.web3j.crypto.RawTransaction.createTransaction(
                nonce,
                gasPrice,
                gasLimit,
                to,
                value,
                data
            )
            
            val signedMessage = org.web3j.crypto.TransactionEncoder.signMessage(
                rawTransaction,
                Constants.HYPERLIQUID_CHAIN_ID,
                credentials
            )
            
            val hexValue = org.web3j.utils.Numeric.toHexString(signedMessage)
            
            val ethSendTransaction: EthSendTransaction = web3j.ethSendRawTransaction(hexValue)
                .sendAsync()
                .get()
            
            if (ethSendTransaction.hasError()) {
                throw Exception("Transaction error: ${ethSendTransaction.error.message}")
            }
            
            ethSendTransaction.transactionHash
                ?: throw Exception("No transaction hash returned")
        } catch (e: Exception) {
            Timber.e(e, "Error sending transaction")
            throw e
        }
    }
    suspend fun getTransactionReceipt(txHash: String): TransactionReceipt? {
        return try {
            val receipt = web3j.ethGetTransactionReceipt(txHash).sendAsync().get()
            receipt.transactionReceipt.orElse(null)
        } catch (e: Exception) {
            Timber.e(e, "Error getting transaction receipt")
            null
        }
    }
    suspend fun waitForTransactionReceipt(
        txHash: String,
        pollingInterval: Long = Constants.TX_POLL_INTERVAL_MS,
        timeout: Long = Constants.TX_CONFIRMATION_TIMEOUT_MS
    ): TransactionReceipt? {
        val startTime = System.currentTimeMillis()
        
        while (System.currentTimeMillis() - startTime < timeout) {
            val receipt = getTransactionReceipt(txHash)
            if (receipt != null) {
                return receipt
            }
            kotlinx.coroutines.delay(pollingInterval)
        }
        
        throw Exception("Transaction confirmation timeout")
    }
    
    suspend fun callContractFunction(
        contractAddress: String,
        functionData: String,
        from: String = credentials.address
    ): String {
        return try {
            val ethCall = web3j.ethCall(
                org.web3j.protocol.core.methods.request.Transaction.createEthCallTransaction(
                    from,
                    contractAddress,
                    functionData
                ),
                DefaultBlockParameterName.LATEST
            ).sendAsync().get()
            
            ethCall.value ?: "0x"
        } catch (e: Exception) {
            Timber.e(e, "Error calling contract function")
            throw e
        }
    }
    
    private suspend fun getNonce(address: String): BigInteger {
        return try {
            val nonce = web3j.ethGetTransactionCount(
                address,
                DefaultBlockParameterName.PENDING
            ).sendAsync().get()
            nonce.transactionCount
        } catch (e: Exception) {
            Timber.e(e, "Error getting nonce")
            BigInteger.ZERO
        }
    }
    
    suspend fun isConnected(): Boolean {
        return try {
//            web3j.web3ClientVersion().send()
            web3j.ethBlockNumber().sendAsync().get()
            true
        } catch (e: Exception) {
            Timber.e(e, "Not connected to network")
            false
        }
    }
    suspend fun getBlockNumber(): BigInteger {
        return try {
            val blockNumber = web3j.ethBlockNumber().sendAsync().get()
            blockNumber.blockNumber
        } catch (e: Exception) {
            Timber.e(e, "Error getting block number")
            BigInteger.ZERO
        }
    }
}
