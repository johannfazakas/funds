# metric-stream-api (delta)

## MODIFIED Requirements

### Requirement: Streaming metrics endpoint
The analytics service SHALL expose `POST /funds-api/analytics/v1/metrics/stream` accepting the same request body as the aggregate metrics endpoint (request-level interval and target currency, queries with client-supplied unique ids and per-query filter) and responding with `text/event-stream`. The stream SHALL begin with a single `buckets` event carrying the granularity and the resolved bucket boundaries, followed by one `value` event per query per bucket — each carrying the query's echoed id, the bucket timestamp, and a single scalar value — and SHALL end with exactly one terminal event: `complete` on success or `error` on failure.

#### Scenario: Progressive value delivery
- **WHEN** a client streams a request with two queries over a monthly interval
- **THEN** a `buckets` event arrives first, then one `value` event per query per bucket each naming its query id and carrying one scalar value, then a `complete` event

#### Scenario: Per-query bucket ordering
- **WHEN** value events for one query are observed in arrival order
- **THEN** their bucket timestamps are strictly increasing and match the announced buckets, regardless of how events from different queries interleave

#### Scenario: Values consistent with the aggregate endpoint
- **WHEN** the same request is sent to the streaming and the aggregate endpoint against unchanged data
- **THEN** the streamed values assembled per query and bucket equal the aggregate report's series
