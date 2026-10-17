# metric-report-api (delta)

## MODIFIED Requirements

### Requirement: Multi-metric report endpoint
The analytics service SHALL expose `POST /funds-api/analytics/v1/metrics` accepting a request with a non-empty list of queries — each query carrying a client-supplied opaque id (unique within the request), a metric name, and optionally its own `filter` (funds, accounts, categories, units) — plus a request-level nested `interval` (granularity, from, to — with from strictly before to) and a target currency that apply to every query. Queries SHALL NOT carry a grouping criterion. The response SHALL contain the resolved time buckets and one series per query, in query order, echoing the query's id and carrying exactly one scalar value per bucket; the same metric MAY appear in multiple queries, and queries with identical parameters SHALL still yield one series each, distinguished by id. A request with duplicate query ids SHALL be rejected with HTTP 400.

#### Scenario: Single query request
- **WHEN** a client sends one query for `TOTAL_PROFIT` over a monthly interval with a target currency
- **THEN** the response contains the bucket boundaries and one `TOTAL_PROFIT` series with one value per bucket

#### Scenario: Multi-query request with distinct filters
- **WHEN** a client sends one query for `BALANCE` filtered to one fund and another for `BALANCE` filtered to one account
- **THEN** the response contains exactly two series over the same buckets, each identifying its query, each with one scalar value per bucket

#### Scenario: Identical queries yield distinct series
- **WHEN** two queries with different ids carry the same metric and filter
- **THEN** the response contains two series with equal values, one per query id

#### Scenario: Duplicate query ids rejected
- **WHEN** a client sends two queries sharing the same id
- **THEN** the service responds 400

#### Scenario: Invalid interval
- **WHEN** a client sends an `interval` whose `from` is not strictly before its `to`
- **THEN** the service responds 400
