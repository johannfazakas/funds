# dashboard-api (delta)

## MODIFIED Requirements

### Requirement: Dashboard persistence and retrieval
The analytics service SHALL persist per-user dashboards, each carrying a name, a position among the user's dashboards, dashboard-level default settings — explicitly named as defaults (`defaultGranularity`, a relative `defaultLookback` of amount and unit, and `defaultTargetCurrency`) since the view page may override them at view time — and an ordered list of charts. Each chart carries an id, a name, a position within the dashboard, and a non-empty list of queries (`DashboardQueryTO`: client-supplied query id, mandatory non-blank display label, metric, optional filter over funds, accounts, categories, and units). Queries SHALL NOT carry a grouping criterion; stored queries persisted before grouping's removal SHALL still deserialize, ignoring the legacy `grouping` field. The service SHALL expose `GET /funds-api/analytics/v1/dashboards` returning the user's dashboards with their charts inline, ordered by position, and `GET /funds-api/analytics/v1/dashboards/{id}` returning a single dashboard with its charts ordered by position.

#### Scenario: Listing dashboards with charts
- **WHEN** a user with two dashboards requests the dashboard list
- **THEN** both dashboards are returned in position order, each with its charts, default settings, and default lookback

#### Scenario: Charts preserve query definitions
- **WHEN** a dashboard chart was saved with queries carrying fund, account, and category filters
- **THEN** retrieving the dashboard returns the same query ids, labels, metrics, and filters

#### Scenario: Legacy stored queries load without grouping
- **WHEN** a chart stored before grouping's removal carries a `grouping` field in its persisted queries
- **THEN** the dashboard loads successfully and the returned queries carry no grouping

#### Scenario: Lookback is stored, not resolved
- **WHEN** a dashboard with a 12-month lookback is retrieved on different days
- **THEN** the response carries the lookback amount and unit unchanged, with no absolute dates
