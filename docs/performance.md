# Database performance

Measured on a local PostgreSQL 16 with synthetic data: 2,000 users, 200,000 tickets and 500,000 comments.
Each figure is `EXPLAIN ANALYZE` execution time from a second (warm) run, before and after
`V2__performance_indexes.sql`. The queries are hand-written equivalents of the ones the app issues.
Timings vary by machine and data.

| Query | Before | After |
|-------|--------|-------|
| Text search, first page | 31.592 ms | 0.442 ms |
| Text search, count | 30.923 ms | 0.243 ms |
| Latest tickets | 19.503 ms | 0.023 ms |
| One customer's tickets | 0.167 ms | 0.032 ms |
| One agent's tickets | 6.272 ms | 0.028 ms |
| Filter by status | 18.171 ms | 0.019 ms |
| Comments of a ticket | 16.061 ms | 0.014 ms |

## What changed

- **Search:** `LIKE '%text%'` scanned the whole table. Trigram (`pg_trgm`) GIN indexes on `lower(title)` and
  `lower(description)` let PostgreSQL combine two bitmap index scans.
- **Lists:** composite `(filter column, updated_at DESC)` indexes return the newest rows without sorting.
- **Comments:** added an index on `(ticket_id, created_at)`.

## Trade-offs

- Extra indexes use disk space and slow down writes, GIN indexes in particular.
- Search terms shorter than three characters get little benefit from trigram indexes.
- The search term in this test matches 200 rows. Common words gain much less.

## Reproduce

On an empty database, run in order with `psql`: `V1__initial_schema.sql`, `perf/seed.sql`,
`perf/queries.sql`, then `V2__performance_indexes.sql`, `ANALYZE;` and `perf/queries.sql` again.
