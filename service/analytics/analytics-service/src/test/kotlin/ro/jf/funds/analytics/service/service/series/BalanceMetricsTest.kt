package ro.jf.funds.analytics.service.service.series

import com.benasher44.uuid.uuid4
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDateTime
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.whenever
import ro.jf.funds.analytics.api.model.TimeGranularity
import ro.jf.funds.analytics.service.domain.AnalyticsDbRecordFilter
import ro.jf.funds.analytics.service.domain.AnalyticsInputRecordFilter
import ro.jf.funds.analytics.service.domain.MetricQuery
import ro.jf.funds.analytics.service.domain.MetricResolutionRequest
import ro.jf.funds.analytics.service.domain.QueryContext
import ro.jf.funds.analytics.service.domain.QueryId
import ro.jf.funds.analytics.service.domain.ReportInterval
import ro.jf.funds.analytics.service.domain.Series
import ro.jf.funds.analytics.service.domain.UnitAmounts
import ro.jf.funds.platform.api.model.Currency

class BalanceMetricsTest : MetricResolutionTestBase() {

    private val interval = ReportInterval(
        granularity = TimeGranularity.MONTHLY,
        from = LocalDateTime.parse("2024-01-01T00:00:00"),
        to = LocalDateTime.parse("2024-04-01T00:00:00"),
    )

    @Test
    fun `given previous balance and bucketed amounts - when resolving balance - then returns cumulative balance per bucket`(): Unit =
        runBlocking {
            whenever(analyticsRecordRepository.getUnitAmountsBefore(any(), any(), eq(unfilteredFilter)))
                .thenReturn(UnitAmounts(mapOf(Currency.RON to BigDecimal.parseString("500.00"))))
            whenever(analyticsRecordRepository.getBucketedUnitAmounts(any(), any(), eq(unfilteredFilter)))
                .thenReturn(bucketedAmounts(
                    LocalDateTime.parse("2024-01-01T00:00:00") to
                        UnitAmounts(mapOf(Currency.RON to BigDecimal.parseString("70.00"))),
                    LocalDateTime.parse("2024-03-01T00:00:00") to
                        UnitAmounts(mapOf(Currency.RON to BigDecimal.parseString("150.00"))),
                ))

            val balance = resolve(listOf(Series.Balance), interval)[Series.Balance]

            assertThat(balance.value("2024-01-01T00:00:00")).isEqualTo(BigDecimal.parseString("500.00"))
            assertThat(balance.value("2024-02-01T00:00:00")).isEqualTo(BigDecimal.parseString("570.00"))
            assertThat(balance.value("2024-03-01T00:00:00")).isEqualTo(BigDecimal.parseString("570.00"))
        }

    @Test
    fun `given bucketed amounts - when resolving net change - then returns per-bucket changes with zero-filled gaps`(): Unit =
        runBlocking {
            whenever(analyticsRecordRepository.getBucketedUnitAmounts(any(), any(), eq(unfilteredFilter)))
                .thenReturn(bucketedAmounts(
                    LocalDateTime.parse("2024-01-01T00:00:00") to
                        UnitAmounts(mapOf(Currency.RON to BigDecimal.parseString("70.00"))),
                    LocalDateTime.parse("2024-03-01T00:00:00") to
                        UnitAmounts(mapOf(Currency.RON to BigDecimal.parseString("150.00"))),
                ))

            val netChange = resolve(listOf(Series.NetChange), interval)[Series.NetChange]

            assertThat(netChange.value("2024-01-01T00:00:00")).isEqualTo(BigDecimal.parseString("70.00"))
            assertThat(netChange.value("2024-02-01T00:00:00")).isEqualTo(BigDecimal.ZERO)
            assertThat(netChange.value("2024-03-01T00:00:00")).isEqualTo(BigDecimal.parseString("150.00"))
        }

    @Test
    fun `given multi-currency balances - when resolving balance - then converts each unit at bucket date`(): Unit =
        runBlocking {
            whenever(analyticsRecordRepository.getUnitAmountsBefore(any(), any(), eq(unfilteredFilter)))
                .thenReturn(UnitAmounts(mapOf(
                    Currency.RON to BigDecimal.parseString("100.00"),
                    Currency.EUR to BigDecimal.parseString("10.00"),
                )))
            givenRate(Currency.EUR, Currency.RON, "2024-01-01", "5.00")
            givenRate(Currency.EUR, Currency.RON, "2024-02-01", "6.00")
            givenRate(Currency.EUR, Currency.RON, "2024-03-01", "6.00")

            val balance = resolve(listOf(Series.Balance), interval)[Series.Balance]

            assertThat(balance.value("2024-01-01T00:00:00")).isEqualTo(BigDecimal.parseString("150.00"))
            assertThat(balance.value("2024-02-01T00:00:00")).isEqualTo(BigDecimal.parseString("160.00"))
        }

    @Test
    fun `given two balance queries with different fund filters - when resolving - then each query sees only its fund's data`(): Unit =
        runBlocking {
            val otherFundId = uuid4()
            val fund1DbFilter = AnalyticsDbRecordFilter(fundIds = listOf(fundId))
            val fund2DbFilter = AnalyticsDbRecordFilter(fundIds = listOf(otherFundId))
            whenever(analyticsRecordRepository.getUnitAmountsBefore(any(), any(), eq(fund1DbFilter)))
                .thenReturn(UnitAmounts(mapOf(Currency.RON to BigDecimal.parseString("300.00"))))
            whenever(analyticsRecordRepository.getUnitAmountsBefore(any(), any(), eq(fund2DbFilter)))
                .thenReturn(UnitAmounts(mapOf(Currency.RON to BigDecimal.parseString("200.00"))))
            whenever(analyticsRecordRepository.getBucketedUnitAmounts(any(), any(), eq(fund1DbFilter)))
                .thenReturn(bucketedAmounts(
                    LocalDateTime.parse("2024-01-01T00:00:00") to
                        UnitAmounts(mapOf(Currency.RON to BigDecimal.parseString("100.00"))),
                ))
            whenever(analyticsRecordRepository.getBucketedUnitAmounts(any(), any(), eq(fund2DbFilter)))
                .thenReturn(bucketedAmounts())

            val report = metricResolutionService.resolve(
                MetricResolutionRequest(
                    userId = userId,
                    interval = interval,
                    targetCurrency = Currency.RON,
                    queries = listOf(
                        MetricQuery(
                            id = QueryId("fund1"),
                            metric = Series.Balance,
                            context = QueryContext(AnalyticsInputRecordFilter(fundIds = setOf(fundId))),
                        ),
                        MetricQuery(
                            id = QueryId("fund2"),
                            metric = Series.Balance,
                            context = QueryContext(AnalyticsInputRecordFilter(fundIds = setOf(otherFundId))),
                        ),
                    ),
                )
            )

            val fund1Balance = report.series.getValue(QueryId("fund1"))
            val fund2Balance = report.series.getValue(QueryId("fund2"))
            assertThat(fund1Balance[LocalDateTime.parse("2024-01-01T00:00:00")]).isEqualTo(BigDecimal.parseString("300.00"))
            assertThat(fund2Balance[LocalDateTime.parse("2024-01-01T00:00:00")]).isEqualTo(BigDecimal.parseString("200.00"))
            assertThat(fund1Balance[LocalDateTime.parse("2024-02-01T00:00:00")]).isEqualTo(BigDecimal.parseString("400.00"))
            assertThat(fund2Balance[LocalDateTime.parse("2024-02-01T00:00:00")]).isEqualTo(BigDecimal.parseString("200.00"))
        }
}
