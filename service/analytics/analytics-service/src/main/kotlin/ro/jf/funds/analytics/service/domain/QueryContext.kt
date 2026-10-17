package ro.jf.funds.analytics.service.domain

data class QueryContext(
    val filter: AnalyticsInputRecordFilter = AnalyticsInputRecordFilter(),
)
