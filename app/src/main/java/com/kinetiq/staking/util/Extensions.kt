package com.kinetiq.staking.util

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode


fun BigInteger.toDecimal(decimals: Int = Constants.HYPE_DECIMALS): BigDecimal {
    return BigDecimal(this).divide(
        BigDecimal.TEN.pow(decimals),
        decimals,
        RoundingMode.DOWN
    )
}

fun BigDecimal.toWei(decimals: Int = Constants.HYPE_DECIMALS): BigInteger {
    return this.multiply(BigDecimal.TEN.pow(decimals))
        .setScale(0, RoundingMode.DOWN)
        .toBigInteger()
}

fun BigDecimal.formatForDisplay(decimalPlaces: Int = Constants.DECIMAL_PLACES): String {
    return this.setScale(decimalPlaces, RoundingMode.DOWN).stripTrailingZeros().toPlainString()
}

fun String.toBigDecimalOrNull(): BigDecimal? {
    return try {
        BigDecimal(this)
    } catch (e: Exception) {
        null
    }
}

fun String.isValidAmount(): Boolean {
    if (this.isEmpty()) return false
    return try {
        val value = BigDecimal(this)
        value > BigDecimal.ZERO
    } catch (e: Exception) {
        false
    }
}

fun String.shortenAddress(): String {
    if (this.length <= 10) return this
    return "${take(6)}...${takeLast(4)}"
}

fun String.formatTxHash(): String {
    return shortenAddress()
}

fun String.ensureHexPrefix(): String {
    return if (startsWith("0x")) this else "0x$this"
}

fun String.removeHexPrefix(): String {
    return if (startsWith("0x")) substring(2) else this
}
