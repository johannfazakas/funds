package ro.jf.funds.analytics.service.domain

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime

data class ScalarSeries(
    val byBucket: Map<LocalDateTime, BigDecimal>,
) {
    operator fun get(bucket: LocalDateTime): BigDecimal = byBucket[bucket] ?: BigDecimal.ZERO
}

data class MetricResolutionReport(
    val buckets: List<LocalDateTime>,
    val series: Map<QueryId, ScalarSeries>,
) {
    operator fun get(queryId: QueryId): ScalarSeries = series.getValue(queryId)
}
