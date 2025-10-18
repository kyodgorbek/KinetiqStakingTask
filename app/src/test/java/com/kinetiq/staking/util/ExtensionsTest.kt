package com.kinetiq.staking.util

import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal
import java.math.BigInteger

class ExtensionsTest {



    @Test
    fun `test BigDecimal toWei conversion`() {
        val ether = BigDecimal("1.0")
        val wei = ether.toWei(18)
        assertEquals(BigInteger("1000000000000000000"), wei)
    }

    @Test
    fun `test toDecimal and toWei roundtrip`() {
        val originalWei = BigInteger("1500000000000000000") // 1.5 ETH
        val ether = originalWei.toDecimal(18)
        val backToWei = ether.toWei(18)
        assertEquals(originalWei, backToWei)
    }

    @Test
    fun `test formatForDisplay with default decimals`() {
        val value = BigDecimal("123.456789012345")
        val formatted = value.formatForDisplay()
        assertEquals("123.456789", formatted)
    }

    @Test
    fun `test formatForDisplay with custom decimals`() {
        val value = BigDecimal("123.456789")
        val formatted = value.formatForDisplay(2)
        assertEquals("123.45", formatted)
    }

    @Test
    fun `test formatForDisplay strips trailing zeros`() {
        val value = BigDecimal("123.100000")
        val formatted = value.formatForDisplay()
        assertEquals("123.1", formatted)
    }

    @Test
    fun `test toBigDecimalOrNull with valid string`() {
        val result = "123.456".toBigDecimalOrNull()
        assertNotNull(result)
        assertEquals(BigDecimal("123.456"), result)
    }

    @Test
    fun `test toBigDecimalOrNull with invalid string`() {
        val result = "abc".toBigDecimalOrNull()
        assertNull(result)
    }

    @Test
    fun `test isValidAmount with valid amount`() {
        assertTrue("123.456".isValidAmount())
        assertTrue("0.001".isValidAmount())
        assertTrue("1000000".isValidAmount())
    }

    @Test
    fun `test isValidAmount with invalid amount`() {
        assertFalse("".isValidAmount())
        assertFalse("abc".isValidAmount())
        assertFalse("-123".isValidAmount())
        assertFalse("0".isValidAmount())
    }

    @Test
    fun `test shortenAddress`() {
        val address = "0x1234567890123456789012345678901234567890"
        val shortened = address.shortenAddress()
        assertEquals("0x1234...7890", shortened)
    }

    @Test
    fun `test shortenAddress with short address`() {
        val address = "0x12345"
        val shortened = address.shortenAddress()
        assertEquals("0x12345", shortened)
    }

    @Test
    fun `test ensureHexPrefix adds prefix when missing`() {
        val without = "1234567890"
        val with = without.ensureHexPrefix()
        assertEquals("0x1234567890", with)
    }

    @Test
    fun `test ensureHexPrefix keeps existing prefix`() {
        val with = "0x1234567890"
        val result = with.ensureHexPrefix()
        assertEquals("0x1234567890", result)
    }

    @Test
    fun `test removeHexPrefix removes prefix`() {
        val with = "0x1234567890"
        val without = with.removeHexPrefix()
        assertEquals("1234567890", without)
    }

    @Test
    fun `test removeHexPrefix with no prefix`() {
        val without = "1234567890"
        val result = without.removeHexPrefix()
        assertEquals("1234567890", result)
    }

    @Test
    fun `test formatTxHash shortens transaction hash`() {
        val txHash = "0x1234567890abcdef1234567890abcdef1234567890abcdef1234567890abcdef"
        val formatted = txHash.formatTxHash()
        assertEquals("0x1234...cdef", formatted)
    }
}
