package com.kinetiq.staking.domain.usecase

import com.kinetiq.staking.data.model.StakingInfo
import com.kinetiq.staking.data.model.WalletBalance
import com.kinetiq.staking.data.repository.StakingRepository
import com.kinetiq.staking.domain.model.ValidationError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import java.math.BigDecimal

class ValidateStakeAmountUseCaseTest {

    @Mock
    private lateinit var repository: StakingRepository

    private lateinit var validateStakeAmount: ValidateStakeAmountUseCase

    private val mockStakingInfo = StakingInfo(
        minStakeAmount = BigDecimal("1.0"),
        maxStakeAmount = BigDecimal("1000000.0"),
        totalStaked = BigDecimal("100000.0"),
        stakingCap = BigDecimal("5000000.0"),
        conversionRate = BigDecimal("1.0")
    )

    private val mockWalletBalance = WalletBalance(
        hypeBalance = BigDecimal("100.0"),
        khypeBalance = BigDecimal("50.0"),
        address = "0x1234567890123456789012345678901234567890"
    )

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        validateStakeAmount = ValidateStakeAmountUseCase(repository)
    }

    @Test
    fun `test empty amount returns Empty error`() = runBlocking {
        val result = validateStakeAmount("", mockStakingInfo, mockWalletBalance)
        assertTrue(result is ValidationError.Empty)
    }

    @Test
    fun `test invalid amount format returns Invalid error`() = runBlocking {
        val result = validateStakeAmount("abc", mockStakingInfo, mockWalletBalance)
        assertTrue(result is ValidationError.Invalid)
    }

    @Test
    fun `test negative amount returns Invalid error`() = runBlocking {
        val result = validateStakeAmount("-5", mockStakingInfo, mockWalletBalance)
        assertTrue(result is ValidationError.Invalid)
    }

    @Test
    fun `test zero amount returns Invalid error`() = runBlocking {
        val result = validateStakeAmount("0", mockStakingInfo, mockWalletBalance)
        assertTrue(result is ValidationError.Invalid)
    }

    @Test
    fun `test amount below minimum returns BelowMinimum error`() = runBlocking {
        val result = validateStakeAmount("0.5", mockStakingInfo, mockWalletBalance)
        assertTrue(result is ValidationError.BelowMinimum)
    }

    @Test
    fun `test amount above maximum returns AboveMaximum error`() = runBlocking {
        val result = validateStakeAmount("2000000", mockStakingInfo, mockWalletBalance)
        assertTrue(result is ValidationError.AboveMaximum)
    }

    @Test
    fun `test amount exceeds balance returns InsufficientBalance error`() = runBlocking {
        val result = validateStakeAmount("150", mockStakingInfo, mockWalletBalance)
        assertTrue(result is ValidationError.InsufficientBalance)
    }


    @Test
    fun `test valid amount returns null`() = runBlocking {
        val result = validateStakeAmount("50", mockStakingInfo, mockWalletBalance)
        assertNull(result)
    }

    @Test
    fun `test minimum valid amount returns null`() = runBlocking {
        val result = validateStakeAmount("1.0", mockStakingInfo, mockWalletBalance)
        assertNull(result)
    }

    @Test
    fun `test maximum valid amount within balance returns null`() = runBlocking {
        val result = validateStakeAmount("100", mockStakingInfo, mockWalletBalance)
        assertNull(result)
    }

    @Test
    fun `test validation without staking info`() = runBlocking {
        val result = validateStakeAmount("50", null, mockWalletBalance)
        // Should only validate format and balance
        assertNull(result)
    }

    @Test
    fun `test validation without wallet balance`() = runBlocking {
        val result = validateStakeAmount("50", mockStakingInfo, null)
        // Should only validate format and limits
        assertNull(result)
    }

    @Test
    fun `test decimal amount validation`() = runBlocking {
        val result = validateStakeAmount("10.5", mockStakingInfo, mockWalletBalance)
        assertNull(result)
    }

    @Test
    fun `test very small decimal amount`() = runBlocking {
        val result = validateStakeAmount("0.000001", mockStakingInfo, mockWalletBalance)
        assertTrue(result is ValidationError.BelowMinimum)
    }
}
