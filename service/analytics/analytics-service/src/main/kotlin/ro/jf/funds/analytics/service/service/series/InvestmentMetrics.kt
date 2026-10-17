package ro.jf.funds.analytics.service.service.series

import ro.jf.funds.analytics.service.service.AnalyticsConversionService
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import ro.jf.funds.analytics.service.domain.DependencySlices
import ro.jf.funds.analytics.service.domain.InvestmentPosition
import ro.jf.funds.analytics.service.domain.Series
import ro.jf.funds.analytics.service.domain.SeriesBucketResolver
import ro.jf.funds.analytics.service.domain.SeriesResolutionContext
import ro.jf.funds.analytics.service.domain.SeriesSlice
import ro.jf.funds.analytics.service.domain.UnitAmounts

class TotalInvestmentSeriesDefinition(
    private val conversions: AnalyticsConversionService,
) : SeriesDefinition<SeriesSlice.Scalars>(Series.TotalInvestment, dependencies = listOf(POSITIONS)) {

    companion object Dependencies {
        private val POSITIONS = Series.PairedPositions
    }

    override fun createResolver(context: SeriesResolutionContext): SeriesBucketResolver<SeriesSlice.Scalars> =
        Resolver(context)

    private inner class Resolver(
        private val context: SeriesResolutionContext,
    ) : SeriesBucketResolver<SeriesSlice.Scalars> {
        private var runningInvestment = BigDecimal.ZERO

        override suspend fun resolvePrevious(previous: DependencySlices): SeriesSlice.Scalars {
            accumulate(previous[POSITIONS].positions)
            return SeriesSlice.Scalars.EMPTY
        }

        override suspend fun resolveBucket(bucket: LocalDateTime, inputs: DependencySlices): SeriesSlice.Scalars {
            accumulate(inputs[POSITIONS].positions)
            return SeriesSlice.Scalars(runningInvestment)
        }

        private suspend fun accumulate(positions: List<InvestmentPosition>) {
            if (positions.isEmpty()) return
            runningInvestment += conversions.convertPositionsAtHistoricalCost(positions, context.targetCurrency)
        }
    }
}

class CurrentInvestmentSeriesDefinition(
    private val conversions: AnalyticsConversionService,
) : SeriesDefinition<SeriesSlice.Scalars>(Series.CurrentInvestment, dependencies = listOf(POSITIONS)) {

    companion object Dependencies {
        private val POSITIONS = Series.PairedPositions
    }

    override fun createResolver(context: SeriesResolutionContext): SeriesBucketResolver<SeriesSlice.Scalars> =
        Resolver(context)

    private inner class Resolver(
        private val context: SeriesResolutionContext,
    ) : SeriesBucketResolver<SeriesSlice.Scalars> {
        override suspend fun resolvePrevious(previous: DependencySlices): SeriesSlice.Scalars =
            SeriesSlice.Scalars.EMPTY

        override suspend fun resolveBucket(bucket: LocalDateTime, inputs: DependencySlices): SeriesSlice.Scalars =
            SeriesSlice.Scalars(
                conversions.convertPositionsAtHistoricalCost(inputs[POSITIONS].positions, context.targetCurrency)
            )
    }
}

abstract class CumulativeValueSeriesDefinition(
    metric: Series.Metric,
    private val dependency: Series.Internal<SeriesSlice.Amounts>,
    private val conversions: AnalyticsConversionService,
) : SeriesDefinition<SeriesSlice.Scalars>(metric, dependencies = listOf(dependency)) {

    override fun createResolver(context: SeriesResolutionContext): SeriesBucketResolver<SeriesSlice.Scalars> =
        Resolver(context)

    private inner class Resolver(
        private val context: SeriesResolutionContext,
    ) : SeriesBucketResolver<SeriesSlice.Scalars> {
        private var amounts = UnitAmounts.EMPTY

        override suspend fun resolvePrevious(previous: DependencySlices): SeriesSlice.Scalars {
            amounts = previous[dependency].amounts
            return SeriesSlice.Scalars.EMPTY
        }

        override suspend fun resolveBucket(bucket: LocalDateTime, inputs: DependencySlices): SeriesSlice.Scalars {
            amounts += inputs[dependency].amounts
            return SeriesSlice.Scalars(conversions.convertAmounts(amounts, context.targetCurrency, bucket.date))
        }
    }
}

class TotalInstrumentValueSeriesDefinition(conversions: AnalyticsConversionService) :
    CumulativeValueSeriesDefinition(Series.TotalInstrumentValue, Series.InstrumentHoldings, conversions)

class CurrencyValueSeriesDefinition(conversions: AnalyticsConversionService) :
    CumulativeValueSeriesDefinition(Series.CurrencyValue, Series.CurrencyAmounts, conversions)

class TotalProfitSeriesDefinition :
    SeriesDefinition<SeriesSlice.Scalars>(Series.TotalProfit, dependencies = listOf(VALUE, INVESTMENT)) {

    companion object Dependencies {
        private val VALUE = Series.TotalInstrumentValue
        private val INVESTMENT = Series.TotalInvestment
    }

    override fun createResolver(context: SeriesResolutionContext): SeriesBucketResolver<SeriesSlice.Scalars> =
        Resolver()

    private inner class Resolver : SeriesBucketResolver<SeriesSlice.Scalars> {
        override suspend fun resolvePrevious(previous: DependencySlices): SeriesSlice.Scalars =
            SeriesSlice.Scalars.EMPTY

        override suspend fun resolveBucket(bucket: LocalDateTime, inputs: DependencySlices): SeriesSlice.Scalars =
            SeriesSlice.Scalars(inputs[VALUE].value - inputs[INVESTMENT].value)
    }
}

class CurrentProfitSeriesDefinition :
    SeriesDefinition<SeriesSlice.Scalars>(Series.CurrentProfit, dependencies = listOf(TOTAL_PROFIT)) {

    companion object Dependencies {
        private val TOTAL_PROFIT = Series.TotalProfit
    }

    override fun createResolver(context: SeriesResolutionContext): SeriesBucketResolver<SeriesSlice.Scalars> =
        Resolver()

    private inner class Resolver : SeriesBucketResolver<SeriesSlice.Scalars> {
        private var previousProfit = BigDecimal.ZERO

        override suspend fun resolvePrevious(previous: DependencySlices): SeriesSlice.Scalars =
            SeriesSlice.Scalars.EMPTY

        override suspend fun resolveBucket(bucket: LocalDateTime, inputs: DependencySlices): SeriesSlice.Scalars {
            val profit = inputs[TOTAL_PROFIT].value
            val current = profit - previousProfit
            previousProfit = profit
            return SeriesSlice.Scalars(current)
        }
    }
}
