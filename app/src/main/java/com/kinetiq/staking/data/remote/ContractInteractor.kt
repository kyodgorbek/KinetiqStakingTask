package com.kinetiq.staking.data.remote

import com.kinetiq.staking.util.Constants
import org.web3j.abi.FunctionEncoder
import org.web3j.abi.FunctionReturnDecoder
import org.web3j.abi.TypeReference
import org.web3j.abi.datatypes.Function
import org.web3j.abi.datatypes.Type
import org.web3j.abi.datatypes.generated.Uint256
import timber.log.Timber
import java.math.BigDecimal
import java.math.BigInteger

class ContractInteractor(
    private val web3Provider: Web3Provider
) {

    suspend fun getConversionRate(hypeAmount: BigInteger): BigDecimal {
        return try {
            val function = Function(
                "previewDeposit",
                listOf(Uint256(hypeAmount)),
                listOf(object : TypeReference<Uint256>() {})
            )
            
            val encodedFunction = FunctionEncoder.encode(function)
            val result = web3Provider.callContractFunction(
                Constants.STAKING_MANAGER_ADDRESS,
                encodedFunction
            )
            
            val returnValues = FunctionReturnDecoder.decode(
                result,
                function.outputParameters
            )
            
            if (returnValues.isNotEmpty()) {
                val khypeAmount = (returnValues[0] as Uint256).value
                BigDecimal(khypeAmount).divide(BigDecimal(hypeAmount), 18, BigDecimal.ROUND_DOWN)
            } else {
                BigDecimal.ONE
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting conversion rate")
            BigDecimal.ONE
        }
    }

    suspend fun previewStake(hypeAmount: BigInteger): BigInteger {
        return try {
            val function = Function(
                "previewDeposit",
                listOf(Uint256(hypeAmount)),
                listOf(object : TypeReference<Uint256>() {})
            )
            
            val encodedFunction = FunctionEncoder.encode(function)
            val result = web3Provider.callContractFunction(
                Constants.STAKING_MANAGER_ADDRESS,
                encodedFunction
            )
            
            val returnValues = FunctionReturnDecoder.decode(
                result,
                function.outputParameters
            )
            
            if (returnValues.isNotEmpty()) {
                (returnValues[0] as Uint256).value
            } else {
                hypeAmount
            }
        } catch (e: Exception) {
            Timber.e(e, "Error previewing stake")
            hypeAmount
        }
    }

    suspend fun getMinimumStake(): BigInteger {
        return try {
            val function = Function(
                "minDeposit",
                emptyList(),
                listOf(object : TypeReference<Uint256>() {})
            )
            
            val encodedFunction = FunctionEncoder.encode(function)
            val result = web3Provider.callContractFunction(
                Constants.STAKING_MANAGER_ADDRESS,
                encodedFunction
            )
            
            val returnValues = FunctionReturnDecoder.decode(
                result,
                function.outputParameters
            )
            
            if (returnValues.isNotEmpty()) {
                (returnValues[0] as Uint256).value
            } else {
                Constants.MIN_STAKE_AMOUNT
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting minimum stake")
            Constants.MIN_STAKE_AMOUNT
        }
    }

    suspend fun getMaximumStake(): BigInteger {
        return try {
            val function = Function(
                "maxDeposit",
                emptyList(),
                listOf(object : TypeReference<Uint256>() {})
            )
            
            val encodedFunction = FunctionEncoder.encode(function)
            val result = web3Provider.callContractFunction(
                Constants.STAKING_MANAGER_ADDRESS,
                encodedFunction
            )
            
            val returnValues = FunctionReturnDecoder.decode(
                result,
                function.outputParameters
            )
            
            if (returnValues.isNotEmpty()) {
                (returnValues[0] as Uint256).value
            } else {
                Constants.MAX_STAKE_AMOUNT
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting maximum stake")
            Constants.MAX_STAKE_AMOUNT
        }
    }

    suspend fun getTotalStaked(): BigInteger {
        return try {
            val function = Function(
                "totalAssets",
                emptyList(),
                listOf(object : TypeReference<Uint256>() {})
            )
            
            val encodedFunction = FunctionEncoder.encode(function)
            val result = web3Provider.callContractFunction(
                Constants.STAKING_MANAGER_ADDRESS,
                encodedFunction
            )
            
            val returnValues = FunctionReturnDecoder.decode(
                result,
                function.outputParameters
            )
            
            if (returnValues.isNotEmpty()) {
                (returnValues[0] as Uint256).value
            } else {
                BigInteger.ZERO
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting total staked")
            BigInteger.ZERO
        }
    }

    fun encodeStakeFunction(): String {

        val function = Function(
            "stake",
            emptyList<Type<*>>(),
            emptyList()
        )
        
        return FunctionEncoder.encode(function)
    }

    suspend fun executeStake(
        hypeAmount: BigInteger,
        gasPrice: BigInteger,
        gasLimit: BigInteger
    ): String {
        return try {
            val stakeData = encodeStakeFunction()
            
            val txHash = web3Provider.sendTransaction(
                to = Constants.STAKING_MANAGER_ADDRESS,
                value = hypeAmount,
                gasPrice = gasPrice,
                gasLimit = gasLimit,
                data = stakeData
            )
            
            Timber.d("Stake transaction sent: $txHash")
            txHash
        } catch (e: Exception) {
            Timber.e(e, "Error executing stake")
            throw e
        }
    }

    fun parseStakedEvent(logs: List<org.web3j.protocol.core.methods.response.Log>): Pair<BigInteger, BigInteger>? {
        return try {
            val eventSignature = "0x..." // Calculate from keccak256("Staked(address,uint256,uint256)")
            
            logs.firstOrNull { it.topics[0] == eventSignature }?.let { log ->

                val hypeAmount = BigInteger(log.data.substring(2, 66), 16)
                val khypeAmount = BigInteger(log.data.substring(66, 130), 16)
                
                Pair(hypeAmount, khypeAmount)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error parsing Staked event")
            null
        }
    }
}
