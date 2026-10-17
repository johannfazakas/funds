package ro.jf.funds.analytics.service.domain

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import ro.jf.funds.platform.api.model.FinancialUnit

data class UnitAmounts(
    private val byUnit: Map<FinancialUnit, BigDecimal> = emptyMap(),
) {
    val units: Set<FinancialUnit> get() = byUnit.keys
    val entries get() = byUnit.entries

    operator fun get(unit: FinancialUnit): BigDecimal = byUnit[unit] ?: BigDecimal.ZERO

    operator fun plus(other: UnitAmounts): UnitAmounts =
        UnitAmounts((units + other.units).associateWith { this[it] + other[it] })

    companion object {
        val EMPTY = UnitAmounts()
    }
}

class BucketedUnitAmounts(
    private val byBucket: Map<LocalDateTime, UnitAmounts>,
) {
    val units: Set<FinancialUnit> = byBucket.values.flatMap { it.units }.toSet()

    fun getBucket(bucketDateTime: LocalDateTime): UnitAmounts =
        byBucket[bucketDateTime] ?: UnitAmounts.EMPTY

    companion object {
        val EMPTY = BucketedUnitAmounts(emptyMap())
    }
}
