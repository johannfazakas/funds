package ro.jf.funds.analytics.service.domain

import com.ionspin.kotlin.bignum.decimal.BigDecimal

sealed interface SeriesSlice {

    data class Records(val records: List<AnalyticsRecord>) : SeriesSlice

    data class Amounts(val amounts: UnitAmounts) : SeriesSlice

    data class Positions(val positions: List<InvestmentPosition>) : SeriesSlice

    data class Scalars(val value: BigDecimal) : SeriesSlice {
        companion object {
            val EMPTY = Scalars(BigDecimal.ZERO)
        }
    }
}
