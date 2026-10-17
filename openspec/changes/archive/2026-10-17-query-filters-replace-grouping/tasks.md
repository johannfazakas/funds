# Tasks — query-filters-replace-grouping

## 1. API models

- [x] 1.1 Reshape `ReportFilterTO` with `accountIds: List<Uuid>` and `categories: List<Category>` alongside `fundIds` and `units`; delete `GroupingCriteria` and the `grouping` field from `MetricQueryTO` and `DashboardQueryTO`
- [x] 1.2 Flatten series TOs: `MetricSeriesTO.values: List<BigDecimal>` (drop `MetricSeriesGroupTO`), `MetricsStreamValueTO.value: BigDecimal` (drop the group-keyed map)

## 2. Engine and persistence

- [x] 2.1 Remove grouping machinery: `Grouping.kt`, `GroupKey`, grouped aggregation paths in `AnalyticsRecordRepository`, and grouping in `QueryContext`/`SeriesResolutionContext`/`InternalSeries`/`InvestmentMetrics`/`InterestRateMetrics`
- [x] 2.2 Extend filter application with account and category predicates for analytics records and investment positions (OR within a criterion, AND across criteria, null category matches only an empty category criterion)
- [x] 2.3 Node identity by normalized filter: context projection and `ContextDimension` removed (every series is filter-sensitive), node identity = series + `QueryContext` (set-based filter fields normalize ordering/duplicates/empty-vs-absent, including accounts and categories)
- [x] 2.4 Report assembly and streaming emit one scalar per query per bucket; drop group zero-backfill; `MetricsApiRouting` maps the flattened TOs

## 3. Tests

- [x] 3.1 Rewrite grouping-based report/stream tests as multi-query-with-filter equivalents (distinct filters → distinct series; identical queries → distinct series with equal values; stream/report consistency)
- [x] 3.2 Account and category filter tests: single-criterion narrowing, conjunctive fund+category combination, uncategorized records excluded by a category filter, filter normalization (ordering/duplicates/empty-vs-absent) sharing nodes across the new dimensions
- [x] 3.3 Dashboard legacy-read test: stored jsonb queries carrying a `grouping` field load without error and return queries without grouping; new filters round-trip through dashboard CRUD

## 4. Web client

- [x] 4.1 Update `analyticsApi.ts`/`dashboardApi.ts` types: no `grouping`, filter with `accountIds` and `categories`; stream value handling reads a single scalar
- [x] 4.2 `MetricQueryEditor`: drop the group-by select; add account and category multi-selects beside the fund filter (accounts from `accountApi`, categories from `categoryApi`)
- [x] 4.3 `chartAssembly.ts`: one line per query (color by query hue, legend from query label); remove group-keyed merge state and `label — group` composition; `autoQueryLabel` derived from metric + filters
- [x] 4.4 Analytics and dashboard pages (`AnalyticsPage`, `DashboardViewPage`, `DashboardChartEditPage`) consume the simplified assembly and editors

## 5. Verification and rollout

- [x] 5.1 Full analytics suite green; rebuild and redeploy `ff_analytics` and the web client; smoke-test: existing dashboards render (grouped charts as aggregates), re-author one grouped chart into filtered queries, verify account and category filters against known data
