package ro.jf.funds.analytics.service.service.series

import ro.jf.funds.analytics.service.service.AnalyticsConversionService
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import com.ionspin.kotlin.bignum.decimal.toJavaBigDecimal
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import ro.jf.funds.analytics.service.domain.AnalyticsRecord
import ro.jf.funds.analytics.service.domain.DependencySlices
import ro.jf.funds.analytics.service.domain.InterestRateCalculationCommand
import ro.jf.funds.analytics.service.domain.InterestRateCalculator
import ro.jf.funds.analytics.service.domain.Series
import ro.jf.funds.analytics.service.domain.SeriesBucketResolver
import ro.jf.funds.analytics.service.domain.SeriesResolutionContext
import ro.jf.funds.analytics.service.domain.SeriesSlice
import ro.jf.funds.analytics.service.domain.UnitAmounts
import ro.jf.funds.platform.api.model.UnitType

class TotalInterestRateSeriesDefinition(
    private val conversions: AnalyticsConversionService,
    private val interestRateCalculator: InterestRateCalculator,
) : SeriesDefinition<SeriesSlice.Scalars>(
    Series.TotalInterestRate,
    dependencies = listOf(RECORDS, VALUATIONS),
) {

    companion object Dependencies {
        private val RECORDS = Series.OpenPositionRecords
        private val VALUATIONS = Series.TotalInstrumentValue
    }

    override fun createResolver(context: SeriesResolutionContext): SeriesBucketResolver<SeriesSlice.Scalars> =
        Resolver(context)

    private inner class Resolver(
        private val context: SeriesResolutionContext,
    ) : SeriesBucketResolver<SeriesSlice.Scalars> {
        private val accumulated = mutableListOf<InterestRateCalculationCommand.Position>()
        private val pending = mutableListOf<InterestRateCalculationCommand.Position>()

        override suspend fun resolvePrevious(previous: DependencySlices): SeriesSlice.Scalars {
            accumulated.addAll(previous[RECORDS].records.toPositions(conversions, context))
            return SeriesSlice.Scalars.EMPTY
        }

        override suspend fun resolveBucket(bucket: LocalDateTime, inputs: DependencySlices): SeriesSlice.Scalars {
            pending.addAll(inputs[RECORDS].records.toPositions(conversions, context))

            val valuationDate = bucket.date
            accumulated.addAll(pending.takeMatured(valuationDate))
            val value = calculateRate(
                interestRateCalculator,
                accumulated,
                inputs[VALUATIONS].value.toJavaBigDecimal(),
                valuationDate,
            )
            return SeriesSlice.Scalars(value)
        }
    }
}

class CurrentInterestRateSeriesDefinition(
    private val conversions: AnalyticsConversionService,
    private val interestRateCalculator: InterestRateCalculator,
) : SeriesDefinition<SeriesSlice.Scalars>(
    Series.CurrentInterestRate,
    dependencies = listOf(RECORDS, VALUATIONS, HOLDINGS),
) {

    companion object Dependencies {
        private val RECORDS = Series.OpenPositionRecords
        private val VALUATIONS = Series.TotalInstrumentValue
        private val HOLDINGS = Series.InstrumentHoldings
    }

    override fun createResolver(context: SeriesResolutionContext): SeriesBucketResolver<SeriesSlice.Scalars> =
        Resolver(context)

    private inner class Resolver(
        private val context: SeriesResolutionContext,
    ) : SeriesBucketResolver<SeriesSlice.Scalars> {
        private val pending = mutableListOf<InterestRateCalculationCommand.Position>()
        private var previousValuation: InterestRateCalculationCommand.Position? = null
        private var previousHoldings: UnitAmounts = UnitAmounts.EMPTY

        override suspend fun resolvePrevious(previous: DependencySlices): SeriesSlice.Scalars {
            previousHoldings = previous[HOLDINGS].amounts
            return SeriesSlice.Scalars.EMPTY
        }

        override suspend fun resolveBucket(bucket: LocalDateTime, inputs: DependencySlices): SeriesSlice.Scalars {
            pending.addAll(inputs[RECORDS].records.toPositions(conversions, context))

            val valuationDate = bucket.date
            val currentPositions = pending.takeMatured(valuationDate)
            val valuation = inputs[VALUATIONS].value.toJavaBigDecimal()
            val previous = previousValuation ?: previousHoldingsValuation()
            val value = calculateRate(
                interestRateCalculator,
                currentPositions + previous,
                valuation,
                valuationDate,
            )
            previousValuation = InterestRateCalculationCommand.Position(valuationDate, valuation)
            return SeriesSlice.Scalars(value)
        }

        private suspend fun previousHoldingsValuation(): InterestRateCalculationCommand.Position {
            val fromDate = context.interval.from.date
            val valuation = conversions.convertAmounts(previousHoldings, context.targetCurrency, fromDate)
            return InterestRateCalculationCommand.Position(fromDate, valuation.toJavaBigDecimal())
        }
    }
}

private suspend fun List<AnalyticsRecord>.toPositions(
    conversions: AnalyticsConversionService,
    context: SeriesResolutionContext,
): List<InterestRateCalculationCommand.Position> =
    filter { it.unit.type == UnitType.CURRENCY }
        .map { record ->
            val rate = conversions.rateOrOne(record.unit, context.targetCurrency, record.dateTime.date)
            InterestRateCalculationCommand.Position(
                date = record.dateTime.date,
                amount = record.amount.negate().toJavaBigDecimal() * rate,
            )
        }

private fun MutableList<InterestRateCalculationCommand.Position>.takeMatured(
    valuationDate: LocalDate,
): List<InterestRateCalculationCommand.Position> {
    val matured = filter { it.date <= valuationDate }
    removeAll { it.date <= valuationDate }
    return matured
}

private fun calculateRate(
    interestRateCalculator: InterestRateCalculator,
    positions: List<InterestRateCalculationCommand.Position>,
    valuation: java.math.BigDecimal,
    valuationDate: LocalDate,
): BigDecimal {
    val rate = if (positions.none { it.date < valuationDate } || valuation <= java.math.BigDecimal.ZERO) {
        java.math.BigDecimal.ZERO
    } else {
        interestRateCalculator.calculateInterestRate(
            InterestRateCalculationCommand(positions = positions, valuation = valuation, valuationDate = valuationDate)
        )
    }
    return BigDecimal.parseString(rate.toPlainString())
}
