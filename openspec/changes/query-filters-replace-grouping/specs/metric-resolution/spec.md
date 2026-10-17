# metric-resolution (delta)

## ADDED Requirements

### Requirement: Record filter dimensions
Query filters SHALL support four criteria: fund ids, account ids, category values, and financial units, applied to both analytics records and investment positions. Within a criterion, listed values SHALL combine as alternatives (OR); across criteria, constraints SHALL combine conjunctively (AND); an empty criterion SHALL impose no constraint. A record or position without a category SHALL match only filters whose category criterion is empty.

#### Scenario: Account filter narrows records
- **WHEN** a query filters on one account id
- **THEN** only records and positions belonging to that account contribute to the query's series

#### Scenario: Criteria combine conjunctively
- **WHEN** a query filters on one fund and one category
- **THEN** only records matching both the fund and the category contribute

#### Scenario: Uncategorized records excluded by category filters
- **WHEN** a query filters on a category and some records carry no category
- **THEN** the uncategorized records do not contribute to that query's series

## MODIFIED Requirements

### Requirement: Once-per-request resolution of shared dependencies
Within a single request, each resolution node — identified by its series together with the query's normalized filter — SHALL be resolved exactly once, regardless of how many queries or dependent series consume it. Nodes with distinct normalized filters SHALL be resolved independently even for the same series. Cross-request caching SHALL NOT be performed.

#### Scenario: Shared dependency resolved once within a query
- **WHEN** one query's closure reaches the same node through multiple paths (e.g. `TOTAL_PROFIT` via value and investment)
- **THEN** that node is resolved exactly once for the request

#### Scenario: Identical contexts shared across queries
- **WHEN** two queries request different metrics with equal (normalized) filters
- **THEN** the nodes their closures have in common are each resolved exactly once

#### Scenario: Different filters are isolated
- **WHEN** two queries request the same metric with different fund filters
- **THEN** every node in each closure resolves separately and neither query observes the other's data

#### Scenario: No state leaks between requests
- **WHEN** two consecutive requests contain the same queries
- **THEN** each request performs its own resolution from the current database state

### Requirement: Report assembly preserves existing responses
The service SHALL assemble the emission streams of the requested metrics into a `MetricResolutionReport` of buckets plus one scalar series per metric, with exactly one value per bucket per series. For ungrouped queries, externally observable responses and computed values SHALL remain identical to the previous implementation.

#### Scenario: Parity preserved
- **WHEN** the parity and integration suites run ungrouped queries against the engine
- **THEN** they pass with values equal to the previous implementation in every bucket

### Requirement: Uniform request parameters
The interval, granularity, and target currency SHALL apply uniformly to every node in the request — all queries share one bucket clock. Record filters SHALL be per query: each query's filter propagates unchanged down its dependency closure, so every node in a query's closure resolves under that query's filter.

#### Scenario: Filtered resolution propagates to dependencies
- **WHEN** a query requests a metric with an account filter
- **THEN** all nodes in that query's closure resolve over only the filtered account's data

#### Scenario: Shared bucket clock across queries
- **WHEN** multiple queries with different filters are resolved in one request
- **THEN** every query's series is aligned to the same bucket sequence derived from the request interval

#### Scenario: Leaf record queries are filter-scoped and executed once
- **WHEN** queries with different record needs are resolved together
- **THEN** each leaf node issues its own repository query scoped to its transaction types and its query's normalized filter, and each such query is executed at most once per request

### Requirement: Normalized filter node identity
Node identity SHALL be the series together with the query's normalized filter: semantically equal filters (ordering, duplicates, empty versus absent) SHALL produce the same node identity across all filter criteria, including accounts and categories, so queries with equal filters share every node their closures have in common.

#### Scenario: Normalized filters collide
- **WHEN** two queries carry filters that are equal up to ordering or empty-versus-absent representation
- **THEN** their closures share nodes as if the filters were written identically

#### Scenario: Failure in a shared node fails the request
- **WHEN** a node shared by several queries fails
- **THEN** the whole resolution is cancelled and the request errors — no query returns partial results

## REMOVED Requirements

### Requirement: Context projection for cross-query sharing
**Reason**: With grouping removed, the query context reduces to the record filter and every series is filter-sensitive, so per-dimension context projection no longer distinguishes any nodes. Node identity is now the series plus the normalized filter (see "Normalized filter node identity").
**Migration**: None — cross-query sharing of identical-filter closures is preserved by normalized filter node identity.
