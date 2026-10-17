package ro.jf.funds.analytics.service.service.series

import ro.jf.funds.analytics.service.service.AnalyticsConversionService
import kotlinx.datetime.LocalDateTime
import ro.jf.funds.analytics.service.domain.*

class BalanceSeriesDefinition(
    private val conversions: AnalyticsConversionService,
) : SeriesDefinition<SeriesSlice.Scalars>(Series.Balance, dependencies = listOf(AMOUNTS)) {

    companion object Dependencies {
        private val AMOUNTS = Series.TransactionAmounts
    }

    override fun createResolver(context: SeriesResolutionContext): SeriesBucketResolver<SeriesSlice.Scalars> =
        Resolver(context)

    private inner class Resolver(
        private val context: SeriesResolutionContext,
    ) : SeriesBucketResolver<SeriesSlice.Scalars> {
        private var balance = UnitAmounts.EMPTY

        override suspend fun resolvePrevious(previous: DependencySlices): SeriesSlice.Scalars {
            balance = previous[AMOUNTS].amounts
            return SeriesSlice.Scalars.EMPTY
        }

        override suspend fun resolveBucket(bucket: LocalDateTime, inputs: DependencySlices): SeriesSlice.Scalars {
            val value = conversions.convertAmounts(balance, context.targetCurrency, bucket.date)
            balance += inputs[AMOUNTS].amounts
            return SeriesSlice.Scalars(value)
        }
    }
}
