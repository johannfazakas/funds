# Query Filters Replace Grouping

## Why

Since charts hold multiple labeled queries, grouping is a redundant second mechanism for splitting a metric into lines: "balance grouped by fund" is expressible as one filtered query per fund, with explicit labels and colors per line. Keeping both mechanisms costs real complexity — group-key machinery through the engine, context-keyed series in the streaming contract, and a grouping dimension in every editor — while filters remain too narrow (funds and units only) to actually replace it. Dropping grouping and widening filters converges on one composition model: a chart is a list of labeled, filtered queries.

## What Changes

- **BREAKING — remove `grouping` from metric queries**: `MetricQueryTO.grouping` and `GroupingCriteria` disappear from the analytics API; each query resolves to exactly one series with single values per bucket (no group keys). The engine's grouping machinery (`GroupKey`, group-by SQL paths, per-group series fan-out) is removed.
- **BREAKING — remove `grouping` from dashboard queries**: `DashboardQueryTO.grouping` disappears; stored jsonb queries with a `grouping` field are read tolerantly (`ignoreUnknownKeys`) and lose it on next write — no data migration.
- **Extend query filters**: `ReportFilterTO` gains `accountIds` and `categories` alongside the existing `fundIds` and `units`; analytics records and investment positions already carry both fields. Criteria within a filter combine with AND, values within a criterion with OR (matching current fund/unit semantics).
- **Web client**: group-by selector removed from query editors; account and category filter controls added next to the existing fund filter; legend labels drop the `label — group` form (one line per query, labeled by the query's label); chart assembly simplifies to one line per query.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `metric-report-api`: queries lose `grouping`; series carry single values per bucket (no per-group keyed values); filter gains accounts and categories.
- `metric-stream-api`: streamed series events no longer carry group-keyed values; contract follows the report API's single-series-per-query shape.
- `metric-resolution`: resolution produces one series per query; grouping-driven fan-out requirements removed; filter semantics extended with accounts and categories.
- `dashboard-api`: stored chart queries lose `grouping` and gain the extended filter; tolerant read of legacy stored queries.

## Impact

- **analytics-api**: `MetricQueryTO`, `DashboardQueryTO`, `ReportFilterTO` reshaped; `GroupingCriteria` deleted.
- **analytics-service**: engine simplification — `Grouping.kt`, `GroupKey` usages in `QueryContext`, `SeriesResolutionContext`, `InternalSeries`, `InvestmentMetrics`, `InterestRateMetrics`, and the group-by/grouping paths in `AnalyticsRecordRepository` removed; filter application extended with account and category predicates; streaming and report assembly emit one series per query.
- **Tests**: grouping scenarios replaced by multi-query-with-filters equivalents; new account/category filter tests.
- **client/web-client**: `analyticsApi.ts`, `dashboardApi.ts` types; `MetricQueryEditor` (drop group-by, add account/category selects), `chartAssembly.ts` (single line per query, label derivation without groups), analytics and dashboard pages.
- **No impact**: fund/import/user/conversion services, Android client, dashboard endpoints themselves (only the query payload shape inside charts).
